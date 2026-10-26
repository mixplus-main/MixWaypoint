package com.mixplus.mods.mixwaypoint.client.gui;

import com.mixplus.mods.api.manager.WaypointManager;
import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.BoxComponent;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Surface;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WaypointScreen extends BaseUIModelScreen<FlowLayout> {
    private final WaypointManager waypointManager;

    private FlowLayout waypointList;
    private final List<Waypoint> waypoints = new ArrayList<>();

    public WaypointScreen() {
        super(
                FlowLayout.class,
                DataSource.asset(
                        Identifier.of("mixwaypoint", "waypoint")
                )
        );


        this.waypointManager = MixwaypointClient.getWaypointManager();
        this.waypointManager.load();
        this.waypoints.addAll(waypointManager.getAll());


    }

    @Override
    protected void build(FlowLayout rootComponent) {
        this.initializeComponents(rootComponent);

    }

    @Override
    protected void init() {
        super.init();

        if (this.uiAdapter == null) {
            return;
        }

        this.refreshWaypointList();


    }

    private void initializeComponents(FlowLayout rootComponent) {
        rootComponent.surface(Surface.VANILLA_TRANSLUCENT);

        this.waypointList = rootComponent.childById(FlowLayout.class, "waypoint-list");
    }

    private void refreshWaypointList() {
        this.waypointManager.load();

        this.waypoints.clear();
        this.waypoints.addAll(waypointManager.getAll());


        waypointList.clearChildren();

        for (Waypoint waypoint : waypoints) {
            if (waypoint.name().isBlank()) {
                continue;
            }

            Color color = Color.ofRgb(Integer.parseInt(waypoint.color().substring(1), 16));

            FlowLayout row = this.model.expandTemplate(
                    FlowLayout.class,
                    "waypoint-row@mixwaypoint:waypoint",
                    Map.of(
                            "waypoint-color", waypoint.color(),
                            "waypoint-name", waypoint.name()
                    )
            );


            // set value
            row.childById(BoxComponent.class, "waypoint-color")
                    .color(color);


            row.childById(LabelComponent.class, "waypoint-name")
                    .text(Text.literal(waypoint.name()));




            // Button
            row.childById(ButtonComponent.class, "teleport-button")
                    .onPress(button -> {
                        this.teleport(waypoint);
                    });


            row.childById(ButtonComponent.class, "edit-button");


            row.childById(ButtonComponent.class, "delete-button")
                    .onPress(button -> {
                        waypointManager.remove(waypoint);
                        waypointManager.save();
                        this.refreshWaypointList();
                    });



            waypointList.child(row);
        }
    }

    private void teleport(Waypoint waypoint) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player != null &&
                !client.player.hasPermissionLevel(2)) {
            return;
        }

        Location location = waypoint.location();

        if (client.getNetworkHandler() == null) {
            return;
        }

        String execute = switch (location.dimension()) {
            case OVERWORLD, NETHER, END -> "execute in $dimension$ run"
                    .replace("$dimension$", location.dimension().getId());

            case CUSTOM -> "";
        };

        String tp = " tp @s $x$ $y$ $z$ $yaw$ $pitch$"
                .replace("$x$", String.valueOf(location.x()))
                .replace("$y$", String.valueOf(location.y()))
                .replace("$z$", String.valueOf(location.z()))
                .replace("$yaw$", String.valueOf(location.yaw()))
                .replace("$pitch$", String.valueOf(location.pitch()));

        String command = execute + tp;


        client.getNetworkHandler().sendChatCommand(command);
    }
}
