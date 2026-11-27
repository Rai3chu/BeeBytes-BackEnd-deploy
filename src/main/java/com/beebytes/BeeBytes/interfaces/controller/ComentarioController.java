package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.CriarComentarioDTO;
import com.beebytes.BeeBytes.application.dto.response.ComentarioResponseDTO;
import com.beebytes.BeeBytes.application.service.ComentarioAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/postagens/{idPostagem}/comentarios")
public class ComentarioController {

    private final ComentarioAppService comentarioAppService;

    public ComentarioController(ComentarioAppService comentarioAppService) {
        this.comentarioAppService = comentarioAppService;
    }

    @PostMapping
    public ResponseEntity<ComentarioResponseDTO> criar(@PathVariable Long idPostagem,
                                                       @Valid @RequestBody CriarComentarioDTO dto,
                                                       Authentication authentication) {
        ComentarioResponseDTO criado =
                comentarioAppService.criar(authentication.getName(), idPostagem, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping
    public List<ComentarioResponseDTO> listar(@PathVariable Long idPostagem,
                                              @RequestParam(defaultValue = "0") int pagina,
                                              @RequestParam(defaultValue = "20") int tamanho) {
        return comentarioAppService.listar(idPostagem, pagina, tamanho);
    }
}
