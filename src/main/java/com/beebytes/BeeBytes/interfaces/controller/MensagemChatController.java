package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.MensagemChatRequestDTO;
import com.beebytes.BeeBytes.application.dto.response.MensagemChatResponseDTO;
import com.beebytes.BeeBytes.application.service.MensagemChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/projetos/{idProjeto}/mensagens")
public class MensagemChatController {

    private final MensagemChatService service;

    public MensagemChatController(MensagemChatService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<MensagemChatResponseDTO> enviar(
            @PathVariable Long idProjeto,
            @Valid @RequestBody MensagemChatRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.enviar(idProjeto, request));
    }

    @GetMapping
    public ResponseEntity<List<MensagemChatResponseDTO>> listar(@PathVariable Long idProjeto) {
        return ResponseEntity.ok(service.listarPorProjeto(idProjeto));
    }
}