package com.mixplus.mods.mixwaypoint.client.render;


import com.mixplus.mods.api.model.Waypoint;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

public class WaypointRenderer {

    public static void render(WorldRenderContext context, Waypoint waypoint) {
        WaypointBeaconRenderer.render(context, waypoint);
    }
}
