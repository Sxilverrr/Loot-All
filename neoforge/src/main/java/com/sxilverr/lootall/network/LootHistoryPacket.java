package com.sxilverr.lootall.network;

import com.sxilverr.lootall.Config;
import com.sxilverr.lootall.client.LootHistory;
import com.sxilverr.lootall.core.LootRecord;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LootHistoryPacket(LootRecord record) implements CustomPacketPayload {
    public static final Type<LootHistoryPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Config.MOD_ID, "loot_history"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LootHistoryPacket> CODEC = StreamCodec.of(
            (buf, packet) -> packet.record.write(buf),
            buf -> new LootHistoryPacket(LootRecord.read(buf)));

    @Override
    public Type<LootHistoryPacket> type() {
        return TYPE;
    }

    public static void handle(LootHistoryPacket msg, IPayloadContext ctx) {
        LootHistory.add(msg.record);
    }
}
