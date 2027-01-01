package com.eaglehub.theme;

public record ThemePreset(
        String name,
        int accent,
        int panel,
        int card,
        int text,
        int hudBackground
) {
}
