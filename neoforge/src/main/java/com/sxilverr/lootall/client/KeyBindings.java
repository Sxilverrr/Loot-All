package com.sxilverr.lootall.client;

import com.sxilverr.lootall.Config;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;
//? if >=1.21.9 {
/*import net.minecraft.resources.ResourceLocation;
*///?}

@EventBusSubscriber(modid = Config.MOD_ID, value = Dist.CLIENT)
public class KeyBindings {
    //? if >=1.21.9 {
    /*private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(ResourceLocation.fromNamespaceAndPath(Config.MOD_ID, Config.MOD_ID));
    *///?} else {
    private static final String CATEGORY = "key.categories.lootall";
    //?}

    public static final KeyMapping LOOT_ALL = new KeyMapping(
            "key.lootall.loot_all",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_MINUS,
            CATEGORY);

    public static final KeyMapping SET_TRANSFER_TARGET = new KeyMapping(
            "key.lootall.set_transfer_target",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_EQUAL,
            CATEGORY);

    public static final KeyMapping LOOT_HISTORY = new KeyMapping(
            "key.lootall.loot_history",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY);

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        //? if >=1.21.9 {
        /*event.registerCategory(CATEGORY);
        *///?}
        event.register(LOOT_ALL);
        event.register(LOOT_HISTORY);
        if (Config.transferEnabledForRegistration()) {
            event.register(SET_TRANSFER_TARGET);
        }
    }
}
