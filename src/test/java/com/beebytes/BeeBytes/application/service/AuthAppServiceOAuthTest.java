package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.oauth.OAuth2UserInfo;
import com.beebytes.BeeBytes.application.dto.response.JwtResponse;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.model.enums.TipoUsuario;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AuthAppServiceOAuthTest {

    @Test
    void createsBeeBytesAccountFromGitHubProfile() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthAppService authAppService = new AuthAppService(
                usuarioRepository,
                mock(PasswordEncoder.class),
                jwtTokenProvider
        );
        OAuth2UserInfo profile = new OAuth2UserInfo(
                "github-123",
                "Bee Developer",
                "bee@example.com",
                "GITHUB",
                "https://avatars.githubusercontent.com/u/123",
                "https://github.com/bee-dev"
        );

        when(usuarioRepository.buscarPorGithubId("github-123")).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorEmail("bee@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario user = invocation.getArgument(0);
            user.setId(7L);
            return user;
        });
        when(jwtTokenProvider.gerarToken("bee@example.com")).thenReturn("jwt-token");

        JwtResponse response = authAppService.processOAuth2Login(profile);

        assertEquals(7L, response.getId());
        assertEquals("Bee Developer", response.getNome());
        assertEquals("bee@example.com", response.getEmail());
        assertEquals("https://avatars.githubusercontent.com/u/123", response.getFotoPerfil());
        assertEquals("https://github.com/bee-dev", response.getLinkGithub());
        assertEquals("jwt-token", response.getToken());
        verify(usuarioRepository).salvar(any(Usuario.class));
    }

    @Test
    void reusesAccountByGitHubIdWhenEmailChanges() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthAppService authAppService = new AuthAppService(
                usuarioRepository,
                mock(PasswordEncoder.class),
                jwtTokenProvider
        );
        Usuario existingUser = Usuario.builder()
                .id(12L)
                .nome("Bee Developer")
                .email("old@example.com")
                .githubId("github-123")
                .fotoPerfil("https://avatars.githubusercontent.com/u/123")
                .linkGithub("https://github.com/bee-dev")
                .tipoUsuario(TipoUsuario.PADRAO)
                .build();

        when(usuarioRepository.buscarPorGithubId("github-123")).thenReturn(Optional.of(existingUser));
        when(jwtTokenProvider.gerarToken("old@example.com")).thenReturn("jwt-token");

        JwtResponse response = authAppService.processOAuth2Login(new OAuth2UserInfo(
                "github-123",
                "Bee Developer",
                "new@example.com",
                "GITHUB",
                existingUser.getFotoPerfil(),
                existingUser.getLinkGithub()
        ));

        assertEquals(12L, response.getId());
        assertEquals("old@example.com", response.getEmail());
        verify(usuarioRepository, never()).salvar(any(Usuario.class));
        verify(usuarioRepository, never()).buscarPorEmail(anyString());
    }

    @Test
    void createsBeeBytesAccountFromGoogleProfile() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthAppService authAppService = new AuthAppService(
                usuarioRepository,
                mock(PasswordEncoder.class),
                jwtTokenProvider
        );
        when(usuarioRepository.buscarPorGoogleId("firebase-uid"))
                .thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorEmail("google@example.com"))
                .thenReturn(Optional.empty());
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario user = invocation.getArgument(0);
            user.setId(15L);
            return user;
        });
        when(jwtTokenProvider.gerarToken("google@example.com")).thenReturn("jwt-token");

        JwtResponse response = authAppService.processOAuth2Login(new OAuth2UserInfo(
                "firebase-uid",
                "Google User",
                "google@example.com",
                "GOOGLE",
                "https://example.com/google-avatar.png",
                null
        ));

        assertEquals(15L, response.getId());
        assertEquals("Google User", response.getNome());
        assertEquals("google@example.com", response.getEmail());
        assertEquals("https://example.com/google-avatar.png", response.getFotoPerfil());
        verify(usuarioRepository).salvar(any(Usuario.class));
    }
}
