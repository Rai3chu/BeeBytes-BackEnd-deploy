package com.beebytes.BeeBytes.domain.model.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Candidatura {

    private Long idCandidatura;
    private Long idUsuario;
    private Long idProjeto;
    private String mensagem;
    private StatusCandidatura statusCandidatura;
    private LocalDateTime dataSolicitacao;
}