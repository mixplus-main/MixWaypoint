package com.mixplus.mods.api.model;

public record Waypoint(
        String name,
        Location location,
        String color,
        boolean enabled
) {
    public int colorAsInt() {
        return Integer.parseInt(
                color.replace("#", ""),
                16
        ) | 0xFF000000;
    }
}
