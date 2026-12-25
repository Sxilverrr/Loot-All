package com.sxilverr.lootall.client;

import com.sxilverr.lootall.network.LootHistoryMessage;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;

import java.util.ArrayList;
import java.util.List;

public final class LootHistory {
    private static final int MAX_LOOTS = 50;

    static final List<Loot> LOOTS = new ArrayList<Loot>();

    private LootHistory() {
    }

    public static void add(LootHistoryMessage source) {
        if (source.first || LOOTS.isEmpty()) {
            LOOTS.add(0, new Loot(source.auto, source.transfer));
            if (LOOTS.size() > MAX_LOOTS) {
                LOOTS.remove(MAX_LOOTS);
            }
        }
        Loot loot = LOOTS.get(0);
        List<ItemStack> merged = new ArrayList<ItemStack>();
        for (ItemStack stack : source.items) {
            loot.items += stack.getCount();
            merge(merged, stack);
        }
        loot.sources.add(new LootHistoryMessage(source.name, source.pos, merged));
    }

    public static void clear() {
        LOOTS.clear();
    }

    private static void merge(List<ItemStack> merged, ItemStack stack) {
        for (ItemStack other : merged) {
            if (ItemStack.areItemsEqual(other, stack) && ItemStack.areItemStackTagsEqual(other, stack)) {
                other.grow(stack.getCount());
                return;
            }
        }
        merged.add(stack.copy());
    }

    static final class Loot {
        final long time = System.currentTimeMillis();
        final boolean auto;
        final ITextComponent transfer;
        final List<LootHistoryMessage> sources = new ArrayList<LootHistoryMessage>();
        int items;

        private Loot(boolean auto, ITextComponent transfer) {
            this.auto = auto;
            this.transfer = transfer;
        }
    }
}
