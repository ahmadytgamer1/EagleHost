package com.eaglehub.module;

public enum ModuleCategory {
    ALL("All"),
    HUD("HUD"),
    VISUAL("Visual"),
    UTILITY("Utility");

    private final String label;

    ModuleCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
