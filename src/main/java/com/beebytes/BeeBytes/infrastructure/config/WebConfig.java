package com.beebytes.BeeBytes.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final Path raiz;

    public WebConfig(@Value("${app.upload-dir}") String uploadDir) {
        this.raiz = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    // serve http://localhost:8080/uploads/** a partir da pasta de uploads
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/uploads/**")
                .addResourceLocations(raiz.toUri().toString());
    }
}