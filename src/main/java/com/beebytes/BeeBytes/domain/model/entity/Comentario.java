package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;

import java.time.Instant;
import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comentario {

    private Long idComentario;
    private Long idPostagem;
    private String conteudo;
    private Instant dataComentario;
    private Long idUsuario;

}
