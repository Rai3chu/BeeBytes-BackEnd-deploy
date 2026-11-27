package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//Não carrega id_usuario (vem do JWT) nem data_envio (definida pelo servidor).
public record MensagemChatRequestDTO(
        @NotBlank(message = "O conteúdo da mensagem é obrigatório")
        @Size(max = 5000, message = "A mensagem deve ter no máximo 5000 caracteres")
        String conteudo
) {}