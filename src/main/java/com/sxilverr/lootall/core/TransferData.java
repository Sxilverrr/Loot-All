package com.sxilverr.lootall.core;

import net.minecraft.core.BlockPos;
//? if >=1.21.1
/*import net.minecraft.core.HolderLookup;*/
//? if >=1.20 {
import net.minecraft.core.registries.Registries;
//?} else {
/*import net.minecraft.core.Registry;*/
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
//? if >=1.21.5 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.List;
*///?}

public class TransferData extends SavedData {
    private static final String NAME = "lootall_transfer";

    public interface Target {
    }

    public static final class BlockTarget implements Target {
        private final ResourceKey<Level> dimension;
        private final BlockPos pos;

        public BlockTarget(ResourceKey<Level> dimension, BlockPos pos) {
            this.dimension = dimension;
            this.pos = pos;
        }

        public ResourceKey<Level> dimension() {
            return dimension;
        }

        public BlockPos pos() {
            return pos;
        }
    }

    public static final class ItemTarget implements Target {
        private final ResourceLocation item;

        public ItemTarget(ResourceLocation item) {
            this.item = item;
        }

        public ResourceLocation item() {
            return item;
        }
    }

    private final Map<UUID, Target> targets = new HashMap<>();

    //? if >=1.21.5 {
    /*private record Entry(UUID player, Target target) {
    }

    private static final MapCodec<ItemTarget> ITEM_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            ResourceLocation.CODEC.fieldOf("item").forGetter(ItemTarget::item)
    ).apply(i, ItemTarget::new));

    private static final MapCodec<BlockTarget> BLOCK_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(BlockTarget::dimension),
            Codec.INT.fieldOf("x").forGetter(target -> target.pos().getX()),
            Codec.INT.fieldOf("y").forGetter(target -> target.pos().getY()),
            Codec.INT.fieldOf("z").forGetter(target -> target.pos().getZ())
    ).apply(i, (dimension, x, y, z) -> new BlockTarget(dimension, new BlockPos(x, y, z))));

    private static final Codec<Entry> ENTRY_CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("player").forGetter(Entry::player),
            Codec.STRING.<Target>dispatchMap("type", target -> target instanceof ItemTarget ? "item" : "block",
                    type -> "item".equals(type) ? ITEM_CODEC : BLOCK_CODEC).forGetter(Entry::target)
    ).apply(i, Entry::new));

    private static final Codec<TransferData> CODEC = ENTRY_CODEC.listOf().fieldOf("targets").codec().xmap(entries -> {
        TransferData data = new TransferData();
        entries.forEach(entry -> data.targets.put(entry.player(), entry.target()));
        return data;
    }, data -> data.targets.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList());

    private static final SavedDataType<TransferData> TYPE = new SavedDataType<>(NAME, TransferData::new, CODEC, null);
    *///?}

    //? if <1.18 {
    /*public TransferData() {
        super(NAME);
    }
    *///?}

    public static TransferData get(MinecraftServer server) {
        //? if >=1.21.5 {
        /*return server.overworld().getDataStorage().computeIfAbsent(TYPE);
        *///?} else if >=1.21.1 {
        /*return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TransferData::new, TransferData::load, null), NAME);
        *///?} else if >=1.18 {
        return server.overworld().getDataStorage().computeIfAbsent(
                TransferData::load, TransferData::new, NAME);
        //?} else {
        /*return server.overworld().getDataStorage().computeIfAbsent(
                TransferData::new, NAME);
        *///?}
    }

    public Target getTarget(UUID player) {
        return targets.get(player);
    }

    public void setBlockTarget(UUID player, ResourceKey<Level> dimension, BlockPos pos) {
        targets.put(player, new BlockTarget(dimension, pos));
        setDirty();
    }

    public void setItemTarget(UUID player, ResourceLocation item) {
        targets.put(player, new ItemTarget(item));
        setDirty();
    }

    public void clear(UUID player) {
        if (targets.remove(player) != null) {
            setDirty();
        }
    }

    //? if <1.21.5 {
    private static ResourceLocation rl(String s) {
        //? if >=1.21.1 {
        /*return ResourceLocation.parse(s);
        *///?} else {
        return new ResourceLocation(s);
        //?}
    }

    private static ResourceKey<Level> dimKey(String dimension) {
        //? if >=1.20 {
        return ResourceKey.create(Registries.DIMENSION, rl(dimension));
        //?} else {
        /*return ResourceKey.create(Registry.DIMENSION_REGISTRY, rl(dimension));*/
        //?}
    }

    //? if >=1.18 {
    public static TransferData load(CompoundTag tag/*? if >=1.21.1 {*//*, HolderLookup.Provider registries*//*?}*/) {
        TransferData data = new TransferData();
        data.read(tag);
        return data;
    }
    //?} else {
    /*@Override
    public void load(CompoundTag tag) {
        targets.clear();
        read(tag);
    }
    *///?}

    private void read(CompoundTag tag) {
        ListTag list = tag.getList("targets", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            UUID player = entry.getUUID("player");
            if ("item".equals(entry.getString("type"))) {
                targets.put(player, new ItemTarget(rl(entry.getString("item"))));
            } else {
                ResourceKey<Level> dimension = dimKey(entry.getString("dimension"));
                BlockPos pos = new BlockPos(entry.getInt("x"), entry.getInt("y"), entry.getInt("z"));
                targets.put(player, new BlockTarget(dimension, pos));
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag/*? if >=1.21.1 {*//*, HolderLookup.Provider registries*//*?}*/) {
        ListTag list = new ListTag();
        targets.forEach((player, target) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("player", player);
            if (target instanceof ItemTarget) {
                ItemTarget item = (ItemTarget) target;
                entry.putString("type", "item");
                entry.putString("item", item.item().toString());
            } else if (target instanceof BlockTarget) {
                BlockTarget block = (BlockTarget) target;
                entry.putString("type", "block");
                entry.putString("dimension", block.dimension().location().toString());
                entry.putInt("x", block.pos().getX());
                entry.putInt("y", block.pos().getY());
                entry.putInt("z", block.pos().getZ());
            }
            list.add(entry);
        });
        tag.put("targets", list);
        return tag;
    }
    //?}
}
