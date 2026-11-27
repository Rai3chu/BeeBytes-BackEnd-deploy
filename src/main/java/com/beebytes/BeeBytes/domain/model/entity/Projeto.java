package com.beebytes.BeeBytes.domain.model.entity;

import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Projeto {

    private Long idProjeto;
    private String nomeProjeto;
    private String descricao;
    private StatusProjeto statusProjeto;
    private Long idCriador;
    private List<Tecnologias> tecnologias;
    private TipoProjeto tipoProjeto;

    // Novos
    private LocalDateTime dataEncerramento;
    private String motivoCancelamento;

    public boolean estaEncerrado() {
        return statusProjeto == StatusProjeto.CONCLUIDO
                || statusProjeto == StatusProjeto.CANCELADO;
    }

    public void finalizar() {
        garantirEmAndamento();
        this.statusProjeto = StatusProjeto.CONCLUIDO;
        this.dataEncerramento = LocalDateTime.now();
    }

    public void cancelar(String motivo) {
        garantirEmAndamento();
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Informe o motivo do cancelamento.");
        }
        this.statusProjeto = StatusProjeto.CANCELADO;
        this.motivoCancelamento = motivo.trim();
        this.dataEncerramento = LocalDateTime.now();
    }

    private void garantirEmAndamento() {
        if (estaEncerrado()) {
            throw new IllegalStateException("O projeto já está encerrado (" + statusProjeto + ").");
        }
    }
}