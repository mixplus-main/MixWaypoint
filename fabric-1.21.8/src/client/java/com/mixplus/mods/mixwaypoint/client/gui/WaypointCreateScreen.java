package com.mixplus.mods.mixwaypoint.client.gui;



import com.mixplus.mods.api.manager.WaypointManager;
import com.mixplus.mods.api.model.Dimension;

import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.*;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.container.OverlayContainer;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.core.Surface;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.concurrent.ThreadLocalRandom;


public class WaypointCreateScreen extends BaseUIModelScreen<FlowLayout> {
    private final WaypointManager waypointManager;

    // Root
    private ButtonComponent okButton;

    // Name
    private TextBoxComponent waypointName;

    // Coordinates
    private TextBoxComponent coordinatesX;
    private TextBoxComponent coordinatesY;
    private TextBoxComponent coordinatesZ;

    // Pitch
    private TextBoxComponent pitchTextBox;
    private TextBoxComponent yawBTextBox;

    // Dimension
    private Dimension dimension = Dimension.OVERWORLD;
    private boolean dimensionListVisible = false;
    private FlowLayout dimensionOptions;
    private ButtonComponent selectedDimension;

    // Dimension Options
    private ButtonComponent overworld;
    private ButtonComponent nether;
    private ButtonComponent end;
    private ButtonComponent custom;

    // Color
    private boolean colorPickerVisible = false;
    private TextBoxComponent colorCodeTextBox;
    private BoxComponent colorView;
    private ButtonComponent colorRandomButton;
    private FlowLayout colorPopup;
    private ColorPickerComponent colorPicker;
    private OverlayContainer<FlowLayout> colorOverlay;
    private ButtonComponent openPicker;
    private Color selectedColor;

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

        this.selectColor(this.randomColor());

        this.initializeDefaultValues();


    }

    private void initializeComponents(FlowLayout rootComponent) {
        rootComponent.surface(Surface.VANILLA_TRANSLUCENT);

        this.okButton = rootComponent.childById(ButtonComponent.class, "ok-button");
        rootComponent.removeChild(okButton);

        this.waypointName = rootComponent.childById(TextBoxComponent.class, "waypoint-name");


        this.coordinatesX = rootComponent.childById(TextBoxComponent.class, "coordinate-x");
        this.coordinatesY = rootComponent.childById(TextBoxComponent.class, "coordinate-y");
        this.coordinatesZ = rootComponent.childById(TextBoxComponent.class, "coordinate-z");


        this.pitchTextBox = rootComponent.childById(TextBoxComponent.class, "pitch-input");
        this.yawBTextBox = rootComponent.childById(TextBoxComponent.class, "yaw-input");


        this.dimensionOptions = rootComponent.childById(FlowLayout.class, "dimension-options");
        this.selectedDimension = rootComponent.childById(ButtonComponent.class, "selected-dimension");

        this.overworld = rootComponent.childById(ButtonComponent.class, "dimension-overworld");
        this.nether = rootComponent.childById(ButtonComponent.class, "dimension-nether");
        this.end = rootComponent.childById(ButtonComponent.class, "dimension-end");
        this.custom = rootComponent.childById(ButtonComponent.class, "dimension-custom");

        overworld.visible = false;
        nether.visible = false;
        end.visible = false;
        custom.visible = false;


        this.colorCodeTextBox = rootComponent.childById(TextBoxComponent.class, "color-code");
        this.colorView = rootComponent.childById(BoxComponent.class, "color-view");
        this.colorRandomButton = rootComponent.childById(ButtonComponent.class, "color-random");
        this.openPicker = rootComponent.childById(ButtonComponent.class, "open-picker");


        this.createButton = rootComponent.childById(ButtonComponent.class, "create-button");
        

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
        this.colorPopup.child(this.okButton);

        this.colorOverlay = Containers.overlay(this.colorPopup);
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
        System.out.println(dimensionId);

        Dimension dimension = switch (dimensionId) {
            case "minecraft:overworld" -> Dimension.OVERWORLD;

            case "minecraft:the_nether" -> Dimension.NETHER;

            case "minecraft:the_end" -> Dimension.END;

            default -> Dimension.CUSTOM;
        };

        this.coordinatesX.text(String.valueOf(x));
        this.coordinatesY.text(String.valueOf(y));
        this.coordinatesZ.text(String.valueOf(z));

        this.pitchTextBox.text(String.valueOf(pitch));
        this.yawBTextBox.text(String.valueOf(yaw));

        this.selectDimension(dimension);
    }

    private void registerEvents(FlowLayout rootComponent) {
        overworld.onPress(button -> {
            this.selectDimension(Dimension.OVERWORLD);
        });

        nether.onPress(button -> {
            this.selectDimension(Dimension.NETHER);
        });

        end.onPress(button -> {
            this.selectDimension(Dimension.END);
        });

        custom.onPress(button -> {
            this.selectDimension(Dimension.CUSTOM);
        });


        selectedDimension.onPress(button -> {
            this.toggleDimensionList();
        });



        openPicker.onPress(button -> rootComponent.child(colorOverlay));

        okButton.onPress(button -> {
            colorPickerVisible = false;
            colorOverlay.remove();
            selectColor(colorPicker.selectedColor());
        });

        colorRandomButton.onPress(button -> {
           this.selectColor(this.randomColor());
        });


        createButton.onPress(button -> createWaypoint());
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

    private void selectDimension(Dimension dimension) {

        this.dimension = dimension;
        if (dimensionListVisible) {
            this.toggleDimensionList();
        }

        selectedDimension.setMessage(Text.literal(dimension.toString() + " ▽"));
    }

    private void selectColor(Color color) {
        this.selectedColor = color;

        colorView.color(color);
        colorCodeTextBox.text(color.asHexString(false));
    }

    private Color randomColor() {
        return Color.ofRgb(
                ThreadLocalRandom.current().nextInt(0x1000000)
        );
    }

    private void createWaypoint() {

        String name = waypointName.getText();

        try {
            double x = Double.parseDouble(coordinatesX.getText());
            double y = Double.parseDouble(coordinatesY.getText());
            double z = Double.parseDouble(coordinatesZ.getText());


            float pitch = Float.parseFloat(pitchTextBox.getText());
            float yaw = Float.parseFloat(yawBTextBox.getText());



            Waypoint waypoint = new Waypoint(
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

            this.waypointManager.add(waypoint);
            this.waypointManager.save();
        } catch (NumberFormatException e) {
            return;
        }

        super.close();
    }

}
