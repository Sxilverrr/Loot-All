package com.sxilverr.lootall.network;

import com.sxilverr.lootall.client.LootHistory;
import com.sxilverr.lootall.core.LootRecord;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
//? if >=1.17 {
import net.minecraftforge.network.NetworkEvent;
//?} else {
/*import net.minecraftforge.fml.network.NetworkEvent;*/
//?}

import java.util.function.Supplier;

public class LootHistoryPacket {
    public static void handle(LootRecord record, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> LootHistory.add(record)));
        context.setPacketHandled(true);
    }
}
