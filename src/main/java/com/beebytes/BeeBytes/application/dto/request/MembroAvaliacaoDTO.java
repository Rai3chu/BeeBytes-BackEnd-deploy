package com.beebytes.BeeBytes.application.dto.request;

public record MembroAvaliacaoDTO(
        Long idUsuario,
        String nome,
        boolean jaAvaliado
) {}
