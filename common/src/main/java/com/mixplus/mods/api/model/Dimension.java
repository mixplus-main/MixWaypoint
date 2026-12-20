package com.mixplus.mods.api.model;

import java.util.Arrays;

public enum Dimension {
    OVERWORLD("Overworld", "minecraft:overworld"),
    NETHER("Nether", "minecraft:the_nether"),
    END("The End", "minecraft:the_end"),
    CUSTOM("Custom", null);

    private final String name;
    private final String id;

    Dimension(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public String toString() {
        return name;
    }

    public String getId() {
        return id;
    }

    public static Dimension getById(String id) {
        return Arrays.stream(values())
                .filter(dimension -> dimension.getId().equals(id))
                .findFirst()
                .orElse(CUSTOM);
    }
}
