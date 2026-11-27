package com.beebytes.BeeBytes.domain.repository;

import com.beebytes.BeeBytes.domain.model.entity.MensagemChat;

import java.util.List;

public interface MensagemChatRepository {

    MensagemChat salvar(MensagemChat mensagem);

    List<MensagemChat> listarPorProjeto(Long idProjeto);
}