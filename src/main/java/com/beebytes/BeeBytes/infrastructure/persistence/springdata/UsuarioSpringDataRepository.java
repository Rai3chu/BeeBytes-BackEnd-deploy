package com.beebytes.BeeBytes.infrastructure.persistence.springdata;

import com.beebytes.BeeBytes.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioSpringDataRepository extends JpaRepository<UsuarioEntity, Long> {

    Optional<UsuarioEntity> findByEmail(String email);

    Optional<UsuarioEntity> findByGithubId(String githubId);

    Optional<UsuarioEntity> findByGoogleId(String googleId);

    boolean existsByEmail(String email);
}
