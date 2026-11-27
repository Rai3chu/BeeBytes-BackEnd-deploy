package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.EditarSenhaDTO;
import com.beebytes.BeeBytes.application.dto.request.EditarUsuarioDTO;
import com.beebytes.BeeBytes.application.dto.response.UsuarioResponseDTO;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EditarUsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ArmazenamentoImagemService armazenamento;

    public EditarUsuarioService(UsuarioRepository usuarioRepository,
                                PasswordEncoder passwordEncoder,
                                ArmazenamentoImagemService armazenamento) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.armazenamento = armazenamento;
    }



    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id, String autenticado) {
        Usuario usuario = buscarUsuarioPorId(id);
        boolean dono = autenticado != null && autenticado.equalsIgnoreCase(usuario.getEmail());
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                dono ? usuario.getEmail() : null,
                usuario.getDescricao(),
                usuario.getFotoPerfil(),
                usuario.getLinkGithub(),
                usuario.getTipoUsuario()
               );

    }

    @Transactional
    public UsuarioResponseDTO editar(Long id, EditarUsuarioDTO dto, String autenticado) {

        Usuario usuario = buscarUsuarioPorId(id);
        validarDono(usuario, autenticado);

        System.out.println("banco=[" + usuario.getEmail() + "] enviado=[" + dto.getEmail() + "]");


        if (dto.getNome() != null && !dto.getNome().isBlank()) {
            usuario.atualizarNome(dto.getNome().trim());
        }

        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            String novoEmail = dto.getEmail().trim();
            if (!novoEmail.equalsIgnoreCase(usuario.getEmail().trim())) {
                validarEmailUnico(novoEmail);
                usuario.atualizarEmail(novoEmail);
            }
        }

        if (dto.getDescricao() != null) {
            usuario.atualizarDescricao(dto.getDescricao());
        }

        if (dto.getLinkGithub() != null) {
            usuario.atualizarLinkGithub(dto.getLinkGithub().trim());
        }

        return toResponse(usuarioRepository.salvar(usuario));
    }

    @Transactional
    public UsuarioResponseDTO atualizarFoto(Long id, MultipartFile arquivo, String autenticado) {
        Usuario usuario = buscarUsuarioPorId(id);
        validarDono(usuario, autenticado);

        String fotoAntiga = usuario.getFotoPerfil();
        String novoCaminho = armazenamento.salvarFotoUsuario(arquivo);

        usuario.atualizarFotoPerfil(novoCaminho);
        Usuario salvo = usuarioRepository.salvar(usuario);

        armazenamento.remover(fotoAntiga); // só depois de gravar
        return toResponse(salvo);
    }

    // ===== Já existentes (mantidos) =====

    // Nome
    @Transactional
    public Usuario editarNome(Long id, String novoNome) {
        Usuario usuario = buscarUsuarioPorId(id);

        usuario.atualizarNome(novoNome);

        return usuarioRepository.salvar(usuario);
    }

    // Email
    @Transactional
    public Usuario editarEmail(Long id, String novoEmail) {
        Usuario usuario = buscarUsuarioPorId(id);

        if (!usuario.getEmail().equalsIgnoreCase(novoEmail)) {
            validarEmailUnico(novoEmail);
            usuario.atualizarEmail(novoEmail);
        }

        return usuarioRepository.salvar(usuario);
    }

    // Senha
    @Transactional
    public void editarSenha(Long id, EditarSenhaDTO dto) {
        Usuario usuario = buscarUsuarioPorId(id);

        //Valida se a senha atual confere com a criptografada no banco
        if (!passwordEncoder.matches(dto.getSenhaAtual(), usuario.getSenha())) {
            throw new IllegalArgumentException("A senha atual está incorreta.");
        }

        //Criptografa a nova senha com BCrypt antes de atualizar
        String novaSenhaHash = passwordEncoder.encode(dto.getNovaSenha());
        usuario.atualizarSenha(novaSenhaHash);

        usuarioRepository.salvar(usuario);
    }

    // --- Métodos Auxiliares ---

    private Usuario buscarUsuarioPorId(Long id) {
        return usuarioRepository.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com o ID: " + id));
    }

    private void validarEmailUnico(String email) {
        if (usuarioRepository.existePorEmail(email)) {
            throw new RuntimeException("O e-mail " + email + " já está em uso.");
        }
    }

    /** Assume que o subject do JWT é o e-mail. Se for o id, compare com usuario.getId(). */
    private void validarDono(Usuario usuario, String autenticado) {
        if (autenticado == null || !autenticado.equalsIgnoreCase(usuario.getEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Você só pode alterar o seu próprio perfil.");
        }
    }

    private UsuarioResponseDTO toResponse(Usuario u) {
        return new UsuarioResponseDTO(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getDescricao(),
                u.getFotoPerfil(),
                u.getLinkGithub(),
                u.getTipoUsuario()
        );
    }
}