package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusCandidatura;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidaturas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidaturaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_candidatura")
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "id_projeto", nullable = false)
    private Long idProjeto;

    @Column(length = 1000)
    private String mensagem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusCandidatura status;

    @Column(name = "data_solicitacao", nullable = false)
    private LocalDateTime dataSolicitacao;


}