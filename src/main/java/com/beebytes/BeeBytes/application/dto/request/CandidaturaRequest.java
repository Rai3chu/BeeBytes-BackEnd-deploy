package com.beebytes.BeeBytes.application.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CandidaturaRequest(
        @NotNull(message = "O projeto é obrigatório") Long idProjeto,
        @Size(max = 1000, message = "A mensagem deve ter no máximo 1000 caracteres") String mensagem
) {}