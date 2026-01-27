package com.gitlab.srcmc.rctapi.api.models;

import java.io.Serializable;

/**
 * Gimmicks that can be activated without held items.
 */
public record Gimmicks(String tera, boolean dynamax, boolean gmax) implements Serializable {
    private static final long serialVersionUID = 0L;

    public Gimmicks() {
        this(null, false, false);
    }
}
