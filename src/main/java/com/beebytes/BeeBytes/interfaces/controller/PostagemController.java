package com.beebytes.BeeBytes.interfaces.controller;


import com.beebytes.BeeBytes.application.dto.request.CriarPostagemDTO;
import com.beebytes.BeeBytes.application.dto.response.PostagemResponseDTO;
import com.beebytes.BeeBytes.application.service.PostagemAppService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/postagens")
public class PostagemController {

    private final PostagemAppService postagemAppService;

    public PostagemController(PostagemAppService postagemAppService) {
        this.postagemAppService = postagemAppService;
    }

     @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostagemResponseDTO> criar(
            @Valid @ModelAttribute CriarPostagemDTO dto,
            @RequestParam(value = "imagem", required = false) MultipartFile imagem,
            Authentication authentication) {
        PostagemResponseDTO criada = postagemAppService.criar(authentication.getName(), dto, imagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @GetMapping
    public List<PostagemResponseDTO> feed(@RequestParam(defaultValue = "0") int pagina,
                                          @RequestParam(defaultValue = "20") int tamanho) {
        return postagemAppService.listarFeed(pagina, tamanho);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPostagem(@PathVariable Long id, Authentication authentication) {
        postagemAppService.deletarPostagem(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    private Long extrairIdUsuario(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}
