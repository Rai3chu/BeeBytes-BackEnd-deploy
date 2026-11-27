package com.beebytes.BeeBytes.infrastructure.security;

import com.beebytes.BeeBytes.application.dto.oauth.OAuth2UserInfo;
import com.beebytes.BeeBytes.application.dto.response.JwtResponse;
import com.beebytes.BeeBytes.application.service.AuthAppService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;

@Component
public class CustomOAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AuthAppService authAppService;
    private final String frontendUrl;

    public CustomOAuth2SuccessHandler(
            AuthAppService authAppService,
            @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        this.authAppService = authAppService;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2AuthenticationToken authToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauth2User = authToken.getPrincipal();
        String provider = authToken.getAuthorizedClientRegistrationId();

        // Converte os dados do provedor (GitHub)
        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(provider, oauth2User);

        // Processa o login no banco de dados e gera o JWT
        JwtResponse jwt = authAppService.processOAuth2Login(userInfo);

        UriComponentsBuilder fragment = UriComponentsBuilder.newInstance()
                .queryParam("token", jwt.getToken())
                .queryParam("id", jwt.getId())
                .queryParam("nome", jwt.getNome())
                .queryParam("email", jwt.getEmail())
                .queryParam("cargo", jwt.getTipoUsuario());
        fragment.queryParamIfPresent("fotoPerfil", Optional.ofNullable(jwt.getFotoPerfil()));
        fragment.queryParamIfPresent("linkGithub", Optional.ofNullable(jwt.getLinkGithub()));

        String fragmentValue = fragment.build().encode().toUriString().substring(1);
        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                .path("/oauth2/redirect")
                .fragment(fragmentValue)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}