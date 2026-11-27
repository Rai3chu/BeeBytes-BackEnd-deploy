package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.MensagemChat;
import com.beebytes.BeeBytes.domain.repository.MensagemChatRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.MensagemChatEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.MensagemChatSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MensagemChatRepositoryImpl implements MensagemChatRepository {

    private final MensagemChatSpringDataRepository springDataRepository;

    public MensagemChatRepositoryImpl(MensagemChatSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public MensagemChat salvar(MensagemChat mensagem) {
        return toModel(springDataRepository.save(toEntity(mensagem)));
    }

    @Override
    public List<MensagemChat> listarPorProjeto(Long idProjeto) {
        return springDataRepository.findByIdProjetoOrderByDataEnvioAsc(idProjeto)
                .stream().map(this::toModel).toList();
    }

    private MensagemChatEntity toEntity(MensagemChat m) {
        MensagemChatEntity e = new MensagemChatEntity();
        e.setIdMensagem(m.getIdMensagem());
        e.setIdProjeto(m.getIdProjeto());
        e.setIdUsuario(m.getIdUsuario());
        e.setConteudo(m.getConteudo());
        e.setDataEnvio(m.getDataEnvio());
        return e;
    }

    private MensagemChat toModel(MensagemChatEntity e) {
        return new MensagemChat(e.getIdMensagem(), e.getIdProjeto(),
                e.getIdUsuario(), e.getConteudo(), e.getDataEnvio());
    }
}
