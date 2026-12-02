package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.entity.Selo;
import java.time.LocalDateTime;

public record SeloResponseDTO(
        String tipo,
        String stack,
        LocalDateTime dataConquista,
        boolean fixado,
        boolean exclusivo
) {
    public SeloResponseDTO(String tipo, String stack, LocalDateTime dataConquista, boolean fixado) {
        this(tipo, stack, dataConquista, fixado, false);
    }

    public static SeloResponseDTO de(Selo s) {
        return new SeloResponseDTO(
                s.getTipo().getSlug(),
                s.getStack().getSlug(),
                s.getDataConquista(),
                s.isFixado(),
                false);
    }

    public static SeloResponseDTO admin() {
        return new SeloResponseDTO("admin", null, null, true, true);
    }
}