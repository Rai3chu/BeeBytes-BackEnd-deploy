package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MensagemChat {

    private Long idMensagem;
    private Long idProjeto;
    private Long idUsuario;
    private String conteudo;
    private LocalDateTime dataEnvio;

}
