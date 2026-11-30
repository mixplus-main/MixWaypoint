package com.mixplus.mods.mixwaypoint.client.gui;



import com.mixplus.mods.api.manager.WaypointManager;
import com.mixplus.mods.api.model.Dimension;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;
import com.mixplus.mods.mixwaypoint.client.util.ColorUtils;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.*;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.container.OverlayContainer;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.core.Sizing;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.concurrent.ThreadLocalRandom;


public class WaypointCreateScreen extends BaseUIModelScreen<FlowLayout> {
    private final WaypointManager waypointManager;

    private FlowLayout mainLayout;


    //Name
    private TextBoxComponent waypointName;

    //Coordinates
    private TextBoxComponent coordinatesX;
    private TextBoxComponent coordinatesY;
    private TextBoxComponent coordinatesZ;

    //direction
    private TextBoxComponent pitchTextBox;
    private TextBoxComponent yawTextBox;

    //Dimension
    private boolean dimensionListVisible = false;
    private Dimension dimension = Dimension.OVERWORLD;
    private FlowLayout dimensionOptions;
    private ButtonComponent selectedDimension;

    private ButtonComponent overworld;
    private ButtonComponent nether;
    private ButtonComponent end;
    private ButtonComponent custom;

    //Color
    private Color selectedColor;
    private TextBoxComponent colorCodeTextBox;
    private BoxComponent colorView;
    private ButtonComponent colorRandomButton;
    private ButtonComponent openPicker;

    //Color Layout
    private FlowLayout colorPopup;
    private ColorPickerComponent colorPicker;
    private ButtonComponent colorPickerOk;
    private OverlayContainer<FlowLayout> colorOverlay;

    private ButtonComponent createButton;

    public WaypointCreateScreen() {
        super(
                FlowLayout.class,
                DataSource.asset(
                        Identifier.of("mixwaypoint", "waypoint_create")
                )
        );

        this.waypointManager = MixwaypointClient.getWaypointManager();

    }


    @Override
    protected void build(FlowLayout rootComponent) {
        this.initializeComponents(rootComponent);
        this.initializeColorPicker();
        this.registerEvents(rootComponent);

    }

    @Override
    protected void init() {
        super.init();


        dimensionOptions.positioning(
                Positioning.absolute(0, 0)
        );

        this.selectColor(ColorUtils.randomColor());

        this.initializeDefaultValues();


    }

    private void initializeComponents(FlowLayout rootComponent) {
        this.mainLayout = rootComponent.childById(FlowLayout.class, "main-layout");

        this.waypointName = mainLayout.childById(TextBoxComponent.class, "waypoint-name");

        this.coordinatesX = mainLayout.childById(TextBoxComponent.class, "coordinate-x");
        this.coordinatesY = mainLayout.childById(TextBoxComponent.class, "coordinate-y");
        this.coordinatesZ = mainLayout.childById(TextBoxComponent.class, "coordinate-z");

        this.pitchTextBox = mainLayout.childById(TextBoxComponent.class, "pitch-input");
        this.yawTextBox = mainLayout.childById(TextBoxComponent.class, "yaw-input");

        this.dimensionOptions = rootComponent.childById(FlowLayout.class, "dimension-options");
        this.selectedDimension = mainLayout.childById(ButtonComponent.class, "selected-dimension");

        this.overworld = dimensionOptions.childById(ButtonComponent.class, "dimension-overworld");
        this.nether = dimensionOptions.childById(ButtonComponent.class, "dimension-nether");
        this.end = dimensionOptions.childById(ButtonComponent.class, "dimension-end");
        this.custom = dimensionOptions.childById(ButtonComponent.class, "dimension-custom");

        this.colorCodeTextBox = mainLayout.childById(TextBoxComponent.class, "color-code");
        this.colorView = mainLayout.childById(BoxComponent.class, "color-view");
        this.colorRandomButton = mainLayout.childById(ButtonComponent.class, "color-random-button");
        this.openPicker = mainLayout.childById(ButtonComponent.class, "open-picker");

        this.colorPickerOk = mainLayout.childById(ButtonComponent.class, "color-picker-ok");
        mainLayout.removeChild(this.colorPickerOk);

        this.createButton = mainLayout.childById(ButtonComponent.class, "create-button");
        

    }

