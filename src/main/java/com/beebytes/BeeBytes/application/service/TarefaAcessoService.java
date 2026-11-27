package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.entity.Tarefa;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.AcessoNegadoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Regras de acesso do quadro: líder = criador do projeto; responsável = dev atribuído e ainda membro. */
@Service
public class TarefaAcessoService {

    private final UsuarioRepository usuarioRepository;
    private final ProjetoRepository projetoRepository;
    private final ProjetoMembrosService membrosService;

    public TarefaAcessoService(UsuarioRepository usuarioRepository,
                               ProjetoRepository projetoRepository,
                               ProjetoMembrosService membrosService) {
        this.usuarioRepository = usuarioRepository;
        this.projetoRepository = projetoRepository;
        this.membrosService = membrosService;
    }

    private Usuario resolver(String email) {
        return usuarioRepository.buscarPorEmail(email)
                .orElseThrow(() -> new AcessoNegadoException("Usuário não encontrado."));
    }

    private Projeto buscarProjeto(Long idProjeto) {
        return projetoRepository.buscarPorId(idProjeto)
                .orElseThrow(() -> new AcessoNegadoException("Projeto não encontrado."));
    }

    private boolean ehLider(Usuario usuario, Projeto projeto) {
        return usuario.getId().equals(projeto.getIdCriador());
    }

    /** IDs de todos os membros do projeto, incluindo o líder */
    private Set<Long> idsMembros(Long idProjeto) {
        return membrosService.idsMembros(idProjeto);
    }

    private boolean ehResponsavelAtivo(Tarefa tarefa, Usuario usuario) {
        return tarefa.getIdsResponsaveis() != null
                && tarefa.getIdsResponsaveis().contains(usuario.getId())
                && idsMembros(tarefa.getIdProjeto()).contains(usuario.getId());
    }

    public void exigirMembro(Long idProjeto, String emailUsuario) {
        Usuario usuario = resolver(emailUsuario);
        if (!idsMembros(idProjeto).contains(usuario.getId())) {
            throw new AcessoNegadoException("Você não participa deste projeto.");
        }
    }

    public void exigirLiderDoProjeto(Long idProjeto, String emailUsuario) {
        Usuario usuario = resolver(emailUsuario);
        if (!ehLider(usuario, buscarProjeto(idProjeto))) {
            throw new AcessoNegadoException("Apenas o líder do projeto pode criar tarefas.");
        }
    }

    /** Toda atribuição de responsáveis precisa ser a membros reais do projeto. */
    public void exigirTodosMembros(Long idProjeto, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        if (!idsMembros(idProjeto).containsAll(ids)) {
            throw new RegraNegocioException("Só é possível atribuir a tarefa a membros do projeto.");
        }
    }

    public void exigirResponsavel(Tarefa tarefa, String emailUsuario) {
        Usuario usuario = resolver(emailUsuario);
        if (!ehResponsavelAtivo(tarefa, usuario)) {
            throw new AcessoNegadoException(
                    "Apenas um desenvolvedor responsável pela tarefa pode realizar esta ação.");
        }
    }

    public void exigirResponsavelOuLider(Tarefa tarefa, String emailUsuario) {
        Usuario usuario = resolver(emailUsuario);
        boolean lider = ehLider(usuario, buscarProjeto(tarefa.getIdProjeto()));
        if (!lider && !ehResponsavelAtivo(tarefa, usuario)) {
            throw new AcessoNegadoException(
                    "Apenas o líder ou um responsável pela tarefa pode realizar esta ação.");
        }
    }

    public void exigirLider(Tarefa tarefa, String emailUsuario) {
        Usuario usuario = resolver(emailUsuario);
        if (!ehLider(usuario, buscarProjeto(tarefa.getIdProjeto()))) {
            throw new AcessoNegadoException("Apenas o líder do projeto pode validar esta tarefa.");
        }
    }
}