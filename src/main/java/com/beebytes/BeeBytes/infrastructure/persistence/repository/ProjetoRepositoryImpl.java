package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.ProjetoEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.UsuarioEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.CandidaturaSpringDataRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.FeedbackSpringDataRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.MensagemChatSpringDataRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.ProjetoSpringDataRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.TarefaSpringDataRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProjetoRepositoryImpl implements ProjetoRepository {

    @PersistenceContext
    private EntityManager em;

    private final ProjetoSpringDataRepository projetoSpringDataRepository;
    private final TarefaSpringDataRepository tarefaSpringDataRepository;
    private final CandidaturaSpringDataRepository candidaturaSpringDataRepository;
    private final FeedbackSpringDataRepository feedbackSpringDataRepository;
    private final MensagemChatSpringDataRepository mensagemChatSpringDataRepository;

    public ProjetoRepositoryImpl(ProjetoSpringDataRepository projetoSpringDataRepository,
                                 TarefaSpringDataRepository tarefaSpringDataRepository,
                                 CandidaturaSpringDataRepository candidaturaSpringDataRepository,
                                 FeedbackSpringDataRepository feedbackSpringDataRepository,
                                 MensagemChatSpringDataRepository mensagemChatSpringDataRepository) {
        this.projetoSpringDataRepository = projetoSpringDataRepository;
        this.tarefaSpringDataRepository = tarefaSpringDataRepository;
        this.candidaturaSpringDataRepository = candidaturaSpringDataRepository;
        this.feedbackSpringDataRepository = feedbackSpringDataRepository;
        this.mensagemChatSpringDataRepository = mensagemChatSpringDataRepository;
    }

    @Override
    public Optional<Projeto> buscarPorId(Long id) {
        return projetoSpringDataRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Projeto salvarProjeto(Projeto projeto) {
        ProjetoEntity entity = toEntity(projeto);
        ProjetoEntity entitySalva = projetoSpringDataRepository.save(entity);
        return toDomain(entitySalva);
    }

    @Override
    public Page<Projeto> listar(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        return projetoSpringDataRepository.findAll(pageable)
                .map(this::toDomain);
    }

    @Override
    public List<Projeto> listarPorUsuario(Long idUsuario) {
        return projetoSpringDataRepository.buscarPorCriador(idUsuario).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void excluirProjeto(Long idProjeto) {
        // Filhos primeiro (tarefa_links e tarefa_responsaveis saem junto com as tarefas)
        tarefaSpringDataRepository.deleteByIdProjeto(idProjeto);
        candidaturaSpringDataRepository.deleteByIdProjeto(idProjeto);
        feedbackSpringDataRepository.deleteByIdProjeto(idProjeto);
        mensagemChatSpringDataRepository.deleteByIdProjeto(idProjeto);

        // Tabelas sem entidade mapeada: só apaga se existirem neste banco
        apagarPorProjetoSeTabelaExistir("projeto_tags", idProjeto);
        apagarPorProjetoSeTabelaExistir("repositorios_projetos", idProjeto);

        // Garante que os filhos já foram apagados antes do projeto
        projetoSpringDataRepository.flush();

        // projeto_tecnologias sai junto (ElementCollection)
        projetoSpringDataRepository.deleteById(idProjeto);
    }

    // O nome da tabela vem sempre de uma constante deste arquivo, nunca do usuário
    private void apagarPorProjetoSeTabelaExistir(String tabela, Long idProjeto) {
        Number existe = (Number) em.createNativeQuery(
                        "SELECT COUNT(*) FROM information_schema.tables " +
                                "WHERE table_schema = DATABASE() AND table_name = :tabela")
                .setParameter("tabela", tabela)
                .getSingleResult();

        if (existe.longValue() > 0) {
            em.createNativeQuery("DELETE FROM " + tabela + " WHERE id_projeto = :id")
                    .setParameter("id", idProjeto)
                    .executeUpdate();
        }
    }

    private Projeto toDomain(ProjetoEntity entity) {
        if (entity == null) return null;

        return Projeto.builder()
                .idProjeto(entity.getIdProjeto())
                .nomeProjeto(entity.getNomeProjeto())
                .descricao(entity.getDescricao())
                .statusProjeto(entity.getStatusProjeto())
                .idCriador(entity.getCriador() != null ? entity.getCriador().getIdUsuario() : null)
                .tecnologias(entity.getTecnologias())
                .tipoProjeto(entity.getTipoProjeto())
                .dataEncerramento(entity.getDataEncerramento())
                .motivoCancelamento(entity.getMotivoCancelamento())
                .build();
    }

    private ProjetoEntity toEntity(Projeto projeto) {
        if (projeto == null) return null;

        ProjetoEntity entity = new ProjetoEntity();
        entity.setIdProjeto(projeto.getIdProjeto());
        entity.setNomeProjeto(projeto.getNomeProjeto());
        entity.setDescricao(projeto.getDescricao());
        entity.setStatusProjeto(projeto.getStatusProjeto());
        entity.setTecnologias(projeto.getTecnologias());
        entity.setTipoProjeto(projeto.getTipoProjeto());
        entity.setDataEncerramento(projeto.getDataEncerramento());
        entity.setMotivoCancelamento(projeto.getMotivoCancelamento());

        if (projeto.getIdCriador() != null) {
            UsuarioEntity criador = new UsuarioEntity();
            criador.setIdUsuario(projeto.getIdCriador());
            entity.setCriador(criador);
        }

        return entity;
    }
}