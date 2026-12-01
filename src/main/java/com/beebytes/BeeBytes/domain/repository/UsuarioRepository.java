    package com.beebytes.BeeBytes.domain.repository;

    import com.beebytes.BeeBytes.domain.model.entity.Usuario;
    import com.beebytes.BeeBytes.infrastructure.persistence.entity.UsuarioEntity;
    import java.util.Optional;

    public interface UsuarioRepository {

        Optional<Usuario> buscarPorId(Long id);

        Optional<Usuario> buscarPorEmail(String email);

        Optional<Usuario> buscarPorGithubId(String githubId);

        Optional<Usuario> buscarPorGoogleId(String googleId);

        Usuario salvar(Usuario usuario);

        boolean existePorEmail(String email);


    }