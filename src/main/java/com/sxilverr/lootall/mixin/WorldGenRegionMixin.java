package com.sxilverr.lootall.mixin;

import com.sxilverr.lootall.server.LootAllHandler;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void lootall$tagGeneratedFrame(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemFrame && !((ItemFrame) entity).getItem().isEmpty()) {
            entity.addTag(LootAllHandler.GENERATED_FRAME_TAG);
        }
    }
}
