package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.CandidaturaRequest;
import com.beebytes.BeeBytes.application.dto.response.CandidaturaResponse;
import com.beebytes.BeeBytes.application.service.CandidaturaAppService;
import com.beebytes.BeeBytes.infrastructure.security.JwtAuthenticationFilter;
import com.beebytes.BeeBytes.infrastructure.security.UsuarioLogadoResolver;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {

    private final CandidaturaAppService service;
    private final UsuarioLogadoResolver usuarioLogado;

    public CandidaturaController(CandidaturaAppService service, UsuarioLogadoResolver usuarioLogado) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;
    }

    @PostMapping
    public ResponseEntity<CandidaturaResponse> candidatar(@Valid @RequestBody CandidaturaRequest request,
                                                          Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.candidatar(usuarioLogado.id(auth), request));
    }

    @GetMapping("/minhas")
    public List<CandidaturaResponse> minhas(Authentication auth) {
        return service.listarMinhas(usuarioLogado.id(auth));
    }

    @GetMapping("/projeto/{idProjeto}")
    public List<CandidaturaResponse> porProjeto(@PathVariable Long idProjeto, Authentication auth) {
        return service.listarPorProjeto(usuarioLogado.id(auth), idProjeto);
    }

    @PatchMapping("/{id}/aprovar")
    public CandidaturaResponse aprovar(@PathVariable Long id, Authentication auth) {
        return service.aprovar(usuarioLogado.id(auth), id);
    }

    @PatchMapping("/{id}/rejeitar")
    public CandidaturaResponse rejeitar(@PathVariable Long id, Authentication auth) {
        return service.rejeitar(usuarioLogado.id(auth), id);
    }

    @PatchMapping("/{id}/cancelar")
    public CandidaturaResponse cancelar(@PathVariable Long id, Authentication auth) {
        return service.cancelar(usuarioLogado.id(auth), id);
    }

    @GetMapping("/recebidas")
    public List<CandidaturaResponse> recebidas(Authentication auth) {
        return service.listarRecebidasPendentes(usuarioLogado.id(auth));
    }
}