package com.mixplus.mods.mixwaypoint.client.render;

import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.SettingsStorage;
import com.mixplus.mods.api.storage.WaypointStorage;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;


public class WaypointHudRenderer {
    private static final WaypointStorage waypointStorage = MixwaypointClient.getWaypointStorage();
    private static final SettingsStorage settingsStorage = MixwaypointClient.getSettingsStorage();

    public static void register() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.of("mixwaypoint", "waypoint"),
                WaypointHudRenderer::render
        );
    }

    public static void render(
            DrawContext context,
            RenderTickCounter renderTickCounter
    ) {
        if (!settingsStorage.isEnabled()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) {
            return;
        }



        double scale = 1.0;
        int markerSize = settingsStorage.getMarkerSize();

        for (Waypoint waypoint : waypointStorage.getWaypoints()) {
            if (!waypoint.enabled()) {
                continue;
            }

            if (waypoint.location().dimension() != MixwaypointClient.getCurrentDimension()) {
                continue;
            }


            float x = (float) Math.floor(waypoint.location().x());
            float y = (float) Math.floor(waypoint.location().y());
            float z = (float) Math.floor(waypoint.location().z());

            Vec3d location = new Vec3d(
                    x + 0.5,
                    y,
                    z + 0.5
            );

            double distance = client.player.getEntityPos().distanceTo(location);


            Vec3d screenPos = WaypointProjection.project(location);

            if (screenPos == null) {
                continue;
            }

            int padding = 4;
            int lineHeight = 10;

            int scaledPadding = (int) (padding * scale);
            int scaledLineHeight = (int) (lineHeight * scale);



            String name = waypoint.name();
            String distanceText = String.format("%.1fB", distance);

            int nameWidth = client.textRenderer.getWidth(name);
            int distanceWidth = client.textRenderer.getWidth(distanceText);

            int width = (int) (Math.max(nameWidth, distanceWidth) * scale)
                    + scaledPadding * 2;

            int height = scaledLineHeight * 2
                    + scaledPadding * 2;


            int centerX = (int) screenPos.x;
            int centerY = (int) screenPos.y;

            renderMarker(
                    context,
                    centerX,
                    centerY,
                    markerSize
            );


            int boxX = Math.min(centerX - width / 2, 89440);
            int boxY = Math.min(centerY + 6, 89440);

            boolean background = settingsStorage.isBackground();
            boolean textShadow = settingsStorage.isTextShadow();

            int color = waypoint.colorAsInt();
            if (background) {
                renderBackground(
                        context,
                        boxX,
                        boxY,
                        width,
                        height,
                        color
                );
                color = 0xFFFFFFFF;
            }

            renderInfo(
                    context,
                    client.textRenderer,
                    name,
                    distanceText,
                    boxX,
                    boxY,
                    scaledPadding,
                    scaledLineHeight,
                    color,
                    textShadow
            );


        }
    }

    private static void renderMarker(
            DrawContext context,
            int centerX,
            int centerY,
            int markerSize
    ) {
        context.fill(
                centerX - markerSize / 2,
                centerY - markerSize / 2,
                centerX - markerSize / 2 + markerSize,
                centerY - markerSize / 2 + markerSize,
                0xFFFFFFFF
        );

    }

    private static void renderBackground(
            DrawContext context,
            int boxX,
            int boxY,
            int width,
            int height,
            int color
    ) {
        context.fill(
                boxX,
                boxY,
                boxX + width,
                boxY + height,
                color
        );
    }

    private static void renderInfo(
            DrawContext context,
            TextRenderer textRenderer,
            String name,
            String distance,
            int boxX,
            int boxY,
            int scaledPadding,
            int scaledLineHeight,
            int color,
            boolean shadow
    ) {
        context.drawText(
                textRenderer,
                name,
                boxX + scaledPadding,
                boxY + scaledPadding,
                color,
                shadow
        );


        context.drawText(
                textRenderer,
                distance,
                boxX + scaledPadding,
                boxY + scaledPadding + scaledLineHeight,
                color,
                shadow
        );
    }


}
