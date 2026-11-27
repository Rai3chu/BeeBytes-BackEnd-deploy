package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.response.SeloResponseDTO;
import com.beebytes.BeeBytes.application.service.SeloAppService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/selos")
public class SeloController {

    private final SeloAppService seloAppService;

    public SeloController(SeloAppService seloAppService) {
        this.seloAppService = seloAppService;
    }

    @GetMapping("/meus")
    public List<SeloResponseDTO> meus(Authentication authentication) {
        return seloAppService.listarDoUsuarioLogado(authentication.getName());
    }

    /** Para o ProfilePage de qualquer usuário (próprio ou de outros). */
    @GetMapping("/usuario/{idUsuario}")
    public List<SeloResponseDTO> doUsuario(@PathVariable Long idUsuario) {
        return seloAppService.listarDoUsuario(idUsuario);
    }

    /** Fixa no perfil o selo do tipo informado (desenvolvedor | lider). */
    @PatchMapping("/{tipo}/fixar")
    public SeloResponseDTO fixar(@PathVariable String tipo, Authentication authentication) {
        return seloAppService.fixar(authentication.getName(), tipo);
    }

    /** Tira o selo de destaque do perfil. */
    @PatchMapping("/desafixar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desafixar(Authentication authentication) {
        seloAppService.desafixar(authentication.getName());
    }
}
