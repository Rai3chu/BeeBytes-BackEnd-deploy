package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;

import java.util.List;

public record ProjetoDTO(
        Long idProjeto,
        Long idCriador,
        String nomeProjeto,
        String descricao,
        StatusProjeto statusProjeto,
        List<String> tecnologias,
        List<String> tipoProjeto
) {}