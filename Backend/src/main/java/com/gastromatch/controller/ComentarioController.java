package com.gastromatch.controller;

import java.net.URI;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.ComentarioRequest;
import com.gastromatch.dto.ComentarioResponse;
import com.gastromatch.dto.ComentariosDaReceitaResponse;
import com.gastromatch.service.ComentarioService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Ler comentários é público; comentar, editar e apagar exigem login (e ser o autor). */
@Tag(name = "Comentários", description = "Comentários e notas das receitas.")
@RestController
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @Operation(summary = "Comentários de uma receita", description = "Do mais recente ao mais antigo. Paginado.")
    @GetMapping("/receitas/{id}/comentarios")
    public ResponseEntity<ComentariosDaReceitaResponse> listar(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho,
            // Padrão: mais recente primeiro. "nota": maior nota primeiro (sem nota vai para o fim).
            @RequestParam(required = false) String ordenarPor) {
        Sort sort = "nota".equals(ordenarPor)
                ? Sort.by(Sort.Order.desc("nota").nullsLast(), Sort.Order.desc("criadoEm"))
                : Sort.by(Sort.Direction.DESC, "criadoEm", "id");
        var pageable = PageRequest.of(
                Math.max(pagina, 0), Math.min(Math.max(tamanho, 1), ReceitaController.TAMANHO_MAXIMO), sort);
        return ResponseEntity.ok(comentarioService.listar(id, pageable));
    }

    @Operation(summary = "Comenta uma receita", description = "texto obrigatório; nota (0 a 5) e foto opcionais.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/receitas/{id}/comentarios")
    public ResponseEntity<ComentarioResponse> criar(@AuthenticationPrincipal Integer usuarioId,
                                                    @PathVariable Integer id,
                                                    @Valid @RequestBody ComentarioRequest request) {
        ComentarioResponse criado = comentarioService.criar(usuarioId, id, request);
        return ResponseEntity.created(URI.create("/receitas/" + id + "/comentarios")).body(criado);
    }

    @Operation(summary = "Edita um comentário", description = "Só o autor.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/comentarios/{id}")
    public ResponseEntity<ComentarioResponse> atualizar(@AuthenticationPrincipal Integer usuarioId,
                                                        @PathVariable Integer id,
                                                        @Valid @RequestBody ComentarioRequest request) {
        return ResponseEntity.ok(comentarioService.atualizar(usuarioId, id, request));
    }

    @Operation(summary = "Apaga um comentário", description = "Só o autor.")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/comentarios/{id}")
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal Integer usuarioId, @PathVariable Integer id) {
        comentarioService.excluir(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
