package com.beebytes.BeeBytes.application.service;

import com.beebytes.BeeBytes.application.dto.request.CadastroRequest;
import com.beebytes.BeeBytes.application.dto.request.LoginRequest;
import com.beebytes.BeeBytes.application.dto.response.JwtResponse;
import com.beebytes.BeeBytes.domain.model.entity.Usuario;
import com.beebytes.BeeBytes.domain.repository.UsuarioRepository;
import com.beebytes.BeeBytes.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthAppServiceTest {

    @Test
    void CadastrarUsuario() {

        // Arrange - Dado
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);

        AuthAppService authAppService = new AuthAppService(usuarioRepository, passwordEncoder, jwtTokenProvider);

        CadastroRequest request = new CadastroRequest();
        request.setNome("Dev Java");
        request.setEmail("dev@teste.com");
        request.setSenha("123456");

        Usuario usuarioSalvo = new Usuario();
        usuarioSalvo.setId(1L);
        usuarioSalvo.setNome("Dev Java");
        usuarioSalvo.setEmail("dev@teste.com");

        when(usuarioRepository.buscarPorEmail("dev@teste.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("123456")).thenReturn("senhaCriptografada");
        when(usuarioRepository.salvar(any(Usuario.class))).thenReturn(usuarioSalvo);
        when(jwtTokenProvider.gerarToken("dev@teste.com")).thenReturn("token123");

        // Act - Quando
        JwtResponse response = authAppService.cadastrar(request);

        // Assert - Então
        assertNotNull(response);
        assertEquals("token123", response.getToken());
        assertEquals("dev@teste.com", response.getEmail());
    }

    @Test
    void FazerLoginComSucesso() {

        // Arrange - Dado
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtTokenProvider jwtTokenProvider = mock(JwtTokenProvider.class);

        AuthAppService authAppService = new AuthAppService(usuarioRepository, passwordEncoder, jwtTokenProvider);

        LoginRequest request = new LoginRequest();
        request.setEmail("dev@teste.com");
        request.setSenha("123456");

        Usuario usuarioBanco = new Usuario();
        usuarioBanco.setId(1L);
        usuarioBanco.setNome("Dev Java");
        usuarioBanco.setEmail("dev@teste.com");
        usuarioBanco.setSenha("senhaCriptografada");
        usuarioBanco.setTipoUsuario(com.beebytes.BeeBytes.domain.model.enums.TipoUsuario.PADRAO);

        when(usuarioRepository.buscarPorEmail("dev@teste.com")).thenReturn(Optional.of(usuarioBanco));
        when(passwordEncoder.matches("123456", "senhaCriptografada")).thenReturn(true);
        when(jwtTokenProvider.gerarToken("dev@teste.com")).thenReturn("token123");

        // Act - Quando
        JwtResponse response = authAppService.login(request);

        // Assert - Então
        assertNotNull(response);
        assertEquals("token123", response.getToken());
        assertEquals("dev@teste.com", response.getEmail());
    }
}