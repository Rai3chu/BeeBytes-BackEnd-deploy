package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.oauth.OAuth2UserInfo;
import com.beebytes.BeeBytes.application.dto.request.CadastroRequest;
import com.beebytes.BeeBytes.application.dto.request.LoginRequest;
import com.beebytes.BeeBytes.application.dto.request.RedefinirSenhaRequest;
import com.beebytes.BeeBytes.application.dto.response.JwtResponse;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.infrastructure.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthAppService {


    private static final TipoUsuario TIPO_PADRAO = TipoUsuario.PADRAO;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthAppService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenProvider jwtTokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    //=== Cadastro ===================================================================================================//

    public JwtResponse cadastrar(CadastroRequest request) {

        if (usuarioRepository.buscarPorEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("E-mail já cadastrado!");
        }

        Usuario novoUsuario = new Usuario();
        novoUsuario.setNome(request.getNome());
        novoUsuario.setEmail(request.getEmail());
        novoUsuario.setSenha(passwordEncoder.encode(request.getSenha()));
        novoUsuario.setTipoUsuario(TIPO_PADRAO);

        Usuario usuarioSalvo = usuarioRepository.salvar(novoUsuario);

        String token = jwtTokenProvider.gerarToken(usuarioSalvo.getEmail());

        return montarResposta(token, usuarioSalvo);
    }

    //=== Login =======================================================================================================//

    public JwtResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository.buscarPorEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciais inválidas!"));

        // Conta criada via OAuth (GitHub/Google): não tem senha local
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new RuntimeException(
                    "Esta conta foi criada com GitHub ou Google. Entre pelo botão do provedor.");
        }

        if (!passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            throw new RuntimeException("Credenciais inválidas!");
        }

        String token = jwtTokenProvider.gerarToken(usuario.getEmail());

        return montarResposta(token, usuario);
    }

    //=== Login OAuth - GitHub =======================================================================================//

    public JwtResponse processOAuth2Login(OAuth2UserInfo userInfo) {
        boolean githubLogin = "GITHUB".equalsIgnoreCase(userInfo.provider());
        boolean googleLogin = "GOOGLE".equalsIgnoreCase(userInfo.provider());

        String email = userInfo.email();
        if (email == null || email.isBlank()) {
            email = userInfo.providerId() + "@" + userInfo.provider().toLowerCase() + ".oauth";
        }

        final String emailFinal = email;
        Optional<Usuario> usuarioExistente;
        if (githubLogin) {
            usuarioExistente = usuarioRepository.buscarPorGithubId(userInfo.providerId())
                    .or(() -> usuarioRepository.buscarPorEmail(emailFinal));
        } else if (googleLogin) {
            usuarioExistente = usuarioRepository.buscarPorGoogleId(userInfo.providerId())
                    .or(() -> usuarioRepository.buscarPorEmail(emailFinal));
        } else {
            usuarioExistente = usuarioRepository.buscarPorEmail(emailFinal);
        }

        Usuario usuario = usuarioExistente.orElseGet(() -> {
            Usuario novoUsuario = new Usuario();
            novoUsuario.setNome(
                    userInfo.name() != null && !userInfo.name().isBlank()
                            ? userInfo.name()
                            : "Usuário " + userInfo.provider()
            );
            novoUsuario.setEmail(emailFinal);
            novoUsuario.setTipoUsuario(TIPO_PADRAO);
            novoUsuario.setFotoPerfil(userInfo.avatarUrl());
            if (githubLogin) {
                novoUsuario.setGithubId(userInfo.providerId());
                novoUsuario.setLinkGithub(userInfo.profileUrl());
            } else if (googleLogin) {
                novoUsuario.setGoogleId(userInfo.providerId());
            }
            return usuarioRepository.salvar(novoUsuario);
        });

        if (githubLogin || googleLogin) {
            String savedProviderId = githubLogin ? usuario.getGithubId() : usuario.getGoogleId();
            if (savedProviderId != null && !savedProviderId.equals(userInfo.providerId())) {
                throw new IllegalStateException(
                        "Este e-mail já está vinculado a outra conta de " + userInfo.provider() + "."
                );
            }
            boolean atualizar = false;
            if (githubLogin && usuario.getGithubId() == null) {
                usuario.setGithubId(userInfo.providerId());
                atualizar = true;
            }
            if (googleLogin && usuario.getGoogleId() == null) {
                usuario.setGoogleId(userInfo.providerId());
                atualizar = true;
            }
            if ((usuario.getFotoPerfil() == null || usuario.getFotoPerfil().isBlank())
                    && userInfo.avatarUrl() != null) {
                usuario.setFotoPerfil(userInfo.avatarUrl());
                atualizar = true;
            }
            if (githubLogin
                    && (usuario.getLinkGithub() == null || usuario.getLinkGithub().isBlank())
                    && userInfo.profileUrl() != null) {
                usuario.setLinkGithub(userInfo.profileUrl());
                atualizar = true;
            }
            if ((usuario.getNome() == null || usuario.getNome().isBlank())
                    && userInfo.name() != null) {
                usuario.setNome(userInfo.name());
                atualizar = true;
            }
            if (atualizar) {
                usuario = usuarioRepository.salvar(usuario);
            }
        }

        String token = jwtTokenProvider.gerarToken(usuario.getEmail());

        return new JwtResponse(
                token,
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipoUsuario() != null ? usuario.getTipoUsuario().name() : null,
                usuario.getFotoPerfil(),
                usuario.getLinkGithub()
        );
    }

    //=== Esqueci minha senha (versão simples, sem e-mail) ===========================================================//

    public void redefinirSenha(RedefinirSenhaRequest request) {
        final String mensagemGenerica = "Não foi possível redefinir a senha com os dados informados.";

        Usuario usuario = usuarioRepository.buscarPorEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException(mensagemGenerica));

        // Conta criada via GitHub/Google não tem senha local
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new RuntimeException(
                    "Esta conta foi criada com GitHub ou Google. Entre pelo botão do provedor.");
        }

        String nomeSalvo = usuario.getNome() == null ? "" : usuario.getNome().trim();
        String nomeInformado = request.getNome().trim();
        if (!nomeSalvo.equalsIgnoreCase(nomeInformado)) {
            throw new RuntimeException(mensagemGenerica);
        }

        usuario.setSenha(passwordEncoder.encode(request.getNovaSenha()));
        usuarioRepository.salvar(usuario);
    }

    //=== Auxiliar ====================================================================================================//

    // Aceita tipoUsuario nulo (contas antigas) sem lançar NullPointerException
    private JwtResponse montarResposta(String token, Usuario usuario) {
        String tipo = usuario.getTipoUsuario() != null ? usuario.getTipoUsuario().name() : null;
        return new JwtResponse(
                token,
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                tipo,
                usuario.getFotoPerfil(),
                usuario.getLinkGithub()
        );
    }
}
