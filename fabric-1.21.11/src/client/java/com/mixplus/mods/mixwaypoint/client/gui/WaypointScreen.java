package com.mixplus.mods.mixwaypoint.client.gui;

import com.mixplus.mods.api.FormMode;
import com.mixplus.mods.api.model.Dimension;
import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.SettingsStorage;
import com.mixplus.mods.api.storage.WaypointStorage;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;

import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.*;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Color;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public final class WaypointScreen extends BaseUIModelScreen<FlowLayout> {
    private final WaypointStorage waypointStorage;
    private final SettingsStorage settingsStorage;

    private FlowLayout waypointList;
    private final List<Waypoint> waypoints = new ArrayList<>();

    private ButtonComponent overworldButton;
    private ButtonComponent netherButton;
    private ButtonComponent endButton;
    private ButtonComponent customButton;

    private CheckboxComponent viewEnabledCheckbox;

    private Dimension filteredDimension = Dimension.OVERWORLD;

    private SliderComponent markerSizeSlider;
    private int markerSize = 3;

    private ButtonComponent createButton;

    private CheckboxComponent textShadowCheckbox;
    private CheckboxComponent backgroundCheckbox;

    public WaypointScreen() {
        super(
                FlowLayout.class,
                DataSource.asset(
                        Identifier.of("mixwaypoint", "waypoint")
                )
        );


        this.waypointStorage = MixwaypointClient.getWaypointStorage();
        this.waypointStorage.load();
        this.waypoints.addAll(waypointStorage.getWaypoints());

        this.settingsStorage = MixwaypointClient.getSettingsStorage();


    }

    @Override
    protected void build(FlowLayout rootComponent) {
        this.initializeComponents(rootComponent);
        this.registerEvents();


    }

    @Override
    protected void init() {
        super.init();

        if (this.uiAdapter == null) {
            return;
        }

        this.refreshWaypointList();

        selectDimension(MixwaypointClient.getCurrentDimension());
    }

    private void initializeComponents(FlowLayout rootComponent) {

        this.waypointList = rootComponent.childById(FlowLayout.class, "waypoint-list");

        this.overworldButton = rootComponent.childById(ButtonComponent.class, "overworld-button");
        this.netherButton = rootComponent.childById(ButtonComponent.class, "nether-button");
        this.endButton = rootComponent.childById(ButtonComponent.class, "end-button");
        this.customButton = rootComponent.childById(ButtonComponent.class, "custom-button");
        this.markerSizeSlider = rootComponent.childById(SliderComponent.class, "marker-size-slider");

        this.viewEnabledCheckbox = rootComponent.childById(CheckboxComponent.class, "view-enabled-checkbox");

        this.markerSize = settingsStorage.getMarkerSize();
        this.markerSizeSlider.value((markerSize - 1) / 9.0);
        this.markerSizeSlider.message(value ->
                Text.literal("MarkerSize: " + markerSize)
        );

        this.createButton = rootComponent.childById(ButtonComponent.class, "create-button");

        this.textShadowCheckbox = rootComponent.childById(CheckboxComponent.class, "text-shadow-checkbox");
        this.backgroundCheckbox = rootComponent.childById(CheckboxComponent.class, "background-checkbox");

        this.viewEnabledCheckbox.checked(settingsStorage.isEnabled());
        this.textShadowCheckbox.checked(settingsStorage.isTextShadow());
        this.backgroundCheckbox.checked(settingsStorage.isBackground());

    }

    private void registerEvents() {
        this.overworldButton.onPress(button -> selectDimension(Dimension.OVERWORLD));

        this.netherButton.onPress(button -> selectDimension(Dimension.NETHER));

        this.endButton.onPress(button -> selectDimension(Dimension.END));

        this.customButton.onPress(button -> selectDimension(Dimension.CUSTOM));

        this.viewEnabledCheckbox.onChanged(value -> {
            settingsStorage.setEnabled(value);
            settingsStorage.save();

        });

        this.markerSizeSlider.onChanged().subscribe(value -> {
            markerSize = 1 + (int) Math.round(value * 9);
            markerSizeSlider.message(size ->
                    Text.literal("MarkerSize: " + markerSize)
            );

            settingsStorage.setMarkerSize(markerSize);

            settingsStorage.save();

        });

        this.createButton.onPress(button -> MinecraftClient.getInstance()
                .setScreen(new WaypointFormScreen(FormMode.CREATE))
        );

        this.textShadowCheckbox.onChanged(value -> {
            settingsStorage.setTextShadow(value);
            settingsStorage.save();

        });

        this.backgroundCheckbox.onChanged(value -> {
            settingsStorage.setBackground(value);
            settingsStorage.save();

        });
    }

    private void selectDimension(Dimension dimension) {
        this.filteredDimension = dimension;
        this.refreshWaypointList();
    }

    private void refreshWaypointList() {
        this.waypointStorage.load();

        this.waypoints.clear();
        this.waypoints.addAll(
                waypointStorage.getWaypoints().stream()
                        .filter(waypoint ->
                                waypoint.location().dimension() == filteredDimension
                        )
                        .toList()
        );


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
                    .onPress(button -> this.teleport(waypoint));


            row.childById(ButtonComponent.class, "edit-button")
                    .onPress(button -> {
                        MinecraftClient client = MinecraftClient.getInstance();
                        client.setScreen(new WaypointFormScreen(FormMode.EDIT, waypoint));
                    });


            AtomicLong lastDeleteButtonClick = new AtomicLong(0);
            row.childById(ButtonComponent.class, "delete-button")
                    .onPress(button -> {
                        long doubleClickInterval = settingsStorage.getDoubleClickInterval();
                        long now = System.currentTimeMillis();
                        long last = lastDeleteButtonClick.get();

                        if (last == 0 || now - last > doubleClickInterval) {
                            lastDeleteButtonClick.set(now);
                            return;
                        }

                        lastDeleteButtonClick.set(0);




                        waypointStorage.remove(waypoint);
                        waypointStorage.save();
                        this.refreshWaypointList();
                        lastDeleteButtonClick.set(System.currentTimeMillis());
                    });

            row.childById(CheckboxComponent.class, "enabled")
                    .onChanged(value -> {
                        waypointStorage.setEnabled(waypoint.name(), value);
                        waypointStorage.save();

                    })
                    .checked(waypoint.enabled());



            waypointList.child(row);
        }
    }

    private void teleport(Waypoint waypoint) {
        MinecraftClient client = MinecraftClient.getInstance();

        ClientPlayNetworkHandler networkHandler = client.getNetworkHandler();
        if (networkHandler != null) {
            var dispatcher = networkHandler.getCommandDispatcher();

            boolean canTp = dispatcher.getRoot().getChild("tp") != null;
            boolean canExecute = dispatcher.getRoot().getChild("execute") != null;

            if (!canTp && !canExecute) {
                return;
            }
        } else {
            return;
        }

        Location location = waypoint.location();

        if (client.getNetworkHandler() == null) {
            return;
        }


        client.getNetworkHandler().sendChatCommand(getCommand(location));
    }

    private static @NotNull String getCommand(Location location) {
        String execute = switch (location.dimension()) {
            case CUSTOM -> "";
            default -> "execute in " + location.dimension().getId() + " run";
        };

        String tp = " tp @s $x$ $y$ $z$ $yaw$ $pitch$"
                .replace("$x$", String.valueOf(location.x()))
                .replace("$y$", String.valueOf(location.y()))
                .replace("$z$", String.valueOf(location.z()))
                .replace("$yaw$", String.valueOf(location.yaw()))
                .replace("$pitch$", String.valueOf(location.pitch()));

        return execute + tp;
    }
}

