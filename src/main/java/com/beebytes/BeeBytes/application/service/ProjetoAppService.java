package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CadastroProjetoRequest;
import com.beebytes.BeeBytes.application.dto.response.ProjetoEnumResponse;
import com.beebytes.BeeBytes.domain.model.entity.Projeto;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.model.enums.StatusProjeto;
import com.beebytes.BeeBytes.domain.model.enums.Tecnologias;
import com.beebytes.BeeBytes.domain.model.enums.TipoProjeto;
import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.interfaces.exception.AcessoNegadoException;
import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
import com.beebytes.BeeBytes.interfaces.exception.RegraNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjetoAppService {

    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;

    public ProjetoAppService(ProjetoRepository projetoRepository,
                             UsuarioRepository usuarioRepository) {
        this.projetoRepository = projetoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    //=== Obter Enums Puros =========================================================================================//

    public ProjetoEnumResponse obterEnums() {
        return new ProjetoEnumResponse(
                List.of(TipoProjeto.values()),
                List.of(Tecnologias.values()),
                List.of(StatusProjeto.values())
        );
    }

    //=== Cadastro Projeto ===========================================================================================//

    public Projeto cadastrarProjeto(CadastroProjetoRequest request) {

        Usuario criador = (Usuario) usuarioRepository.buscarPorId(request.getIdCriador())
                .orElseThrow(() -> new RuntimeException("Usuário criador não encontrado!"));

        StatusProjeto status = request.getStatusProjeto() != null
                ? request.getStatusProjeto()
                : StatusProjeto.EM_ANDAMENTO;

        Projeto novoProjeto = Projeto.builder()
                .nomeProjeto(request.getNomeProjeto())
                .descricao(request.getDescricao())
                .idCriador(criador.getId())
                .statusProjeto(status)
                .tecnologias(request.getTecnologias())
                .tipoProjeto(request.getTipoProjeto())
                .build();

        return projetoRepository.salvarProjeto(novoProjeto);
    }

    public List<Projeto> listarPorUsuario(Long idUsuario) {
        return projetoRepository.listarPorUsuario(idUsuario);
    }

    //=== Buscar ====================================================================================================//

    public Projeto buscarPorId(Long idProjeto) {
        return projetoRepository.buscarPorId(idProjeto)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
    }

    //=== Concluir / Cancelar =======================================================================================//

    @Transactional
    public Projeto finalizarProjeto(Long idProjeto, Long idUsuario) {
        Projeto projeto = buscarComoLider(idProjeto, idUsuario);
        projeto.finalizar();
        return projetoRepository.salvarProjeto(projeto);
    }

    @Transactional
    public Projeto cancelarProjeto(Long idProjeto, Long idUsuario, String motivo) {
        Projeto projeto = buscarComoLider(idProjeto, idUsuario);
        projeto.cancelar(motivo);
        return projetoRepository.salvarProjeto(projeto);
    }

    //=== Excluir ===================================================================================================//

    @Transactional
    public void excluirProjeto(Long idProjeto, Long idUsuario) {
        Projeto projeto = buscarComoLider(idProjeto, idUsuario);

        if (projeto.getStatusProjeto() != StatusProjeto.CANCELADO) {
            throw new RegraNegocioException("Só é possível excluir projetos cancelados.");
        }

        projetoRepository.excluirProjeto(idProjeto);
    }

    private Projeto buscarComoLider(Long idProjeto, Long idUsuario) {
        Projeto projeto = buscarPorId(idProjeto);
        if (idUsuario == null || !idUsuario.equals(projeto.getIdCriador())) {
            throw new AcessoNegadoException("Apenas o líder do projeto pode realizar esta ação.");
        }
        return projeto;
    }
}