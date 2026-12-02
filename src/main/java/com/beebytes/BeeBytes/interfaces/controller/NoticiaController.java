package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.CriarNoticiaDTO;
import com.beebytes.BeeBytes.application.dto.response.NoticiaResponseDTO;
import com.beebytes.BeeBytes.application.service.NoticiaAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/noticias")
public class NoticiaController {

    private final NoticiaAppService noticiaAppService;

    public NoticiaController(NoticiaAppService noticiaAppService) {
        this.noticiaAppService = noticiaAppService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<NoticiaResponseDTO> criar(
            Authentication authentication,
            @Valid @ModelAttribute CriarNoticiaDTO dto,
            @RequestParam(value = "imagem", required = false) MultipartFile imagem) {
        NoticiaResponseDTO criada = noticiaAppService.criar(authentication.getName(), dto, imagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping
    public List<NoticiaResponseDTO> listar() {
        return noticiaAppService.listar();
    }

    @GetMapping("/{id}")
    public NoticiaResponseDTO buscar(@PathVariable Long id) {
        return noticiaAppService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(Authentication authentication, @PathVariable Long id) {
        noticiaAppService.deletar(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
