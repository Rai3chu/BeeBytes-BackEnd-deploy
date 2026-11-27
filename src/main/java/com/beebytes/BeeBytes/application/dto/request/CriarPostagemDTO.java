package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarPostagemDTO(
        @NotBlank(message = "Escreva algo antes de publicar.")
        @Size(max = 3000, message = "A publicação pode ter no máximo 3000 caracteres.")
        String conteudo
) { }
