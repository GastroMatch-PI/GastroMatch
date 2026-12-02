package com.gastromatch.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.AtualizarUsuarioRequest;
import com.gastromatch.dto.TrocaSenhaRequest;
import com.gastromatch.dto.UsuarioResponse;
import com.gastromatch.dto.AtualizarPerfilUsuarioRequest;
import com.gastromatch.service.UsuarioService;
import jakarta.validation.Valid;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Usuário", description = "Dados e senha da conta logada.")
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // O JwtAuthFilter coloca o id do usuário como principal; o Spring o injeta aqui.
    @Operation(summary = "Dados da conta logada")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> perfil(@AuthenticationPrincipal Integer usuarioId) {
        return ResponseEntity.ok(usuarioService.buscarPorId(usuarioId));
    }

    @Operation(summary = "Troca a senha da conta logada")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/me/senha")
    public ResponseEntity<Void> trocarSenha(@AuthenticationPrincipal Integer usuarioId,
                                            @Valid @RequestBody TrocaSenhaRequest request) {
        usuarioService.trocarSenha(usuarioId, request);
        return ResponseEntity.noContent().build();
    }

    // A issue original (B19) pedia PATCH; fica PUT para seguir a convenção das outras
    // rotas .../me (ChefController, NutricionistaController, RestauranteController).
    @Operation(summary = "Atualiza os dados da conta logada")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/me")
    public ResponseEntity<UsuarioResponse> atualizar(@AuthenticationPrincipal Integer usuarioId,
                                                      @Valid @RequestBody AtualizarUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.atualizar(usuarioId, request));
    }
}
