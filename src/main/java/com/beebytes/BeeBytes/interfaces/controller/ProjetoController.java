    package com.beebytes.BeeBytes.interfaces.controller;

    import com.beebytes.BeeBytes.application.dto.request.CadastroProjetoRequest;
    import com.beebytes.BeeBytes.application.dto.request.EncerrarProjetoRequest;
    import com.beebytes.BeeBytes.application.dto.response.MembroProjetoDTO;
    import com.beebytes.BeeBytes.application.dto.response.ProjetoDTO;
    import com.beebytes.BeeBytes.application.dto.response.ProjetoEnumResponse;
    import com.beebytes.BeeBytes.application.dto.response.ProjetoLiderDTO;
    import com.beebytes.BeeBytes.application.dto.response.ProjetoStatusDTO;
    import com.beebytes.BeeBytes.application.service.ListarProjetos;
    import com.beebytes.BeeBytes.application.service.ProjetoAppService;
    import com.beebytes.BeeBytes.application.service.ProjetoMembrosService;
    import com.beebytes.BeeBytes.domain.model.entity.Projeto;
    import com.beebytes.BeeBytes.domain.model.entity.Usuario;
    import com.beebytes.BeeBytes.domain.repository.ProjetoRepository;
    import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
    import com.beebytes.BeeBytes.interfaces.exception.RecursoNaoEncontradoException;
    import jakarta.validation.Valid;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.data.domain.Page;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.security.authentication.AnonymousAuthenticationToken;
    import org.springframework.security.core.Authentication;
    import org.springframework.web.bind.annotation.*;
    import org.springframework.web.server.ResponseStatusException;

    import java.util.List;
    import java.util.function.Supplier;

    @RestController
    @RequestMapping("/api/projetos")
    @CrossOrigin(origins = "*") // Permite chamadas do React
    public class ProjetoController {

        private static final Logger log = LoggerFactory.getLogger(ProjetoController.class);

        private final ProjetoAppService projetoAppService;
        private final ListarProjetos listarProjetos;
        private final ProjetoRepository projetoRepository;
        private final ProjetoMembrosService membrosService;
        private final UsuarioRepository usuarioRepository;

        public ProjetoController(ProjetoAppService projetoAppService,
                                 ListarProjetos listarProjetos,
                                 ProjetoRepository projetoRepository,
                                 ProjetoMembrosService membrosService,
                                 UsuarioRepository usuarioRepository) {
            this.projetoAppService = projetoAppService;
            this.listarProjetos = listarProjetos;
            this.projetoRepository = projetoRepository;
            this.membrosService = membrosService;
            this.usuarioRepository = usuarioRepository;
        }

        //=== Obter Enums ===============================================================================================//

        @GetMapping("/enums")
        public ResponseEntity<ProjetoEnumResponse> obterEnums() {
            return ResponseEntity.ok(projetoAppService.obterEnums());
        }

        //=== Cadastrar Projeto ===========================================================================================//

        @PostMapping("/cadastroprojeto")
        public ResponseEntity<?> cadastrarProjeto(@Valid @RequestBody CadastroProjetoRequest request) {
            log.info("Iniciando processo de cadastro para o Projeto: {}", request.getNomeProjeto());

            try {
                Projeto projetoSalvo = projetoAppService.cadastrarProjeto(request);
                log.info("Projeto cadastrado com sucesso: {}", projetoSalvo.getNomeProjeto());
                return ResponseEntity.status(HttpStatus.CREATED).body(projetoSalvo);
            } catch (RuntimeException e) {
                log.error("Erro ao cadastrar projeto {}: {}", request.getNomeProjeto(), e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
            }
        }

        //=== Listar Projetos ===========================================================================================//

        @GetMapping
        public ResponseEntity<Page<ProjetoDTO>> listarProjetos(
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size
        ) {
            return ResponseEntity.ok(listarProjetos.executar(page, size));
        }

        //=== Líder do Projeto ==========================================================================================//

        @GetMapping("/{idProjeto}/lider")
        public ProjetoLiderDTO buscarLider(@PathVariable Long idProjeto) {
            Projeto projeto = projetoRepository.buscarPorId(idProjeto)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto não encontrado."));
            return new ProjetoLiderDTO(projeto.getIdProjeto(), projeto.getIdCriador());
        }

        //=== Membros do Projeto ========================================================================================//

        @GetMapping("/{idProjeto}/membros")
        public List<MembroProjetoDTO> membros(@PathVariable Long idProjeto) {
            return membrosService.listar(idProjeto);
        }

        //=== Projetos do Usuário =======================================================================================//

        @GetMapping("/usuario/{idUsuario}")
        public ResponseEntity<List<Projeto>> listarPorUsuario(@PathVariable Long idUsuario) {
            return ResponseEntity.ok(projetoAppService.listarPorUsuario(idUsuario));
        }

        //=== Status do Projeto =========================================================================================//

        @GetMapping("/{idProjeto}/status")
        public ProjetoStatusDTO status(@PathVariable Long idProjeto) {
            return paraStatusDTO(projetoAppService.buscarPorId(idProjeto));
        }

        //=== Concluir / Cancelar =======================================================================================//

        @PatchMapping("/{idProjeto}/finalizar")
        public ResponseEntity<?> finalizar(@PathVariable Long idProjeto, Authentication auth) {
            Long idUsuario = idDoUsuarioLogado(auth);
            return encerrar(() -> projetoAppService.finalizarProjeto(idProjeto, idUsuario));
        }

        @PatchMapping("/{idProjeto}/cancelar")
        public ResponseEntity<?> cancelar(@PathVariable Long idProjeto,
                                          @RequestBody EncerrarProjetoRequest req,
                                          Authentication auth) {
            Long idUsuario = idDoUsuarioLogado(auth);
            return encerrar(() -> projetoAppService.cancelarProjeto(idProjeto, idUsuario, req.motivo()));
        }

        private ResponseEntity<?> encerrar(Supplier<Projeto> acao) {
            try {
                return ResponseEntity.ok(paraStatusDTO(acao.get()));
            } catch (IllegalStateException e) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(e.getMessage());
            }
        }

        private ProjetoStatusDTO paraStatusDTO(Projeto p) {
            return new ProjetoStatusDTO(p.getIdProjeto(), p.getStatusProjeto(),
                    p.getDataEncerramento(), p.getMotivoCancelamento());
        }

        //=== Excluir Projeto ===========================================================================================//

        @DeleteMapping("/{idProjeto}")
        public ResponseEntity<Void> excluir(@PathVariable Long idProjeto, Authentication auth) {
            Long idUsuario = idDoUsuarioLogado(auth);
            projetoAppService.excluirProjeto(idProjeto, idUsuario);
            return ResponseEntity.noContent().build();
        }

        //=== Usuário autenticado =======================================================================================//

        private Long idDoUsuarioLogado(Authentication auth) {
            if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado.");
            }

            String email = auth.getName();

            return usuarioRepository.buscarPorEmail(email)
                    .map(Usuario::getId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED, "Usuário do token não encontrado."));
        }

        //=== Detalhes do Projeto =======================================================================================//

        @GetMapping("/{idProjeto}")
        public ResponseEntity<Projeto> buscarProjetoPorId(@PathVariable Long idProjeto) {
            try {
                Projeto projeto = projetoAppService.buscarPorId(idProjeto);
                return ResponseEntity.ok(projeto);
            } catch (Exception e) {
                log.error("Erro ao buscar projeto {}: {}", idProjeto, e.getMessage());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
        }
    }