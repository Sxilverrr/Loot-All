package com.sxilverr.lootall.compat;

//? if <1.21 {
import com.sxilverr.lootall.server.LootAllHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.zestyblaze.lootr.api.blockentity.ILootBlockEntity;
import net.zestyblaze.lootr.data.DataStorage;
import net.zestyblaze.lootr.data.SpecialChestInventory;
import net.zestyblaze.lootr.entity.LootrChestMinecartEntity;
import net.zestyblaze.lootr.network.NetworkConstants;

public class LootrCompat {
    public static boolean isLootrContainer(BlockEntity be) {
        return be instanceof ILootBlockEntity;
    }

    public static boolean isLootrEntity(Entity entity) {
        return entity instanceof LootrChestMinecartEntity;
    }

    public static int lootContainer(ServerPlayer player, BlockEntity be) {
        if (!(be instanceof ILootBlockEntity tile) || !(be instanceof RandomizableContainerBlockEntity rc)) {
            return -1;
        }
        SpecialChestInventory inventory = DataStorage.getInventory(
                be.getLevel(), tile.getTileId(), be.getBlockPos(), player, rc, tile::unpackLootTable);
        if (inventory == null) {
            return -1;
        }
        int looted = LootAllHandler.drain(player, inventory);
        inventory.setChanged();
        if (tile.getOpeners().add(player.getUUID())) {
            be.setChanged();
            tile.updatePacketViaState();
        }
        return looted;
    }

    public static int lootEntity(ServerPlayer player, Entity entity) {
        if (!(entity instanceof LootrChestMinecartEntity cart)) {
            return -1;
        }
        SpecialChestInventory inventory = DataStorage.getInventory(cart.level(), cart, player, cart::addLoot);
        if (inventory == null) {
            return -1;
        }
        int looted = LootAllHandler.drain(player, inventory);
        inventory.setChanged();
        cart.addOpener(player);
        NetworkConstants.sendOpenCart(cart.getId(), player);
        return looted;
    }
}
//?}
