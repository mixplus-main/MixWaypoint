package com.mixplus.mods.mixwaypoint.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class WaypointProjection {

    public static Vec3d project(Vec3d worldPos) {
        MinecraftClient client = MinecraftClient.getInstance();

        Quaternionf rotation = client.gameRenderer.getCamera().getRotation();

        Vector3f forward = rotation.transform(new Vector3f(0, 0, -1));

        Vec3d cameraForward = new Vec3d(
                forward.x,
                forward.y,
                forward.z
        );

        Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
        Vec3d direction = worldPos.subtract(cameraPos).normalize();

        if (cameraForward.dotProduct(direction) <= 0) {
            return null;
        }

        Vec3d projected = client.gameRenderer.project(worldPos);


        double width = client.getWindow().getScaledWidth();
        double height = client.getWindow().getScaledHeight();

        double screenX = (projected.x + 1.0) * 0.5 * width;
        double screenY = (1.0 - projected.y) * 0.5 * height;


        return new Vec3d(screenX, screenY, projected.z);
    }
}
