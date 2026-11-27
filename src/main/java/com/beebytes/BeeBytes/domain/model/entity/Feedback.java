package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Feedback {
    private Long idFeedback;
    private Long idAvaliador;
    private Long idAvaliado;
    private Long idProjeto;
    private Integer notaTecnica;
    private String comentario;
    private LocalDateTime dataEnvio;
}