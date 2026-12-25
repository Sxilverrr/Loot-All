package com.sxilverr.lootall.server;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;

public final class GeneratedFrames {
    static final String TAG = "lootall.generated";

    private static final Field POPULATING = populatingField();

    private static Field populatingField() {
        try {
            Field field = Chunk.class.getDeclaredField("populating");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static boolean isPopulating() {
        try {
            return POPULATING != null && POPULATING.get(null) != null;
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinWorldEvent event) {
        Entity entity = event.getEntity();
        if (!event.getWorld().isRemote && entity instanceof EntityItemFrame && !entity.addedToChunk
                && !((EntityItemFrame) entity).getDisplayedItem().isEmpty() && isPopulating()) {
            entity.addTag(TAG);
        }
    }

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        Entity entity = event.getTarget();
        if (!event.getWorld().isRemote && entity instanceof EntityItemFrame
                && ((EntityItemFrame) entity).getDisplayedItem().isEmpty()) {
            entity.removeTag(TAG);
        }
    }
}
