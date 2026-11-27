package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.entity.MensagemChat;

import java.time.LocalDateTime;

public record MensagemChatResponseDTO(
        Long idMensagem,
        Long idProjeto,
        Long idAutor,
        String conteudo,
        LocalDateTime dataEnvio
) {
    public static MensagemChatResponseDTO from(MensagemChat m) {
        return new MensagemChatResponseDTO(
                m.getIdMensagem(), m.getIdProjeto(), m.getIdUsuario(),
                m.getConteudo(), m.getDataEnvio());
    }
}