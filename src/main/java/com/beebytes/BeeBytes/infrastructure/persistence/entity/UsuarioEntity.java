package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nome",nullable = false)
    private String nome;

    @Column(name = "email",nullable = false, unique = true)
    private String email;

    @Column(name = "senha",nullable = true)
    private String senha;

    @Column(name = "foto_perfil")
    private String fotoPerfil;

    @Column(name = "descricao",columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "link_github")
    private String linkGithub;

    @Column(name = "github_id")
    private String githubId;

    @Column(name = "google_id", unique = true)
    private String googleId;

    @Column(name = "tipo_usuario")
    private TipoUsuario tipoUsuario;


    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(
            name = "projeto_tipos",
            joinColumns = @JoinColumn(name = "id_projeto")
    )
    @Column(name = "tipo_projeto")
    private List<TipoProjeto> tipoProjetos;
}