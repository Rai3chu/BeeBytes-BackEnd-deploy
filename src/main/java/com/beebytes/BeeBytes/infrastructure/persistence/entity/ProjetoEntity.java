package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "projetos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_projeto")
    private Long idProjeto;

    @Column(name = "nome_projeto")
    private String nomeProjeto;

    @Column(name = "descricao")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_projeto")
    private StatusProjeto statusProjeto;

    @ManyToOne
    @JoinColumn(name = "id_criador")
    private UsuarioEntity criador;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(
            name = "projeto_tecnologias",
            joinColumns = @JoinColumn(name = "id_projeto")
    )
    @Column(name = "tecnologia")
    private List<Tecnologias> tecnologias;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_projeto")
    private TipoProjeto tipoProjeto;

    @Column(name = "data_encerramento")
    private LocalDateTime dataEncerramento;

    @Column(name = "motivo_cancelamento", length = 500)
    private String motivoCancelamento;
}