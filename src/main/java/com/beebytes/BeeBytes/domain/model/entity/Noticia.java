package com.beebytes.BeeBytes.domain.model.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Noticia {
    private Long idNoticia;
    private String titulo;
    private String conteudo;
    private LocalDateTime dataPostagem;
    private Long idCriador;
    private String imagemUrl;
}
