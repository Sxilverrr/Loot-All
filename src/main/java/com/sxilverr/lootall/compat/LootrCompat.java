package com.sxilverr.lootall.compat;

import com.sxilverr.lootall.server.LootAllHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityLockableLoot;
import net.minecraft.util.NonNullList;
import net.minecraftforge.fml.common.Loader;
import noobanidus.mods.lootr.api.tile.ILootTile;
import noobanidus.mods.lootr.block.tile.LootrInventoryTileEntity;
import noobanidus.mods.lootr.data.DataStorage;
import noobanidus.mods.lootr.entity.LootrChestMinecartEntity;
import noobanidus.mods.lootr.util.ChestUtil;

public final class LootrCompat {
    public static final boolean LOADED = Loader.isModLoaded("lootr");

    private LootrCompat() {
    }

    public static boolean isContainer(TileEntity tile) {
        return tile instanceof ILootTile;
    }

    public static boolean isCart(Entity entity) {
        return entity instanceof LootrChestMinecartEntity;
    }

    public static int lootContainer(EntityPlayerMP player, TileEntity tile) {
        ILootTile lootr = (ILootTile) tile;
        IInventory inventory = inventory(player, tile, lootr);
        if (inventory == null) {
            return -1;
        }
        int looted = LootAllHandler.drain(player, inventory);
        inventory.markDirty();
        if (lootr.getOpeners().add(player.getUniqueID())) {
            tile.markDirty();
            lootr.updatePacketViaState();
        }
        return looted;
    }

    private static IInventory inventory(EntityPlayerMP player, TileEntity tile, ILootTile lootr) {
        TileEntityLockableLoot container = (TileEntityLockableLoot) tile;
        if (tile instanceof LootrInventoryTileEntity) {
            NonNullList<ItemStack> contents = ((LootrInventoryTileEntity) tile).getCustomInventory();
            return contents == null ? null : DataStorage.getInventory(tile.getWorld(), lootr.getTileId(),
                    ChestUtil.copyItemList(contents), player, tile.getPos(), container);
        }
        return lootr.getTable() == null ? null : DataStorage.getInventory(tile.getWorld(), lootr.getTileId(),
                tile.getPos(), player, container, lootr::fillWithLoot);
    }

    public static int lootCart(EntityPlayerMP player, Entity entity) {
        LootrChestMinecartEntity cart = (LootrChestMinecartEntity) entity;
        IInventory inventory = DataStorage.getInventory(cart.world, cart, player, cart::addLoot, cart.getPosition());
        if (inventory == null) {
            return -1;
        }
        int looted = LootAllHandler.drain(player, inventory);
        inventory.markDirty();
        cart.addOpener(player);
        cart.openInventory(player);
        return looted;
    }
}
