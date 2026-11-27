package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Comentario;
import com.beebytes.BeeBytes.domain.repository.ComentarioRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.ComentarioEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.ComentarioSpringDataRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class ComentarioRepositoryImpl implements ComentarioRepository {

    private final ComentarioSpringDataRepository springData;

    public ComentarioRepositoryImpl(ComentarioSpringDataRepository springData) {
        this.springData = springData;
    }

    @Override
    public Comentario salvar(Comentario comentario) {
        return paraDominio(springData.save(paraEntity(comentario)));
    }

    @Override
    public List<Comentario> listarPorPostagem(Long idPostagem, int pagina, int tamanho) {
        return springData
                .findByIdPostagemOrderByDataComentarioAsc(idPostagem, PageRequest.of(pagina, tamanho))
                .map(this::paraDominio)
                .getContent();
    }

    @Override
    public Map<Long, Long> contarPorPostagens(List<Long> idsPostagens) {
        return springData.contarPorPostagens(idsPostagens).stream()
                .collect(Collectors.toMap(ComentarioSpringDataRepository.ContagemPorPostagem::getIdPostagem,
                        ComentarioSpringDataRepository.ContagemPorPostagem::getTotal));
    }

    private ComentarioEntity paraEntity(Comentario c) {
        return ComentarioEntity.builder()
                .idComentario(c.getIdComentario())
                .idPostagem(c.getIdPostagem())
                .conteudo(c.getConteudo())
                .dataComentario(c.getDataComentario())
                .idUsuario(c.getIdUsuario())
                .build();
    }

    private Comentario paraDominio(ComentarioEntity e) {
        return new Comentario(e.getIdComentario(), e.getIdPostagem(), e.getConteudo(),
                e.getDataComentario(), e.getIdUsuario());
    }

    @Override
    public long contarPorPostagem(Long idPostagem) {
        return springData.countByIdPostagem(idPostagem);
    }

}
