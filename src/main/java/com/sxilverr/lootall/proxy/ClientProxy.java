package com.sxilverr.lootall.proxy;

import com.sxilverr.lootall.client.ClientEvents;
import com.sxilverr.lootall.client.KeyBindings;
import com.sxilverr.lootall.client.LootHistory;
import com.sxilverr.lootall.client.TransferFeedback;
import com.sxilverr.lootall.network.LootHistoryMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        KeyBindings.register();
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        MinecraftForge.EVENT_BUS.register(new TransferFeedback());
    }

    @Override
    public void showFeedback(final ITextComponent message, final ITextComponent transfer) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                TransferFeedback.show(message, transfer);
            }
        });
    }

    @Override
    public void addHistory(LootHistoryMessage source) {
        Minecraft.getMinecraft().addScheduledTask(() -> LootHistory.add(source));
    }
}
