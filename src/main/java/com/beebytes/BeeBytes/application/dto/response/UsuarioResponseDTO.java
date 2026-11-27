package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String descricao,
        String fotoPerfil,
        String linkGithub,
        TipoUsuario tipoUsuario
) {}