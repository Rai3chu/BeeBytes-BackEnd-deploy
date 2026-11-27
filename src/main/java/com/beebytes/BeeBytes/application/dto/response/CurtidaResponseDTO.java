package com.beebytes.BeeBytes.application.dto.response;

public record CurtidaResponseDTO(
        Long idPostagem,
        boolean curtiu,
        long totalCurtidas
) {}