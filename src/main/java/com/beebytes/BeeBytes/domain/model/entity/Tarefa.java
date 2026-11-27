package com.beebytes.BeeBytes.domain.model.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusKanban;
import com.beebytes.BeeBytes.domain.model.enums.StatusPr;
import com.beebytes.BeeBytes.domain.model.enums.StatusTarefa;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tarefa {

    private Long id;
    private Long idProjeto;
    private String titulo;

    private String descricao;
    private String linkRepositorio;
    @Builder.Default
    private List<String> links = new ArrayList<>();
    @Builder.Default
    private List<Long> idsResponsaveis = new ArrayList<>();

    private StatusTarefa statusTarefa;
    private String urlPullRequest;
    private StatusPr statusPr;

}
