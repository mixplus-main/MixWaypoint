package com.mixplus.mods.mixwaypoint.client.render;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public class WaypointBeaconRenderer {

    public static void render(WorldRenderContext context, Waypoint waypoint) {
        if (!waypoint.enabled()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null) return;

        Vec3d camera = client.gameRenderer.getCamera().getCameraPos();

        Location location = waypoint.location();
        double x = Math.floor(location.x());
        double y = Math.floor(location.y());
        double z = Math.floor(location.z());

        int color = Integer.parseInt(
                waypoint.color().substring(1),
                16
        );

        color = 0xFF000000 | color;

        MatrixStack matrices = context.matrices();
        VertexConsumerProvider consumers = context.consumers();

        matrices.push();

        matrices.translate(
                x - camera.x,
                -64 - camera.y,
                z - camera.z
        );


        BeaconBlockEntityRenderer.renderBeam(
                matrices,
                context.commandQueue(),
                BeaconBlockEntityRenderer.BEAM_TEXTURE,
                1.0F,
                1.0F,
                0,
                2048,
                color,
                0.2F,
                0.25F
        );

        matrices.pop();
    }
}
