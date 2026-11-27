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
import static org.mockito.Mockito.*;

class AuthAppServiceGoogleTest {

    @Test
    void createsBeeBytesAccountForGoogleUser() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthAppService authAppService = new AuthAppService(
                usuarioRepository,
                mock(PasswordEncoder.class),
                jwtTokenProvider
        );
        OAuth2UserInfo googleUser = new OAuth2UserInfo(
                "google-uid",
                "Dev Google",
                "dev@example.com",
                "GOOGLE",
                "https://example.com/avatar.png",
                null
        );

        when(usuarioRepository.buscarPorGoogleId("google-uid")).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorEmail("dev@example.com")).thenReturn(Optional.empty());
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtTokenProvider.gerarToken("dev@example.com")).thenReturn("bee-token");

        JwtResponse response = authAppService.processOAuth2Login(googleUser);

        assertEquals("bee-token", response.getToken());
        assertEquals("dev@example.com", response.getEmail());
        assertEquals("https://example.com/avatar.png", response.getFotoPerfil());
        verify(usuarioRepository).salvar(argThat(usuario ->
                "google-uid".equals(usuario.getGoogleId())
                        && "Dev Google".equals(usuario.getNome())
        ));
    }

    @Test
    void linksGoogleLoginToExistingEmailAccount() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);
        AuthAppService authAppService = new AuthAppService(
                usuarioRepository,
                mock(PasswordEncoder.class),
                jwtTokenProvider
        );
        Usuario existingUser = new Usuario();
        existingUser.setId(7L);
        existingUser.setNome("Dev");
        existingUser.setEmail("dev@example.com");
        existingUser.setTipoUsuario(TipoUsuario.PADRAO);

        when(usuarioRepository.buscarPorGoogleId("google-uid")).thenReturn(Optional.empty());
        when(usuarioRepository.buscarPorEmail("dev@example.com")).thenReturn(Optional.of(existingUser));
        when(usuarioRepository.salvar(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtTokenProvider.gerarToken("dev@example.com")).thenReturn("bee-token");

        authAppService.processOAuth2Login(new OAuth2UserInfo(
                "google-uid",
                "Dev",
                "dev@example.com",
                "GOOGLE",
                null,
                null
        ));

        assertEquals("google-uid", existingUser.getGoogleId());
        verify(usuarioRepository).salvar(existingUser);
    }
}
