package com.sxilverr.lootall.core;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
/*import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.ComponentSerialization;
*///?} else {
import net.minecraft.network.FriendlyByteBuf;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class LootRecord {
    public final boolean first;
    public final boolean auto;
    public final Component transfer;
    public final Source source;

    public LootRecord(boolean first, boolean auto, Component transfer, Source source) {
        this.first = first;
        this.auto = auto;
        this.transfer = transfer;
        this.source = source;
    }

    //? if >=1.21 {
    /*public void write(RegistryFriendlyByteBuf buf) {
    *///?} else {
    public void write(FriendlyByteBuf buf) {
    //?}
        buf.writeBoolean(first);
        buf.writeBoolean(auto);
        buf.writeBoolean(transfer != null);
        //? if >=1.21 {
        /*if (transfer != null) {
            ComponentSerialization.STREAM_CODEC.encode(buf, transfer);
        }
        ComponentSerialization.STREAM_CODEC.encode(buf, source.name);
        *///?} else {
        if (transfer != null) {
            buf.writeComponent(transfer);
        }
        buf.writeComponent(source.name);
        //?}
        buf.writeBlockPos(source.pos);
        buf.writeVarInt(source.items.size());
        for (ItemStack stack : source.items) {
            //? if >=1.21 {
            /*ItemStack.STREAM_CODEC.encode(buf, stack);
            *///?} else {
            buf.writeItem(stack);
            //?}
        }
    }

    //? if >=1.21 {
    /*public static LootRecord read(RegistryFriendlyByteBuf buf) {
    *///?} else {
    public static LootRecord read(FriendlyByteBuf buf) {
    //?}
        boolean first = buf.readBoolean();
        boolean auto = buf.readBoolean();
        //? if >=1.21 {
        /*Component transfer = buf.readBoolean() ? ComponentSerialization.STREAM_CODEC.decode(buf) : null;
        Component name = ComponentSerialization.STREAM_CODEC.decode(buf);
        *///?} else {
        Component transfer = buf.readBoolean() ? buf.readComponent() : null;
        Component name = buf.readComponent();
        //?}
        BlockPos pos = buf.readBlockPos();
        int size = buf.readVarInt();
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            //? if >=1.21 {
            /*items.add(ItemStack.STREAM_CODEC.decode(buf));
            *///?} else {
            items.add(buf.readItem());
            //?}
        }
        return new LootRecord(first, auto, transfer, new Source(name, pos, items));
    }

    public static final class Source {
        public final Component name;
        public final BlockPos pos;
        public final List<ItemStack> items;

        public Source(Component name, BlockPos pos, List<ItemStack> items) {
            this.name = name;
            this.pos = pos;
            this.items = items;
        }
    }
}
