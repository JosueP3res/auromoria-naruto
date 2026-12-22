package com.auromoria.naruto.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.glfw.GLFW;

public final class KeyBindings {
    public static final String CATEGORY = "key.categories.auromoria_naruto";

    public static final KeyBinding OPEN_MENU = new KeyBinding(
        "key.auromoria_naruto.open_menu",
        GLFW.GLFW_KEY_K,
        CATEGORY
    );

    public static final KeyBinding CHARGE_CHAKRA = new KeyBinding(
        "key.auromoria_naruto.charge_chakra",
        GLFW.GLFW_KEY_C,
        CATEGORY
    );

    public static final KeyBinding CYCLE_SKILL = new KeyBinding(
        "key.auromoria_naruto.cycle_skill",
        GLFW.GLFW_KEY_R,
        CATEGORY
    );

    public static final KeyBinding PREV_SKILL = new KeyBinding(
        "key.auromoria_naruto.prev_skill",
        GLFW.GLFW_KEY_Z,
        CATEGORY
    );

    public static final KeyBinding CAST_SKILL = new KeyBinding(
        "key.auromoria_naruto.cast_skill",
        GLFW.GLFW_KEY_V,
        CATEGORY
    );

    public static final KeyBinding TOGGLE_DOJUTSU = new KeyBinding(
        "key.auromoria_naruto.toggle_dojutsu",
        GLFW.GLFW_KEY_G,
        CATEGORY
    );

    private KeyBindings() {
    }

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_MENU);
        ClientRegistry.registerKeyBinding(CHARGE_CHAKRA);
        ClientRegistry.registerKeyBinding(CYCLE_SKILL);
        ClientRegistry.registerKeyBinding(PREV_SKILL);
        ClientRegistry.registerKeyBinding(CAST_SKILL);
        ClientRegistry.registerKeyBinding(TOGGLE_DOJUTSU);
    }
}
