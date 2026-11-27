package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.Date;

@Entity
@Table(name = "comentario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComentarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comentario")
    private Long idComentario;

    @Column(name = "id_postagem")
    private Long idPostagem;

    @Column(name = "conteudo")
    private String conteudo;

    @Column(name = "data_comentario")
    private Instant dataComentario;

    @Column(name = "id_usuario")
    private Long idUsuario;

}
