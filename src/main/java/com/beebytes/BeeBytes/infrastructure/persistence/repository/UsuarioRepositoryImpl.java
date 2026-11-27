package com.beebytes.BeeBytes.infrastructure.persistence.repository;

import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.infrastructure.persistence.entity.UsuarioEntity;
import com.beebytes.BeeBytes.infrastructure.persistence.springdata.UsuarioSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

    private final UsuarioSpringDataRepository springDataRepository;

    public UsuarioRepositoryImpl(UsuarioSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return springDataRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        return springDataRepository.findByEmail(email)
                .map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorGithubId(String githubId) {
        return springDataRepository.findByGithubId(githubId)
                .map(this::toDomain);
    }

    @Override
    public Optional<Usuario> buscarPorGoogleId(String googleId) {
        return springDataRepository.findByGoogleId(googleId)
                .map(this::toDomain);
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        UsuarioEntity entity = toEntity(usuario);
        UsuarioEntity entitySalva = springDataRepository.save(entity);
        return toDomain(entitySalva);
    }

    @Override
    public boolean existePorEmail(String email) {
        return springDataRepository.existsByEmail(email);
    }

    // --- Mappers de conversão entre Domínio e Infraestrutura ---

    private Usuario toDomain(UsuarioEntity entity) {
        if (entity == null) return null;
        return Usuario.builder()
                .id(entity.getIdUsuario())
                .nome(entity.getNome())
                .email(entity.getEmail())
                .senha(entity.getSenha())
                .fotoPerfil(entity.getFotoPerfil())
                .descricao(entity.getDescricao())
                .linkGithub(entity.getLinkGithub())
                .githubId(entity.getGithubId())
                .googleId(entity.getGoogleId())
                .tipoUsuario(entity.getTipoUsuario())   // novo
                .build();
    }

    private UsuarioEntity toEntity(Usuario domain) {
        if (domain == null) return null;
        return UsuarioEntity.builder()
                .idUsuario(domain.getId())
                .nome(domain.getNome())
                .email(domain.getEmail())
                .senha(domain.getSenha())
                .fotoPerfil(domain.getFotoPerfil())
                .descricao(domain.getDescricao())
                .linkGithub(domain.getLinkGithub())
                .githubId(domain.getGithubId())
                .googleId(domain.getGoogleId())
                .tipoUsuario(domain.getTipoUsuario())   // novo
                .build();
    }
}