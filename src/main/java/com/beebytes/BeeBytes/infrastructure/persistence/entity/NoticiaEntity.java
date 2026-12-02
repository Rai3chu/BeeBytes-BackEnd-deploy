package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "noticia")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticiaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_noticia")
    private Long idNoticia;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Column(name = "conteudo", nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @Column(name = "data_postagem", nullable = false)
    private LocalDateTime dataPostagem;

    @Column(name = "id_criador", nullable = false)
    private Long idCriador;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

}
