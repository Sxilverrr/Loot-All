package com.sxilverr.lootall;

import com.sxilverr.lootall.network.PacketHandler;
import com.sxilverr.lootall.proxy.CommonProxy;
import com.sxilverr.lootall.server.GeneratedFrames;
import com.sxilverr.lootall.server.ServerEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = LootAll.MODID, name = LootAll.NAME, version = LootAll.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", useMetadata = true,
        guiFactory = "com.sxilverr.lootall.client.GuiFactory")
public class LootAll {
    public static final String MODID = "lootall";
    public static final String NAME = "Loot All";
    public static final String VERSION = "1.4.0";

    @SidedProxy(clientSide = "com.sxilverr.lootall.proxy.ClientProxy",
            serverSide = "com.sxilverr.lootall.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.init(event.getSuggestedConfigurationFile());
        PacketHandler.register();
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
        MinecraftForge.EVENT_BUS.register(new GeneratedFrames());
        proxy.init(event);
    }
}
