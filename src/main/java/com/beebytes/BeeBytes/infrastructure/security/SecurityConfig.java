package com.beebytes.BeeBytes.infrastructure.security;

import com.beebytes.BeeBytes.application.service.CustomOAuth2UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.stream.Stream;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomOAuth2SuccessHandler customOAuth2SuccessHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final String frontendUrl;

    public SecurityConfig(CustomOAuth2SuccessHandler customOAuth2SuccessHandler,
                          CustomOAuth2UserService customOAuth2UserService,
                          @Value("${app.frontend-url:http://localhost:5173}") String frontendUrl,
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.customOAuth2SuccessHandler = customOAuth2SuccessHandler;
        this.customOAuth2UserService = customOAuth2UserService;
        this.frontendUrl = frontendUrl.replaceAll("/+$", "");
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())

                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth
                        // Login e cadastro de usuários liberados
                        .requestMatchers("/api/auth/**").permitAll()

                        // Endpoints OAuth2 e de erro liberados
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()

                        // Rotas de projetos liberadas
                        .requestMatchers("/api/projetos/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/uploads/**").permitAll()

                        .anyRequest().authenticated()
                )

                // OAuth2 para login externo (GitHub)
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
                        .successHandler(customOAuth2SuccessHandler)
                        .failureHandler((request, response, exception) -> {
                            String loginUrl = UriComponentsBuilder.fromUriString(frontendUrl)
                                    .path("/login")
                                    .queryParam("error", "oauth")
                                    .build()
                                    .toUriString();
                            response.sendRedirect(loginUrl);
                        })
                )

                // Adiciona o filtro de verificação do JWT em todas as requisições
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(Stream.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://localhost:5174",
                frontendUrl
        ).distinct().toList());

        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}