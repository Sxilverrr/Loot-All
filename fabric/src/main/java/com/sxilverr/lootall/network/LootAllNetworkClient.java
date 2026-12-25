package com.sxilverr.lootall.network;

import com.sxilverr.lootall.client.LootHistory;
import com.sxilverr.lootall.client.TransferFeedback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
//? if <1.21.1 {
import com.sxilverr.lootall.core.LootRecord;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
//?}

public final class LootAllNetworkClient {

    private LootAllNetworkClient() {
    }

    //? if >=1.21.1 {
    /*public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(LootAllNetwork.LootFeedbackPayload.TYPE, (payload, context) ->
                TransferFeedback.show(payload.message(), payload.transfer().orElse(null)));
        ClientPlayNetworking.registerGlobalReceiver(LootAllNetwork.LootHistoryPayload.TYPE, (payload, context) ->
                LootHistory.add(payload.record()));
    }

    public static void sendLootAll() {
        ClientPlayNetworking.send(new LootAllNetwork.LootAllPayload());
    }

    public static void sendSetBlockTarget(BlockPos pos) {
        ClientPlayNetworking.send(new LootAllNetwork.SetBlockPayload(pos));
    }

    public static void sendClearTarget() {
        ClientPlayNetworking.send(new LootAllNetwork.ClearPayload());
    }
    *///?} else {
    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(LootAllNetwork.LOOT_FEEDBACK, (client, handler, buf, responseSender) -> {
            Component message = buf.readComponent();
            Component transfer = buf.readBoolean() ? buf.readComponent() : null;
            client.execute(() -> TransferFeedback.show(message, transfer));
        });
        ClientPlayNetworking.registerGlobalReceiver(LootAllNetwork.LOOT_HISTORY, (client, handler, buf, responseSender) -> {
            LootRecord record = LootRecord.read(buf);
            client.execute(() -> LootHistory.add(record));
        });
    }

    public static void sendLootAll() {
        ClientPlayNetworking.send(LootAllNetwork.LOOT_ALL, PacketByteBufs.create());
    }

    public static void sendSetBlockTarget(BlockPos pos) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(pos);
        ClientPlayNetworking.send(LootAllNetwork.SET_BLOCK_TARGET, buf);
    }

    public static void sendClearTarget() {
        ClientPlayNetworking.send(LootAllNetwork.CLEAR_TARGET, PacketByteBufs.create());
    }
    //?}
}
