package com.sxilverr.lootall.server;

import com.sxilverr.lootall.Compat;
import com.sxilverr.lootall.Text;
import com.sxilverr.lootall.config.LootConfig;
import com.sxilverr.lootall.core.LootFilter;
import com.sxilverr.lootall.core.LootRecord;
import com.sxilverr.lootall.mixin.ItemFrameAccessor;
import com.sxilverr.lootall.platform.LootPlatform;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
*///?}
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public final class LootAllHandler {
    public static final String GENERATED_FRAME_TAG = "lootall.generated";

    private static TransferService.ResolvedSink activeSink;
    private static int transferredCount;
    private static List<ItemStack> takenItems = new ArrayList<>();
    private static int ticks;

    private LootAllHandler() {
    }

    public static void tick(MinecraftServer server) {
        if (!LootConfig.autoLooting || ++ticks < LootConfig.autoLootingTimer * 20) {
            return;
        }
        ticks = 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isSpectator() && LootPlatform.INSTANCE.canAutoLoot(player)) {
                lootAll(player, true);
            }
        }
    }

    public static void lootAll(ServerPlayer player) {
        lootAll(player, false);
    }

    public static void lootAll(ServerPlayer player, boolean auto) {
        ServerLevel level = (ServerLevel) Compat.level(player);
        int range = LootConfig.range;
        double rangeSq = (double) range * range;

        TransferService.ResolvedSink sink = TransferService.resolveSink(player);
        activeSink = sink;
        transferredCount = 0;
        takenItems = new ArrayList<>();
        Result result = new Result();
        try {
            lootBlocks(player, level, range, rangeSq, result);
            if (LootConfig.includeMinecarts) {
                lootMinecarts(player, level, range, rangeSq, result);
            }
            if (LootConfig.includeItemFrames) {
                lootItemFrames(player, level, range, rangeSq, result);
            }
        } finally {
            activeSink = null;
        }
        if (sink != null && transferredCount > 0 && sink.onComplete() != null) {
            sink.onComplete().run();
        }
        Component transferName = (sink != null && transferredCount > 0) ? sink.name() : null;
        sendFeedback(player, result, auto, transferName);
        for (int i = 0; i < result.sources.size(); i++) {
            LootPlatform.INSTANCE.sendHistory(player,
                    new LootRecord(i == 0, auto, transferName, result.sources.get(i)));
        }
    }

    private static void lootBlocks(ServerPlayer player, ServerLevel level, int range, double rangeSq, Result result) {
        LootPlatform platform = LootPlatform.INSTANCE;
        BlockPos center = player.blockPosition();
        int minChunkX = (center.getX() - range) >> 4;
        int maxChunkX = (center.getX() + range) >> 4;
        int minChunkZ = (center.getZ() - range) >> 4;
        int maxChunkZ = (center.getZ() + range) >> 4;

        List<BlockEntity> targets = new ArrayList<>();
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (center.distSqr(be.getBlockPos()) <= rangeSq) {
                        targets.add(be);
                    }
                }
            }
        }

        for (BlockEntity be : targets) {
            if (LootConfig.excludeBlockedContainers && isBlockedChest(level, be.getBlockPos())) {
                continue;
            }
            if (platform.isLootr(be)) {
                countLootr(result, platform.lootLootr(player, be));
            } else if (be instanceof RandomizableContainerBlockEntity
                    && platform.hasLootTable((RandomizableContainerBlockEntity) be)) {
                RandomizableContainerBlockEntity rc = (RandomizableContainerBlockEntity) be;
                rc.unpackLootTable(player);
                result.items += drain(player, rc);
                rc.setChanged();
                result.containers++;
            }
            addSource(result, level.getBlockState(be.getBlockPos()).getBlock().getName(), be.getBlockPos());
        }
    }

    private static void lootMinecarts(ServerPlayer player, ServerLevel level, int range, double rangeSq, Result result) {
        LootPlatform platform = LootPlatform.INSTANCE;
        AABB box = player.getBoundingBox().inflate(range);
        List<AbstractMinecartContainer> carts = level.getEntitiesOfClass(AbstractMinecartContainer.class, box);
        for (AbstractMinecartContainer cart : carts) {
            if (player.distanceToSqr(cart) > rangeSq) {
                continue;
            }
            if (platform.isLootr(cart)) {
                countLootr(result, platform.lootLootr(player, cart));
            } else if (platform.hasLootTable(cart)) {
                //? if >=1.19 {
                cart.unpackChestVehicleLootTable(player);
                //?} else {
                /*cart.unpackLootTable(player);*/
                //?}
                result.items += drain(player, cart);
                cart.setChanged();
                result.containers++;
            }
            addSource(result, cart.getName(), cart.blockPosition());
        }
    }

    private static void lootItemFrames(ServerPlayer player, ServerLevel level, int range, double rangeSq, Result result) {
        LootPlatform platform = LootPlatform.INSTANCE;
        AABB box = player.getBoundingBox().inflate(range);
        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, box);
        for (ItemFrame frame : frames) {
            if (player.distanceToSqr(frame) > rangeSq) {
                continue;
            }
            int looted = platform.isLootr(frame) ? platform.lootLootr(player, frame) : lootFrame(player, frame);
            if (looted > 0) {
                result.items += looted;
                result.containers++;
            }
            addSource(result, frame.getType().getDescription(), frame.blockPosition());
        }
    }

    private static void addSource(Result result, Component name, BlockPos pos) {
        if (!takenItems.isEmpty()) {
            result.sources.add(new LootRecord.Source(name, pos, takenItems));
            takenItems = new ArrayList<>();
        }
    }

    private static int lootFrame(ServerPlayer player, ItemFrame frame) {
        if (!frame.getTags().contains(GENERATED_FRAME_TAG) || ((ItemFrameAccessor) frame).lootall$isFixed()) {
            return 0;
        }
        ItemStack stack = frame.getItem().copy();
        if (stack.isEmpty() || LootFilter.shouldSkip(stack)) {
            return 0;
        }
        frame.setItem(ItemStack.EMPTY);
        if (!frame.getItem().isEmpty()) {
            return 0;
        }
        int count = stack.getCount();
        giveOrDrop(player, stack);
        return count;
    }

    private static void countLootr(Result result, int looted) {
        if (looted >= 0) {
            result.items += looted;
            result.containers++;
        }
    }

    public static int drain(ServerPlayer player, Container container) {
        int moved = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (LootFilter.shouldSkip(stack)) {
                    continue;
                }
                moved += stack.getCount();
                giveOrDrop(player, stack);
                container.setItem(i, ItemStack.EMPTY);
            }
        }
        return moved;
    }

    public static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        takenItems.add(stack.copy());
        if (activeSink != null) {
            int before = stack.getCount();
            ItemStack remaining = activeSink.sink().insert(stack);
            transferredCount += before - remaining.getCount();
            if (!remaining.isEmpty()) {
                LootPlatform.INSTANCE.giveItem(player, remaining);
            }
        } else {
            LootPlatform.INSTANCE.giveItem(player, stack);
        }
    }

    private static boolean isBlockedChest(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof ChestBlock
                && ChestBlock.isChestBlockedAt(level, pos);
    }

    private static void sendFeedback(ServerPlayer player, Result result, boolean auto, Component transferName) {
        if (LootConfig.feedbackMessage && !(auto && result.containers == 0)) {
            Component message;
            if (result.containers == 0) {
                message = Text.translatable("message.lootall.nothing");
            } else {
                Component itemWord = Text.translatable(
                        result.items == 1 ? "message.lootall.item" : "message.lootall.items");
                Component containerWord = Text.translatable(
                        result.containers == 1 ? "message.lootall.container" : "message.lootall.containers");
                message = Text.translatable("message.lootall.looted",
                        result.items, itemWord, result.containers, containerWord);
            }
            LootPlatform.INSTANCE.sendFeedback(player, message, transferName);
        }
        if (LootConfig.playSound && result.containers > 0) {
            //? if >=1.21.11 {
            /*player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ITEM_PICKUP),
                    SoundSource.PLAYERS, player.getX(), player.getY(), player.getZ(), 1.0F, 1.0F, player.getRandom().nextLong()));
            *///?} else {
            player.playNotifySound(SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            //?}
        }
    }

    private static final class Result {
        private int items;
        private int containers;
        private final List<LootRecord.Source> sources = new ArrayList<>();
    }
}
