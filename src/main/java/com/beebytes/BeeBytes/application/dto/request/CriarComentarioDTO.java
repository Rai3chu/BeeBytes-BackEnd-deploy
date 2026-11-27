package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarComentarioDTO(
        @NotBlank(message = "O comentário não pode ser vazio")
        @Size(max = 1000, message = "A mensagem não pode ter mais de 1000 caracteres")
        String conteudo
) {}
