package com.sxilverr.lootall.compat;

//? if >=1.21 {
/*import com.sxilverr.lootall.server.LootAllHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.entity.BlockEntity;
import noobanidus.mods.lootr.common.api.LootrAPI;
import noobanidus.mods.lootr.common.api.data.ILootrInfoProvider;
import noobanidus.mods.lootr.common.api.data.blockentity.ILootrBlockEntity;
import noobanidus.mods.lootr.common.api.data.inventory.ILootrInventory;

public class LootrCompat {
    public static boolean isLootrContainer(BlockEntity be) {
        return be instanceof ILootrBlockEntity;
    }

    public static boolean isLootrEntity(Entity entity) {
        return entity instanceof ILootrInfoProvider;
    }

    public static int lootContainer(ServerPlayer player, BlockEntity be) {
        if (!(be instanceof ILootrBlockEntity provider)) {
            return -1;
        }
        return loot(player, provider);
    }

    public static int lootEntity(ServerPlayer player, Entity entity) {
        if (!(entity instanceof ILootrInfoProvider provider)) {
            return -1;
        }
        return loot(player, provider);
    }

    private static int loot(ServerPlayer player, ILootrInfoProvider provider) {
        ILootrInventory inventory = LootrAPI.getInventory(provider, player);
        if (inventory == null) {
            return -1;
        }
        int looted = LootAllHandler.drain(player, inventory);
        if (looted == 0 && provider instanceof ItemFrame) {
            return 0;
        }
        inventory.setChanged();
        provider.addOpener(player);
        provider.performOpen(player);
        return looted;
    }
}
*///?}
