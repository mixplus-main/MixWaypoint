package com.mixplus.mods.mixwaypoint.client.input;

import com.mixplus.mods.api.FormMode;
import com.mixplus.mods.api.KeyBindings;
import com.mixplus.mods.mixwaypoint.client.gui.WaypointFormScreen;
import com.mixplus.mods.mixwaypoint.client.gui.WaypointScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

public class KeyBindsImpl implements KeyBindings {
    private KeyBinding openWaypoints;
    private KeyBinding createWaypoint;

    public KeyBindsImpl() {}


    @Override
    public void register() {
        this.openWaypoints = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.mixwaypoint.open",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_B,
                        KeyBinding.Category.MISC
                )
        );

        this.createWaypoint = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.mixwaypoint.create",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_M,
                        KeyBinding.Category.MISC
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (this.wasOpenWaypointsPressed()) {
                client.setScreen(new WaypointScreen());
            }

            if (this.wasCreateWaypointPressed()) {
                client.setScreen(new WaypointFormScreen(FormMode.CREATE));
            }
        });
    }

    @Override
    public boolean wasOpenWaypointsPressed() {
        return this.openWaypoints.wasPressed();
    }

    @Override
    public boolean wasCreateWaypointPressed() {
        return this.createWaypoint.wasPressed();
    }

}
