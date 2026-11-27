package com.beebytes.BeeBytes.infrastructure.persistence.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusKanban;
import com.beebytes.BeeBytes.domain.model.enums.StatusPr;
import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "tarefas")
public class TarefaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tarefa")
    private Long id;

    @Column(name = "id_projeto", nullable = false)
    private Long idProjeto;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    // --- NOVOS CAMPOS DO FRONT-END ---

    @Column(name = "descricao", length = 1000)
    private String descricao;

    @Column(name = "link_repositorio", length = 255)
    private String linkRepositorio;

    // Cria uma tabela auxiliar "tarefa_links" ligada pelo id_tarefa
    @ElementCollection
    @CollectionTable(name = "tarefa_links", joinColumns = @JoinColumn(name = "id_tarefa"))
    @Column(name = "url")
    private List<String> links = new ArrayList<>();

    // Cria uma tabela auxiliar "tarefa_responsaveis" ligada pelo id_tarefa
    @ElementCollection
    @CollectionTable(name = "tarefa_responsaveis", joinColumns = @JoinColumn(name = "id_tarefa"))
    @Column(name = "id_usuario")
    private List<Long> idsResponsaveis = new ArrayList<>();

    // ---------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status_kanban", nullable = false, length = 50)
    private StatusTarefa statusTarefa;

    @Column(name = "url_pull_request", length = 255)
    private String urlPullRequest;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pr", length = 50)
    private StatusPr statusPr;


    public static TarefaEntity novo() {
        return new TarefaEntity();
    }
}
