package com.mixplus.mods.mixwaypoint.client.gui;

import com.mixplus.mods.api.FormMode;
import com.mixplus.mods.api.model.Dimension;
import com.mixplus.mods.api.model.Location;
import com.mixplus.mods.api.model.Waypoint;
import com.mixplus.mods.api.storage.WaypointStorage;
import com.mixplus.mods.mixwaypoint.client.MixwaypointClient;
import com.mixplus.mods.mixwaypoint.client.util.ColorUtils;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.*;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.container.OverlayContainer;
import io.wispforest.owo.ui.container.UIContainers;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.core.Sizing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Objects;

public class WaypointFormScreen extends BaseUIModelScreen<FlowLayout> {
    private final FormMode mode;
    private final Waypoint waypoint;

    private final WaypointStorage waypointStorage;

    //Title Label
    private LabelComponent titleLabel;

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

    private ColorPickerComponent colorPicker;
    private ButtonComponent colorPickerOk;
    private OverlayContainer<FlowLayout> colorOverlay;

    private ButtonComponent completionButton;

    public WaypointFormScreen(FormMode mode, Waypoint waypoint) {
        super(
                FlowLayout.class,
                DataSource.asset(
                        Identifier.of("mixwaypoint", "waypoint_form")
                )
        );

        this.mode = Objects.requireNonNull(mode);

        if (mode == FormMode.EDIT) {
            this.waypoint = Objects.requireNonNull(waypoint);
        } else {
            this.waypoint = waypoint;
        }

        this.waypointStorage = MixwaypointClient.getWaypointStorage();

    }

    public WaypointFormScreen(FormMode mode) {
        this(mode, null);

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

        this.initializeDefaultValues();


    }

    private void initializeComponents(FlowLayout rootComponent) {
        //Main Layout
        FlowLayout mainLayout = rootComponent.childById(FlowLayout.class, "main-layout");

        this.titleLabel = mainLayout.childById(LabelComponent.class, "title-label");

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

        this.completionButton = mainLayout.childById(ButtonComponent.class, "completion-button");

    }

    private void initializeColorPicker() {
        this.colorPicker = new ColorPickerComponent();
        this.colorPicker.sizing(
                Sizing.fixed(200),
                Sizing.fixed(100)
        );

        //Color Layout
        FlowLayout colorPopup = UIContainers.verticalFlow(
                Sizing.fixed(220),
                Sizing.fixed(140)
        );

        colorPopup.child(this.colorPicker);
        colorPopup.child(this.colorPickerOk);

        this.colorOverlay = UIContainers.overlay(colorPopup);
        this.colorOverlay.closeOnClick(false);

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


        colorRandomButton.onPress(button -> this.selectColor(ColorUtils.randomColor()));

        openPicker.onPress(button -> {
            rootComponent.child(colorOverlay);
            colorPickerOk.visible = true;

        });

        colorPickerOk.onPress(button -> {
            colorPickerOk.visible = false;
            colorOverlay.remove();
            this.selectColor(colorPicker.selectedColor());

        });




        completionButton.onPress(button -> {
            switch (mode) {
                case EDIT -> this.editWaypoint();

                case CREATE -> this.createWaypoint();
            }
        });
    }

    private void initializeDefaultValues() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;

        if (player == null || client.world == null) {
            return;
        }


        String name;

        double x;
        double y;
        double z;

        float pitch;
        float yaw;

        Dimension dimension;

        Color color;

        switch(mode) {
            case EDIT -> {
                name = waypoint.name();

                Location location = waypoint.location();

                x = location.x();
                y = location.y();
                z = location.z();

                pitch = location.pitch();
                yaw = location.yaw();

                dimension = location.dimension();

                color = ColorUtils.intAsColor(
                        waypoint.colorAsInt()
                );

            }

            case CREATE -> {
                name = "";

                x = player.getX();
                y = player.getY();
                z = player.getZ();

                pitch = player.getPitch();
                yaw = player.getYaw();

                dimension = Dimension.getById(
                        client.world.getRegistryKey().getValue().toString()
                );

                color = ColorUtils.randomColor();
            }

            default -> throw new IllegalStateException(
                    "Unsupported form mode: " + mode
            );
        }


        overworld.visible = false;
        nether.visible = false;
        end.visible = false;
        custom.visible = false;

        dimensionOptions.positioning(
                Positioning.absolute(0, 0)
        );

        String title = switch (mode) {
            case EDIT -> mode.getTitle() + waypoint.name();
            case CREATE -> mode.getTitle();
        };

        this.titleLabel.text(Text.literal(title));

        this.waypointName.text(name);

        this.coordinatesX.text(String.valueOf(x));
        this.coordinatesY.text(String.valueOf(y));
        this.coordinatesZ.text(String.valueOf(z));

        this.pitchTextBox.text(String.valueOf(pitch));
        this.yawTextBox.text(String.valueOf(yaw));

        this.selectDimension(dimension);
        this.selectColor(color);

        this.completionButton.setMessage(Text.literal(mode.getCompletionMessage()));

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

        selectedDimension.setMessage(Text.literal(dimension.toString() + " ▽"));

    }

    private void selectColor(Color color) {
        this.selectedColor = color;

        colorView.color(color);
        colorCodeTextBox.text(color.asHexString(false));

    }


    private void createWaypoint() {
        Waypoint waypoint = getWaypoint();

        if (waypoint != null) {
            this.waypointStorage.add(waypoint);
            this.waypointStorage.save();
        }

        super.close();

    }

    private void editWaypoint() {
        Waypoint updated = getWaypoint();

        if (!waypoint.equals(updated)) {
            this.waypointStorage.update(this.waypoint, updated);
            this.waypointStorage.save();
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

            boolean enabled = switch (mode) {
                case EDIT -> waypoint.enabled();

                default -> true;
            };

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
                    enabled
            );

        } catch (NumberFormatException e) {
            return waypoint;
        }
    }

}
