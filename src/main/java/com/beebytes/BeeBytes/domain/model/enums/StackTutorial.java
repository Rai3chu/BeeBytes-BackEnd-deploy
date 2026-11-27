package com.beebytes.BeeBytes.domain.model.enums;

import java.util.Arrays;
import java.util.Optional;

/** Área escolhida no tutorial. Define a tarefa de exemplo e o ícone do selo (desenhado no front). */
public enum StackTutorial {
    FRONT("front"),
    BACK("back"),
    MOBILE("mobile"),
    GAMEDEV("gamedev"),
    IA("ia");

    private final String slug;

    StackTutorial(String slug) { this.slug = slug; }

    public String getSlug() { return slug; }

    public static Optional<StackTutorial> porSlug(String slug) {
        if (slug == null) return Optional.empty();
        return Arrays.stream(values()).filter(s -> s.slug.equalsIgnoreCase(slug.trim())).findFirst();
    }
}
