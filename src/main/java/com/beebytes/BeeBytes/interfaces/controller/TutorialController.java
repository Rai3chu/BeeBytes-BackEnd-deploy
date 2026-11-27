package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.ConcluirTutorialDTO;
import com.beebytes.BeeBytes.application.dto.response.SeloResponseDTO;
import com.beebytes.BeeBytes.application.service.SeloAppService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutoriais")
public class TutorialController {

    private final SeloAppService seloAppService;

    public TutorialController(SeloAppService seloAppService) {
        this.seloAppService = seloAppService;
    }

    /** tipo = desenvolvedor | lider. O usuário vem do JWT (subject = e-mail), nunca do body. */
    @PostMapping("/{tipo}/concluir")
    public ResponseEntity<SeloResponseDTO> concluir(@PathVariable String tipo,
                                                    @RequestBody ConcluirTutorialDTO corpo,
                                                    Authentication authentication) {
        return ResponseEntity.ok(seloAppService.conquistar(authentication.getName(), tipo, corpo.stack()));
    }
}
