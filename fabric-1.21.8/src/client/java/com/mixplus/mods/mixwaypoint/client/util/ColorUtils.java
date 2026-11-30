package com.mixplus.mods.mixwaypoint.client.util;

import io.wispforest.owo.ui.core.Color;

import java.util.concurrent.ThreadLocalRandom;

public final class ColorUtils {

    private ColorUtils() {}

    public static Color randomColor() {
        return Color.ofRgb(
                ThreadLocalRandom.current().nextInt(0x1000000)
        );
    }

    public static Color intAsColor(int color) {
        return Color.ofRgb(color);
    }
}
