package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.Comentario;

import java.util.List;
import java.util.Map;

public interface ComentarioRepository {

    Comentario salvar(Comentario comentario);

    List<Comentario> listarPorPostagem(Long idPostagem, int pagina, int tamanho);

    Map<Long, Long> contarPorPostagens(List<Long> idsPostagens);

    long contarPorPostagem(Long idPostagem);

}
