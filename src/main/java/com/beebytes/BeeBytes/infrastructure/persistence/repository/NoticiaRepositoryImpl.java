package com.beebytes.BeeBytes.infrastructure.persistence.repository;


import com.beebytes.BeeBytes.domain.model.entity.Noticia;
import com.beebytes.BeeBytes.domain.repository.NoticiaRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.NoticiaEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.NoticiaSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class NoticiaRepositoryImpl implements NoticiaRepository {

    private final NoticiaSpringDataRepository springDataRepository;

    public NoticiaRepositoryImpl(NoticiaSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Noticia salvar(Noticia noticia) {
        return paraDominio(springDataRepository.save(paraEntity(noticia)));
    }

    @Override
    public Optional<Noticia> buscarPorId(Long id) {
        return springDataRepository.findById(id).map(this::paraDominio);
    }

    @Override
    public List<Noticia> listarTodas() {
        return springDataRepository.findAllByOrderByDataPostagemDesc()
                .stream().map(this::paraDominio).toList();
    }

    @Override
    public void deletar(Long id) {
        springDataRepository.deleteById(id);
    }

    private NoticiaEntity paraEntity(Noticia n) {
        return NoticiaEntity.builder()
                .idNoticia(n.getIdNoticia())
                .titulo(n.getTitulo())
                .conteudo(n.getConteudo())
                .dataPostagem(n.getDataPostagem())
                .idCriador(n.getIdCriador())
                .imagemUrl(n.getImagemUrl())
                .build();
    }

    private Noticia paraDominio(NoticiaEntity e) {
        return new Noticia(e.getIdNoticia(), e.getTitulo(), e.getConteudo(),
                e.getDataPostagem(), e.getIdCriador(), e.getImagemUrl());
    }
}
