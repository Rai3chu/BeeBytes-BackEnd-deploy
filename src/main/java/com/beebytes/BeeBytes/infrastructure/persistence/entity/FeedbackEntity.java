package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_avaliador", "id_avaliado", "id_projeto"}))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FeedbackEntity {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_feedback")
    private Long idFeedback;

    @Column(name = "id_avaliador", nullable = false)
    private Long idAvaliador;

    @Column(name = "id_avaliado", nullable = false)
    private Long idAvaliado;

    @Column(name = "id_projeto", nullable = false)
    private Long idProjeto;

    @Column(name = "nota_tecnica", nullable = false)
    private Integer notaTecnica;

    @Column(name = "comentario", nullable = false, columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "data_envio", nullable = false)
    private LocalDateTime dataEnvio;
}
