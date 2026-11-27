package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarNoticiaDTO(
        @NotBlank @Size(max = 200) String titulo,
        @NotBlank String conteudo
) {}