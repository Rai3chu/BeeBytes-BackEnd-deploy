package com.beebytes.BeeBytes.domain.model.enums;

import java.util.Arrays;
import java.util.Optional;

/** Os dois tutoriais. O slug é o mesmo usado no front (/tutorial/desenvolvedor e /tutorial/lider). */
public enum TipoTutorial {
    DESENVOLVEDOR("desenvolvedor"),
    LIDER("lider");

    private final String slug;

    TipoTutorial(String slug) { this.slug = slug; }

    public String getSlug() { return slug; }

    public static Optional<TipoTutorial> porSlug(String slug) {
        if (slug == null) return Optional.empty();
        return Arrays.stream(values()).filter(t -> t.slug.equalsIgnoreCase(slug.trim())).findFirst();
    }
}
