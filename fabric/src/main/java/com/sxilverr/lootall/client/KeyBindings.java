package com.sxilverr.lootall.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sxilverr.lootall.Config;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
//? if >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}

public final class KeyBindings {
    //? if >=1.21.9 {
    /*private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath(Config.MOD_ID, Config.MOD_ID));
    *///?} else {
    private static final String CATEGORY = "key.categories.lootall";
    //?}

    public static KeyMapping LOOT_ALL;
    public static KeyMapping SET_TRANSFER_TARGET;
    public static KeyMapping LOOT_HISTORY;
    public static boolean historyPressed;

    private KeyBindings() {
    }

    public static boolean isHistoryKey(InputConstants.Key key) {
        return LOOT_HISTORY != null && !LOOT_HISTORY.isUnbound()
                && KeyBindingHelper.getBoundKeyOf(LOOT_HISTORY).equals(key);
    }

    public static void register() {
        LOOT_ALL = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lootall.loot_all",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_MINUS,
                CATEGORY));
        LOOT_HISTORY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.lootall.loot_history",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                CATEGORY));
        if (Config.transferEnabledForRegistration()) {
            SET_TRANSFER_TARGET = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                    "key.lootall.set_transfer_target",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_EQUAL,
                    CATEGORY));
        }
    }
}
