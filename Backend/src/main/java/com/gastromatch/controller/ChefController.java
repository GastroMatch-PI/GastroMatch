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

import com.gastromatch.dto.CadastroChefRequest;
import com.gastromatch.dto.ChefPerfilResponse;
import com.gastromatch.dto.ChefResponse;
import com.gastromatch.dto.PaginaResponse;
import com.gastromatch.dto.ReceitaResumoResponse;
import com.gastromatch.entity.enums.Especializacao;
import com.gastromatch.service.ChefService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Perfil de chef da conta logada (exige login) e diretório público de chefs (só leitura). */
@Tag(name = "Chefs", description = "Perfil de chef da conta e diretório público de chefs.")
@RestController
@RequestMapping("/chefs")
public class ChefController {

    private final ChefService chefService;

    public ChefController(ChefService chefService) {
        this.chefService = chefService;
    }

    @Operation(summary = "Cria o perfil de chef da conta", description = "Uma conta tem no máximo um perfil profissional. idRestaurante é opcional.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ChefResponse> criar(@AuthenticationPrincipal Integer usuarioId,
                                              @Valid @RequestBody CadastroChefRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(chefService.criarPerfil(usuarioId, request));
    }

    @Operation(summary = "Perfil de chef da conta logada", description = "404 se a conta não for chef.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<ChefResponse> meuPerfil(@AuthenticationPrincipal Integer usuarioId) {
        return ResponseEntity.ok(chefService.meuPerfil(usuarioId));
    }

    @Operation(summary = "Lista os chefs", description = "Diretório público, paginado. Filtro opcional por especializacao.")
    @GetMapping
    public ResponseEntity<PaginaResponse<ChefPerfilResponse>> listar(
            @RequestParam(required = false) Especializacao especializacao,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        return ResponseEntity.ok(chefService.listar(especializacao,
                Paginacao.de(pagina, tamanho, Sort.by("id"))));
    }

    @Operation(summary = "Perfil público de um chef")
    @GetMapping("/{id}")
    public ResponseEntity<ChefPerfilResponse> perfilPublico(@PathVariable Integer id) {
        return ResponseEntity.ok(chefService.perfilPublico(id));
    }

    @Operation(summary = "Receitas de um chef", description = "Lista paginada das receitas publicadas pelo chef.")
    @GetMapping("/{id}/receitas")
    public ResponseEntity<PaginaResponse<ReceitaResumoResponse>> receitasDoChef(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        var pageable = Paginacao.de(pagina, tamanho, Sort.by(Sort.Direction.DESC, "criadoEm", "id"));
        return ResponseEntity.ok(chefService.listarReceitas(id, pageable));
    }

    @Operation(summary = "Edita o perfil de chef da conta", description = "Troca bio, especializacao e idRestaurante.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/me")
    public ResponseEntity<ChefResponse> ajustarPerfil(@AuthenticationPrincipal Integer usuarioId,
                                                        @Valid @RequestBody CadastroChefRequest request) {
        return ResponseEntity.ok(chefService.atualizarPerfil(usuarioId, request));
    }
}
