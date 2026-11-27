package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "postagens")
public class PostagemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_postagem")
    private Long id;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @Column(name = "conteudo", nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @Column(name = "data_criacao", nullable = false)
    private Instant dataCriacao;

    protected PostagemEntity() { }

    public PostagemEntity(Long id, Long idUsuario, String conteudo, Instant dataCriacao) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.conteudo = conteudo;
        this.dataCriacao = dataCriacao;
    }

    public Long getId() { return id; }
    public Long getIdUsuario() { return idUsuario; }
    public String getConteudo() { return conteudo; }
    public Instant getDataCriacao() { return dataCriacao; }
}
