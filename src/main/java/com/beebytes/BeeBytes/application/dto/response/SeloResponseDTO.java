package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.entity.Selo;

import java.time.LocalDateTime;

/** tipo e stack em slug (ex.: "lider", "front"). O ícone do selo é desenhado no front a partir deles. */
public record SeloResponseDTO(
        String tipo,
        String stack,
        LocalDateTime dataConquista,
        boolean fixado
) {
    public static SeloResponseDTO de(Selo s) {
        return new SeloResponseDTO(
                s.getTipo().getSlug(),
                s.getStack().getSlug(),
                s.getDataConquista(),
                s.isFixado());
    }
}
