package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Tarefa;

import java.util.List;
import java.util.Optional;

public interface TarefaRepository {
    Tarefa salvar (Tarefa tarefa);
    Optional<Tarefa> buscarPorId(Long id);
    List<Tarefa> listarPorProjeto(Long idProjeto);
}
