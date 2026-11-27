package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Noticia;

import java.util.List;
import java.util.Optional;

public interface NoticiaRepository {
    Noticia salvar(Noticia noticia);
    Optional<Noticia> buscarPorId(Long id);
    List<Noticia> listarTodas();
    void deletar(Long id);
}