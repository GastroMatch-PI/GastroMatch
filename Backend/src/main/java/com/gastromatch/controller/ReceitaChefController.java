package com.gastromatch.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gastromatch.dto.DicaRequest;
import com.gastromatch.dto.DicaResponse;
import com.gastromatch.dto.EtapaRequest;
import com.gastromatch.dto.EtapaResponse;
import com.gastromatch.dto.ReceitaDetalheResponse;
import com.gastromatch.dto.ReceitaRequest;
import com.gastromatch.dto.ReordenarEtapasRequest;
import com.gastromatch.service.ReceitaChefService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Escrita de receitas, etapas e dicas. Exige login e perfil de chef; só o chef dono
 * altera (a checagem fica no service). A leitura pública está no ReceitaController.
 */
@Tag(name = "Receitas (chef)", description = "Criar, editar e apagar receitas, etapas e dicas. Só o chef dono.")
@RestController
@RequestMapping("/receitas")
public class ReceitaChefController {

    private final ReceitaChefService service;

    public ReceitaChefController(ReceitaChefService service) {
        this.service = service;
    }

    @Operation(summary = "Cria uma receita", description = "Só chef. O dono é o chef da conta logada.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ReceitaDetalheResponse> criar(@AuthenticationPrincipal Integer usuarioId,
                                                        @Valid @RequestBody ReceitaRequest request) {
        ReceitaDetalheResponse criada = service.criar(usuarioId, request);
        return ResponseEntity.created(URI.create("/receitas/" + criada.id())).body(criada);
    }

    @Operation(summary = "Edita uma receita", description = "Só o chef dono. Troca os dados e a lista de ingredientes.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<ReceitaDetalheResponse> atualizar(@AuthenticationPrincipal Integer usuarioId,
                                                            @PathVariable Integer id,
                                                            @Valid @RequestBody ReceitaRequest request) {
        return ResponseEntity.ok(service.atualizar(usuarioId, id, request));
    }

    @Operation(summary = "Apaga uma receita", description = "Só o chef dono.")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal Integer usuarioId, @PathVariable Integer id) {
        service.excluir(usuarioId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Adiciona uma etapa", description = "Sem ordem, entra no fim.")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{id}/etapas")
    public ResponseEntity<EtapaResponse> criarEtapa(@AuthenticationPrincipal Integer usuarioId,
                                                    @PathVariable Integer id,
                                                    @Valid @RequestBody EtapaRequest request) {
        EtapaResponse criada = service.criarEtapa(usuarioId, id, request);
        return ResponseEntity.created(URI.create("/receitas/" + id)).body(criada);
    }

    @Operation(summary = "Edita uma etapa")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/etapas/{idEtapa}")
    public ResponseEntity<EtapaResponse> atualizarEtapa(@AuthenticationPrincipal Integer usuarioId,
                                                        @PathVariable Integer id,
                                                        @PathVariable Integer idEtapa,
                                                        @Valid @RequestBody EtapaRequest request) {
        return ResponseEntity.ok(service.atualizarEtapa(usuarioId, id, idEtapa, request));
    }

    @Operation(summary = "Apaga uma etapa")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}/etapas/{idEtapa}")
    public ResponseEntity<Void> excluirEtapa(@AuthenticationPrincipal Integer usuarioId,
                                             @PathVariable Integer id, @PathVariable Integer idEtapa) {
        service.excluirEtapa(usuarioId, id, idEtapa);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Reordena as etapas", description = "Recebe os ids das etapas na nova ordem.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/etapas/ordem")
    public ResponseEntity<Void> reordenarEtapas(@AuthenticationPrincipal Integer usuarioId,
                                                @PathVariable Integer id,
                                                @Valid @RequestBody ReordenarEtapasRequest request) {
        service.reordenarEtapas(usuarioId, id, request.idsEtapas());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Adiciona uma dica ou erro comum à etapa")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{id}/etapas/{idEtapa}/dicas")
    public ResponseEntity<DicaResponse> criarDica(@AuthenticationPrincipal Integer usuarioId,
                                                  @PathVariable Integer id, @PathVariable Integer idEtapa,
                                                  @Valid @RequestBody DicaRequest request) {
        DicaResponse criada = service.criarDica(usuarioId, id, idEtapa, request);
        return ResponseEntity.created(URI.create("/receitas/" + id)).body(criada);
    }

    @Operation(summary = "Edita uma dica")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/etapas/{idEtapa}/dicas/{idDica}")
    public ResponseEntity<DicaResponse> atualizarDica(@AuthenticationPrincipal Integer usuarioId,
                                                      @PathVariable Integer id, @PathVariable Integer idEtapa,
                                                      @PathVariable Integer idDica,
                                                      @Valid @RequestBody DicaRequest request) {
        return ResponseEntity.ok(service.atualizarDica(usuarioId, id, idEtapa, idDica, request));
    }

    @Operation(summary = "Apaga uma dica")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}/etapas/{idEtapa}/dicas/{idDica}")
    public ResponseEntity<Void> excluirDica(@AuthenticationPrincipal Integer usuarioId,
                                            @PathVariable Integer id, @PathVariable Integer idEtapa,
                                            @PathVariable Integer idDica) {
        service.excluirDica(usuarioId, id, idEtapa, idDica);
        return ResponseEntity.noContent().build();
    }
}
