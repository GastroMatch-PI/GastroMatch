package com.gastromatch.controller;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.CadastroRestauranteRequest;
import com.gastromatch.dto.PaginaResponse;
import com.gastromatch.dto.RestauranteDetalheResponse;
import com.gastromatch.dto.RestauranteResponse;
import com.gastromatch.dto.RestauranteResumoResponse;
import com.gastromatch.service.RestauranteService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Cadastro e perfil do restaurante da conta logada (exige login) e diretório público com mapa. */
@Tag(name = "Restaurantes", description = "Perfil de restaurante da conta e diretório público.")
@RestController
@RequestMapping("/restaurantes")
public class RestauranteController {

    private final RestauranteService restauranteService;

    public RestauranteController(RestauranteService restauranteService) {
        this.restauranteService = restauranteService;
    }

    @Operation(summary = "Cria o restaurante da conta", description = "nome e cnpj obrigatórios. latitude e longitude vêm juntas.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<RestauranteResponse> criar(@AuthenticationPrincipal Integer usuarioId,
                                                     @Valid @RequestBody CadastroRestauranteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restauranteService.criarPerfil(usuarioId, request));
    }

    @Operation(summary = "Restaurante da conta logada", description = "404 se a conta não for restaurante.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<RestauranteResponse> meuPerfil(@AuthenticationPrincipal Integer usuarioId) {
        return ResponseEntity.ok(restauranteService.meuPerfil(usuarioId));
    }

    @Operation(summary = "Edita o restaurante da conta", description = "Troca todos os campos: o que não for enviado fica vazio.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/me")
    public ResponseEntity<RestauranteResponse> atualizar(@AuthenticationPrincipal Integer usuarioId,
                                                         @Valid @RequestBody CadastroRestauranteRequest request) {
        return ResponseEntity.ok(restauranteService.atualizarPerfil(usuarioId, request));
    }

    @Operation(summary = "Lista os restaurantes", description = "Filtros opcionais: texto, cidade, bairro, estado. Paginado.")
    @GetMapping
    public ResponseEntity<PaginaResponse<RestauranteResumoResponse>> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) String bairro,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        return ResponseEntity.ok(restauranteService.listar(texto, cidade, bairro, estado,
                Paginacao.de(pagina, tamanho, Sort.by("nome", "id"))));
    }

    @Operation(summary = "Página de um restaurante", description = "Inclui os chefs que trabalham nele.")
    @GetMapping("/{id}")
    public ResponseEntity<RestauranteDetalheResponse> detalhar(@PathVariable Integer id) {
        return ResponseEntity.ok(restauranteService.detalhar(id));
    }
}