    private void initializeColorPicker() {
        this.colorPicker = new ColorPickerComponent();
        this.colorPicker.sizing(
                Sizing.fixed(200),
                Sizing.fixed(100)
        );

        this.colorPopup = Containers.verticalFlow(
                Sizing.fixed(220),
                Sizing.fixed(140)
        );

        this.colorPopup.child(this.colorPicker);
        this.colorPopup.child(this.colorPickerOk);

        this.colorOverlay = Containers.overlay(this.colorPopup);
        this.colorOverlay.closeOnClick(false);

    }

    private void initializeDefaultValues() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        if (player == null || client.world == null) {
            return;
        }

        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();

        float pitch = player.getPitch();
        float yaw = player.getYaw();

        String dimensionId = client.world.getRegistryKey()
                .getValue()
                .toString();

        Dimension dimension = switch (dimensionId) {
            case "minecraft:overworld" -> Dimension.OVERWORLD;

            case "minecraft:the_nether" -> Dimension.NETHER;

            case "minecraft:the_end" -> Dimension.END;

            default -> Dimension.CUSTOM;
        };

        overworld.visible = false;
        nether.visible = false;
        end.visible = false;
        custom.visible = false;


        this.coordinatesX.text(String.valueOf(x));
        this.coordinatesY.text(String.valueOf(y));
        this.coordinatesZ.text(String.valueOf(z));

        this.pitchTextBox.text(String.valueOf(pitch));
        this.yawTextBox.text(String.valueOf(yaw));

        this.selectDimension(dimension);
    }

    private void registerEvents(FlowLayout rootComponent) {
        this.selectedDimension.onPress(button -> this.toggleDimensionList());

        overworld.onPress(button -> {
            this.selectDimension(Dimension.OVERWORLD);
            this.toggleDimensionList();

        });

        nether.onPress(button -> {
            this.selectDimension(Dimension.NETHER);
            this.toggleDimensionList();
        });

        end.onPress(button -> {
            this.selectDimension(Dimension.END);
            this.toggleDimensionList();
        });

        custom.onPress(button -> {
            this.selectDimension(Dimension.CUSTOM);
            this.toggleDimensionList();
        });


        colorRandomButton.onPress(button -> selectColor(ColorUtils.randomColor()));

        openPicker.onPress(button -> {
            rootComponent.child(colorOverlay);
            colorPickerOk.visible = true;

        });

        colorPickerOk.onPress(button -> {
            colorPickerOk.visible = false;
            colorOverlay.remove();
            selectColor(colorPicker.selectedColor());

        });


        createButton.onPress(button -> createWaypoint());
    }

    private void selectColor(Color color) {
        this.selectedColor = color;

        colorView.color(color);
        colorCodeTextBox.text(color.asHexString(false));
    }

    private void selectDimension(Dimension dimension) {
        this.dimension = dimension;

        selectedDimension.setMessage(Text.literal(dimension.toString() + " ▽"));
    }

    private void toggleDimensionList() {
        this.dimensionListVisible = !dimensionListVisible;

        if (dimensionListVisible) {
            dimensionOptions.positioning(
                    Positioning.absolute(selectedDimension.baseX() - 5, selectedDimension.baseY() + 20 - 5)
            );
        } else {
            dimensionOptions.positioning(
                    Positioning.absolute(0, 0)
            );
        }


        overworld.visible = dimensionListVisible;
        nether.visible = dimensionListVisible;
        end.visible = dimensionListVisible;
        custom.visible = dimensionListVisible;
    }

    private void createWaypoint() {

        Waypoint waypoint = getWaypoint();

        if (waypoint != null) {
            this.waypointManager.add(waypoint);
            this.waypointManager.save();
        }

        super.close();
    }

    private Waypoint getWaypoint() {
        String name = waypointName.getText();
        try {
            double x = Double.parseDouble(coordinatesX.getText());
            double y = Double.parseDouble(coordinatesY.getText());
            double z = Double.parseDouble(coordinatesZ.getText());


            float pitch = Float.parseFloat(pitchTextBox.getText());
            float yaw = Float.parseFloat(yawTextBox.getText());


            return new Waypoint(
                    name,
                    new Location(
                            dimension,
                            x,
                            y,
                            z,
                            pitch,
                            yaw
                    ),
                    selectedColor.asHexString(false),
                    true
            );

        } catch (NumberFormatException e) {
            return null;
        }
    }

}
