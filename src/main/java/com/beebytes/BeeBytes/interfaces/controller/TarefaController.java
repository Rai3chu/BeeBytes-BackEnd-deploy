package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.AdicionarLinkDTO;
import com.beebytes.BeeBytes.application.dto.request.CriarTarefaDTO;
import com.beebytes.BeeBytes.application.dto.request.MoverTarefaDTO;
import com.beebytes.BeeBytes.application.dto.request.VincularPullRequestDTO;
import com.beebytes.BeeBytes.application.dto.response.TarefaResponseDTO;
import com.beebytes.BeeBytes.application.service.IntegracaoPullRequestAppService;
import com.beebytes.BeeBytes.application.service.TarefaAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TarefaController {

    private final TarefaAppService tarefaService;
    private final IntegracaoPullRequestAppService pullRequestService;

    public TarefaController(TarefaAppService tarefaService, IntegracaoPullRequestAppService pullRequestService) {
        this.tarefaService = tarefaService;
        this.pullRequestService = pullRequestService;
    }

    // Quadro Kanban
    @GetMapping("/projetos/{idProjeto}/tarefas")
    public List<TarefaResponseDTO> listar(@PathVariable Long idProjeto, Authentication auth) {
        return tarefaService.listarPorProjeto(idProjeto, auth.getName());
    }

    @PostMapping("/tarefas")
    public ResponseEntity<TarefaResponseDTO> criar(@Valid @RequestBody CriarTarefaDTO dto, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tarefaService.criar(dto, auth.getName()));
    }

    @PatchMapping("/tarefas/{id}/status")
    public TarefaResponseDTO mover(@PathVariable Long id, @Valid @RequestBody MoverTarefaDTO dto,
                                   Authentication auth) {
        return tarefaService.mover(id, auth.getName(), dto);
    }

    // Pull Request
    @PutMapping("/tarefas/{id}/pull-request")
    public TarefaResponseDTO vincularPullRequest(@PathVariable Long id,
                                                 @Valid @RequestBody VincularPullRequestDTO dto,
                                                 Authentication auth) {
        return pullRequestService.vincular(id, auth.getName(), dto);
    }

    @PostMapping("/tarefas/{id}/pull-request/verificacao")
    public TarefaResponseDTO verificarPullRequest(@PathVariable Long id, Authentication auth) {
        return pullRequestService.verificar(id, auth.getName());
    }

    @PostMapping("/tarefas/{id}/links")
    public TarefaResponseDTO adicionarLink(@PathVariable Long id,
                                           @Valid @RequestBody AdicionarLinkDTO dto,
                                           Authentication auth) {
        return tarefaService.adicionarLink(id, auth.getName(), dto);
    }
}