package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.response.CurtidaResponseDTO;
import com.beebytes.BeeBytes.application.service.CurtidaAppService;
import com.beebytes.BeeBytes.infrastructure.security.UsuarioLogadoResolver;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/postagens/{idPostagem}/curtidas")
public class CurtidaController {

    private final CurtidaAppService service;
    private final UsuarioLogadoResolver usuarioLogado;

    public CurtidaController(CurtidaAppService service, UsuarioLogadoResolver usuarioLogado) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;
    }

    /** Curtir ou descurtir (toggle). O usuário vem do token, nunca do body. */
    @PostMapping
    public CurtidaResponseDTO curtir(@PathVariable Long idPostagem, Authentication auth) {
        return service.alternar(usuarioLogado.id(auth), idPostagem);
    }
}