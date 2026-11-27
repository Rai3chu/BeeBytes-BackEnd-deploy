package com.beebytes.BeeBytes.domain.model.enums;

import java.util.Arrays;
import java.util.Optional;

public enum TrilhaTutorial {
    FRONT("front", "Front-End", "front.png"),
    BACK("back", "Back-End", "back.png"),
    MOBILE("mobile", "Mobile", "mobile.png"),
    GAMEDEV("gamedev", "Game Dev", "gamedev.png"),
    IA("ia", "Inteligência Artificial", "ia.png");

    private final String slug;
    private final String titulo;
    private final String arquivoImagem;

    TrilhaTutorial(String slug, String titulo, String arquivoImagem) {
        this.slug = slug;
        this.titulo = titulo;
        this.arquivoImagem = arquivoImagem;
    }

    public String getSlug() { return slug; }
    public String getTitulo() { return titulo; }
    public String getArquivoImagem() { return arquivoImagem; }

    public static Optional<TrilhaTutorial> porSlug(String slug) {
        if (slug == null) return Optional.empty();
        return Arrays.stream(values())
                .filter(t -> t.slug.equalsIgnoreCase(slug.trim()))
                .findFirst();
    }
}
