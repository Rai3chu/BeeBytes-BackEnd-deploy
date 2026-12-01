package com.beebytes.BeeBytes.interfaces.controller;

import com.beebytes.BeeBytes.application.dto.oauth.OAuth2UserInfo;
import com.beebytes.BeeBytes.application.dto.request.CadastroRequest;
import com.beebytes.BeeBytes.application.dto.request.GoogleLoginRequest;
import com.beebytes.BeeBytes.application.dto.request.LoginRequest;
import com.beebytes.BeeBytes.application.dto.request.RedefinirSenhaRequest;
import com.beebytes.BeeBytes.application.dto.response.JwtResponse;
import com.beebytes.BeeBytes.application.service.AuthAppService;
import com.beebytes.BeeBytes.infrastructure.firebase.FirebaseIdTokenVerifier;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthAppService authAppService;
    private final FirebaseIdTokenVerifier firebaseIdTokenVerifier;

    public AuthController(
            AuthAppService authAppService,
            FirebaseIdTokenVerifier firebaseIdTokenVerifier
    ) {
        this.authAppService = authAppService;
        this.firebaseIdTokenVerifier = firebaseIdTokenVerifier;
    }

    //=== Cadastro Usuario ===============================================================================================//
    @PostMapping("/cadastro")
    public ResponseEntity<?> cadastrar(@Valid @RequestBody CadastroRequest request) {
        log.info("Iniciando processo de cadastro para o email: {}", request.getEmail());

        try {
            JwtResponse jwtResponse = authAppService.cadastrar(request);
            log.info("Usuário cadastrado com sucesso: {}", request.getEmail());
            return ResponseEntity.status(HttpStatus.CREATED).body(jwtResponse);
        } catch (RuntimeException e) {
            log.error("Erro ao cadastrar usuário {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    //=== Login Usuario ===============================================================================================//
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        log.info("Tentativa de login para o email: {}", request.getEmail());

        try {
            JwtResponse jwtResponse = authAppService.login(request);

            log.info("Login realizado com sucesso para o email: {}", request.getEmail());
            return ResponseEntity.ok(jwtResponse);
        } catch (RuntimeException e) {
            log.warn("Falha de login para o email: {} - Motivo: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/google")
    public ResponseEntity<?> loginComGoogle(@Valid @RequestBody GoogleLoginRequest request) {
        final FirebaseToken firebaseToken;
        try {
            firebaseToken = firebaseIdTokenVerifier.verify(request.getIdToken());
        } catch (FirebaseAuthException exception) {
            log.warn("Falha ao validar token Firebase: {}", exception.getAuthErrorCode());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token do Google inválido ou expirado.");
        } catch (FirebaseIdTokenVerifier.FirebaseCredentialsUnavailableException exception) {
            log.error("Credenciais do Firebase Admin não estão configuradas.", exception);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Login com Google indisponível: configure as credenciais do Firebase no backend.");
        } catch (IOException exception) {
            log.error("Não foi possível inicializar a validação do Firebase.", exception);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Login com Google indisponível no momento.");
        }

        Map<String, Object> claims = firebaseToken.getClaims();
        Object firebaseClaim = claims.get("firebase");
        if (!(firebaseClaim instanceof Map<?, ?> firebaseDetails)
                || !"google.com".equals(firebaseDetails.get("sign_in_provider"))
                || !Boolean.TRUE.equals(claims.get("email_verified"))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Use uma conta Google com e-mail verificado.");
        }

        String email = stringClaim(claims, "email");
        if (email == null || email.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("A conta Google não possui um e-mail verificado.");
        }

        OAuth2UserInfo userInfo = new OAuth2UserInfo(
                firebaseToken.getUid(),
                stringClaim(claims, "name"),
                email,
                "GOOGLE",
                stringClaim(claims, "picture"),
                null
        );

        try {
            return ResponseEntity.ok(authAppService.processOAuth2Login(userInfo));
        } catch (IllegalStateException exception) {
            log.warn("Conta Google não pôde ser vinculada: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
        }
    }

    private String stringClaim(Map<String, Object> claims, String key) {
        Object value = claims.get(key);
        return value instanceof String stringValue ? stringValue : null;
    }

    //=== Esqueci minha senha ========================================================================================//
    @PostMapping("/redefinir-senha")
    public ResponseEntity<?> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        log.info("Solicitação de redefinição de senha para o email: {}", request.getEmail());

        try {
            authAppService.redefinirSenha(request);
            return ResponseEntity.ok(Map.of("message", "Senha redefinida com sucesso!"));
        } catch (RuntimeException e) {
            log.warn("Falha ao redefinir senha de {}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

}