package com.gastromatch.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.IngredienteRequest;
import com.gastromatch.dto.IngredienteResponse;
import com.gastromatch.service.IngredienteService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Catálogo de ingredientes: GET é público; POST/PUT/DELETE exigem ROLE_ADMIN (SecurityConfig). */
@Tag(name = "Ingredientes", description = "Catálogo de ingredientes. Ler é público; escrever é só ADMIN.")
@RestController
@RequestMapping("/ingredientes")
public class IngredienteController {

    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService ingredienteService) {
        this.ingredienteService = ingredienteService;
    }

    @Operation(summary = "Catálogo de ingredientes", description = "Ordem alfabética; ?nome= filtra por trecho.")
    @GetMapping
    public ResponseEntity<List<IngredienteResponse>> listar(@RequestParam(required = false) String nome) {
        return ResponseEntity.ok(ingredienteService.listar(nome));
    }

    @Operation(summary = "Cadastra um ingrediente", description = "Só ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<IngredienteResponse> criar(@Valid @RequestBody IngredienteRequest request) {
        IngredienteResponse criado = ingredienteService.criar(request);
        return ResponseEntity.created(URI.create("/ingredientes/" + criado.id())).body(criado);
    }

    @Operation(summary = "Edita um ingrediente", description = "Só ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<IngredienteResponse> atualizar(@PathVariable Integer id,
                                                          @Valid @RequestBody IngredienteRequest request) {
        return ResponseEntity.ok(ingredienteService.atualizar(id, request));
    }

    @Operation(summary = "Apaga um ingrediente", description = "Só ADMIN.")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Integer id) {
        ingredienteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
