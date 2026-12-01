package com.gastromatch.service;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gastromatch.dto.CadastroRestauranteRequest;
import com.gastromatch.dto.ChefResumoResponse;
import com.gastromatch.dto.PaginaResponse;
import com.gastromatch.dto.RestauranteDetalheResponse;
import com.gastromatch.dto.RestauranteResponse;
import com.gastromatch.dto.RestauranteResumoResponse;
import com.gastromatch.entity.Chef;
import com.gastromatch.entity.Profissional;
import com.gastromatch.entity.Restaurante;
import com.gastromatch.entity.Usuario;
import com.gastromatch.entity.enums.RoleProfissional;
import com.gastromatch.exception.ConflitoException;
import com.gastromatch.exception.RecursoNaoEncontradoException;
import com.gastromatch.exception.RequisicaoInvalidaException;
import com.gastromatch.exception.UsuarioNaoEncontradoException;
import com.gastromatch.repository.ChefRepository;
import com.gastromatch.repository.RestauranteRepository;
import com.gastromatch.repository.RestauranteSpecs;
import com.gastromatch.repository.UsuarioRepository;

@Service
public class RestauranteService {

    static final String NAO_ENCONTRADO = "Restaurante não encontrado";
    static final String SEM_PERFIL = "Você ainda não tem perfil de restaurante";

    private final RestauranteRepository restauranteRepository;
    private final ChefRepository chefRepository;
    private final UsuarioRepository usuarioRepository;
    private final VinculoProfissional vinculo;

    public RestauranteService(RestauranteRepository restauranteRepository,
                              ChefRepository chefRepository,
                              UsuarioRepository usuarioRepository,
                              VinculoProfissional vinculo) {
        this.restauranteRepository = restauranteRepository;
        this.chefRepository = chefRepository;
        this.usuarioRepository = usuarioRepository;
        this.vinculo = vinculo;
    }

    @Transactional
    public RestauranteResponse criarPerfil(Integer usuarioId, CadastroRestauranteRequest request) {
        String cnpj = Documentos.normalizarCnpj(request.cnpj());
        exigirCoordenadasJuntas(request);
        if (restauranteRepository.existsByCnpj(cnpj)) {
            throw new ConflitoException("CNPJ já cadastrado");
        }

        Profissional profissional = vinculo.criar(usuarioId, RoleProfissional.RESTAURANTE, request.bio());

        Restaurante restaurante = new Restaurante();
        restaurante.setProfissional(profissional);
        preencher(restaurante, cnpj, request);
        return RestauranteResponse.de(restauranteRepository.save(restaurante));
    }

    @Transactional(readOnly = true)
    public RestauranteResponse meuPerfil(Integer usuarioId) {
        return RestauranteResponse.de(restauranteDoUsuario(usuarioId));
    }

    /**
     * Troca todos os dados do restaurante da conta logada (nome, bio, CNPJ, endereço e posição).
     * O CNPJ novo não pode ser de outro restaurante; manter o mesmo é permitido. A bio fica
     * igual no restaurante e no profissional, como no cadastro.
     */
    @Transactional
    public RestauranteResponse atualizarPerfil(Integer usuarioId, CadastroRestauranteRequest request) {
        Restaurante restaurante = restauranteDoUsuario(usuarioId);
        String cnpj = Documentos.normalizarCnpj(request.cnpj());
        exigirCoordenadasJuntas(request);
        if (!cnpj.equals(restaurante.getCnpj()) && restauranteRepository.existsByCnpj(cnpj)) {
            throw new ConflitoException("CNPJ já cadastrado");
        }
        preencher(restaurante, cnpj, request);
        restaurante.getProfissional().setBio(restaurante.getBio());
        return RestauranteResponse.de(restaurante);
    }

    private Restaurante restauranteDoUsuario(Integer usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
        if (usuario.getIdProfissional() == null) {
            throw new RecursoNaoEncontradoException(SEM_PERFIL);
        }
        return restauranteRepository.findByProfissionalId(usuario.getIdProfissional())
                .orElseThrow(() -> new RecursoNaoEncontradoException(SEM_PERFIL));
    }

    /** As duas coordenadas juntas ou nenhuma: uma só não marca ponto nenhum no mapa. */
    private static void exigirCoordenadasJuntas(CadastroRestauranteRequest request) {
        if ((request.latitude() == null) != (request.longitude() == null)) {
            throw new RequisicaoInvalidaException("Informe latitude e longitude juntas, ou nenhuma das duas");
        }
    }

    private static void preencher(Restaurante restaurante, String cnpj, CadastroRestauranteRequest request) {
        restaurante.setCnpj(cnpj);
        restaurante.setNome(request.nome().trim());
        restaurante.setBio(VinculoProfissional.textoOuNulo(request.bio()));
        restaurante.setNumero(request.numero());
        restaurante.setRua(VinculoProfissional.textoOuNulo(request.rua()));
        restaurante.setCep(Documentos.normalizarCep(request.cep()));
        restaurante.setBairro(VinculoProfissional.textoOuNulo(request.bairro()));
        restaurante.setCidade(VinculoProfissional.textoOuNulo(request.cidade()));
        restaurante.setEstado(VinculoProfissional.textoOuNulo(request.estado()));
        restaurante.setPosicao(request.latitude(), request.longitude());
    }

    /** Diretório e mapa: restaurantes com filtros opcionais (texto, cidade, bairro, estado). */
    @Transactional(readOnly = true)
    public PaginaResponse<RestauranteResumoResponse> listar(String texto, String cidade, String bairro,
                                                            String estado, Pageable pageable) {
        var pagina = restauranteRepository.findAll(
                RestauranteSpecs.comFiltros(texto, cidade, bairro, estado), pageable);
        List<Restaurante> restaurantes = pagina.getContent();
        Map<Integer, String> imagens = imagensPorRestaurante(
                restaurantes.stream().map(Restaurante::getId).toList());
        return PaginaResponse.de(pagina.map(r -> {
            return RestauranteResumoResponse.de(r, imagens.get(r.getId()));
        }));
    }

    /** Página do restaurante com os chefs que trabalham nele. */
    @Transactional(readOnly = true)
    public RestauranteDetalheResponse detalhar(Integer id) {
        Restaurante restaurante = restauranteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(NAO_ENCONTRADO));

        List<Chef> chefs = chefRepository.findByRestauranteIdOrderByIdAsc(id);
        Map<Integer, String> usernames = UsernamesPorProfissional.buscar(usuarioRepository,
                chefs.stream().map(c -> c.getProfissional().getId()).toList());
        List<ChefResumoResponse> resumos = chefs.stream()
                .map(c -> ChefResumoResponse.de(c, usernames.get(c.getProfissional().getId())))
                .toList();
        return RestauranteDetalheResponse.de(
                RestauranteResumoResponse.de(restaurante,
                        imagensPorRestaurante(List.of(restaurante.getId())).get(restaurante.getId())), resumos);
    }

    private Map<Integer, String> imagensPorRestaurante(List<Integer> ids) {
        if (ids.isEmpty()) return Map.of();
        Map<Integer, String> imagens = new HashMap<>();
        for (Object[] linha : restauranteRepository.buscarImagensOrdenadas(ids)) {
            Integer restauranteId = ((Number) linha[0]).intValue();
            String url = (String) linha[1];
            if (url != null && !url.isBlank()) imagens.putIfAbsent(restauranteId, url);
        }
        return imagens;
    }
}
