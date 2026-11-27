package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.request.EditarSenhaDTO;
import com.beebytes.BeeBytes.application.dto.request.EditarUsuarioDTO;
import com.beebytes.BeeBytes.application.dto.response.UsuarioResponseDTO;
import com.beebytes.BeeBytes.application.service.EditarUsuarioService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final EditarUsuarioService editarUsuarioService;

    public UsuarioController(EditarUsuarioService editarUsuarioService) {
        this.editarUsuarioService = editarUsuarioService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(editarUsuarioService.buscarPorId(id, authentication.getName()));
    }

    // nome, e-mail, descrição e GitHub num único PATCH (campos nulos são ignorados)
    @PatchMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> editar(
            @PathVariable Long id,
            @RequestBody EditarUsuarioDTO dto,
            Authentication authentication) {
        return ResponseEntity.ok(editarUsuarioService.editar(id, dto, authentication.getName()));
    }

    // upload da foto de perfil (multipart/form-data, campo "arquivo")
    @PostMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UsuarioResponseDTO> atualizarFoto(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo,
            Authentication authentication) {
        return ResponseEntity.ok(editarUsuarioService.atualizarFoto(id, arquivo, authentication.getName()));
    }

    @PatchMapping("/{id}/senha")
    public ResponseEntity<Void> editarSenha(
            @PathVariable Long id,
            @RequestBody EditarSenhaDTO dto) {
        editarUsuarioService.editarSenha(id, dto);
        return ResponseEntity.noContent().build();
    }
}