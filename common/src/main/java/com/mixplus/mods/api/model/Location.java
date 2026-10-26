package com.mixplus.mods.api.model;

public record Location(
        Dimension dimension,
        double x,
        double y,
        double z,
        float pitch,
        float yaw
) {
}
