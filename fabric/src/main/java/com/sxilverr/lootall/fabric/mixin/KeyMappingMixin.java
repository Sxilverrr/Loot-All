package com.sxilverr.lootall.fabric.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.sxilverr.lootall.client.KeyBindings;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Inject(method = "click", at = @At("HEAD"))
    private static void lootall$openHistory(InputConstants.Key key, CallbackInfo ci) {
        if (KeyBindings.isHistoryKey(key)) {
            KeyBindings.historyPressed = true;
        }
    }
}
