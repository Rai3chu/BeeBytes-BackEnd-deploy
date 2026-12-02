package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Postagem {

    private Long id;
    private Long idUsuario;
    private String conteudo;
    private Instant dataCriacao;
    private String imagemUrl;

}
