package com.sxilverr.lootall.client;

import com.sxilverr.lootall.core.LootRecord;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class LootHistory {
    private static final int MAX_LOOTS = 50;

    static final List<Loot> LOOTS = new ArrayList<>();

    private LootHistory() {
    }

    public static void add(LootRecord record) {
        if (record.first || LOOTS.isEmpty()) {
            LOOTS.add(0, new Loot(record.auto, record.transfer));
            if (LOOTS.size() > MAX_LOOTS) {
                LOOTS.remove(MAX_LOOTS);
            }
        }
        Loot loot = LOOTS.get(0);
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack stack : record.source.items) {
            loot.items += stack.getCount();
            merge(merged, stack);
        }
        loot.sources.add(new LootRecord.Source(record.source.name, record.source.pos, merged));
    }

    public static void clear() {
        LOOTS.clear();
    }

    private static void merge(List<ItemStack> merged, ItemStack stack) {
        for (ItemStack other : merged) {
            if (matches(other, stack)) {
                other.grow(stack.getCount());
                return;
            }
        }
        merged.add(stack.copy());
    }

    private static boolean matches(ItemStack a, ItemStack b) {
        //? if >=1.21 {
        /*return ItemStack.isSameItemSameComponents(a, b);
        *///?} else if >=1.17 {
        return ItemStack.isSameItemSameTags(a, b);
        //?} else {
        /*return ItemStack.isSame(a, b) && ItemStack.tagMatches(a, b);*/
        //?}
    }

    static final class Loot {
        final long time = System.currentTimeMillis();
        final boolean auto;
        final Component transfer;
        final List<LootRecord.Source> sources = new ArrayList<>();
        int items;

        private Loot(boolean auto, Component transfer) {
            this.auto = auto;
            this.transfer = transfer;
        }
    }
}
