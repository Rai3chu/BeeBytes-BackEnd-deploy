package com.beebytes.BeeBytes.application.dto.response;

import com.beebytes.BeeBytes.domain.model.entity.Candidatura;
import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import java.time.LocalDateTime;

public record CandidaturaResponse(
        Long id,
        Long idUsuario,
        Long idCandidato,
        String nomeCandidato,
        Long idProjeto,
        String tituloProjeto,
        String mensagem,
        StatusCandidatura status,
        LocalDateTime dataSolicitacao
) {
    public static CandidaturaResponse from(Candidatura c, String nomeCandidato, String tituloProjeto) {
        return new CandidaturaResponse(
                c.getIdCandidatura(),
                c.getIdUsuario(),
                c.getIdUsuario(),
                nomeCandidato,
                c.getIdProjeto(),
                tituloProjeto,
                c.getMensagem(),
                c.getStatusCandidatura(),
                c.getDataSolicitacao());
    }
}