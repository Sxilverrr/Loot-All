package com.sxilverr.lootall.mixin;

import com.sxilverr.lootall.server.LootAllHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFrame.class)
public abstract class ItemFrameMixin {
    @Inject(method = "setItem(Lnet/minecraft/world/item/ItemStack;Z)V", at = @At("HEAD"))
    private void lootall$clearGeneratedTag(ItemStack stack, boolean updateNeighbours, CallbackInfo ci) {
        if (updateNeighbours) {
            ((Entity) (Object) this).removeTag(LootAllHandler.GENERATED_FRAME_TAG);
        }
    }
}
