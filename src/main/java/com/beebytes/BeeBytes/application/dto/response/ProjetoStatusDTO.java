package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;

import java.time.LocalDateTime;

public record ProjetoStatusDTO(
        Long idProjeto,
        StatusProjeto status,
        LocalDateTime dataEncerramento,
        String motivoCancelamento
) {}
