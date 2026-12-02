package com.gastromatch.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.AuthResponse;
import com.gastromatch.dto.CadastroUsuarioRequest;
import com.gastromatch.dto.LoginRequest;
import com.gastromatch.dto.RefreshTokenRequest;
import com.gastromatch.dto.UsuarioResponse;
import com.gastromatch.service.AuthService;
import com.gastromatch.service.UsuarioService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Autenticação", description = "Cadastro, login, renovação e encerramento da sessão (JWT).")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    public AuthController(UsuarioService usuarioService, AuthService authService) {
        this.usuarioService = usuarioService;
        this.authService = authService;
    }

    // Sem @Valid as anotações do DTO seriam ignoradas.
    @Operation(summary = "Cria uma conta", description = "Recebe email, username e senha. Devolve a conta (201), sem token: faça o login em seguida. 409 se email ou username já existir.")
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody CadastroUsuarioRequest request) {
        UsuarioResponse response = usuarioService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Entra na conta", description = "Devolve accessToken (15 min) e refreshToken (7 dias). 401 com mensagem genérica se os dados não conferirem.")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Renova os tokens", description = "Troca um refreshToken válido por um par novo. O antigo deixa de valer (rotação).")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request.refreshToken()));
    }

    @Operation(summary = "Encerra a sessão", description = "Revoga o refreshToken informado.")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
