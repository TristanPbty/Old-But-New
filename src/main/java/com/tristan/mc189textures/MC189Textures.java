package com.tristan.mc189textures;

import com.tristan.mc189textures.client.ChatSuggestHandler;
import com.tristan.mc189textures.client.ClientHandler;
import com.tristan.mc189textures.config.ModConfig;
import com.tristan.mc189textures.handler.GuiEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = MC189Textures.MODID, name = MC189Textures.NAME, version = MC189Textures.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class MC189Textures {
    public static final String MODID = "mc189textures";
    public static final String NAME = "MC 1.8.9 New Textures";
    public static final String VERSION = "0.1.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.init(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new GuiEventHandler());
        MinecraftForge.EVENT_BUS.register(new ChatSuggestHandler());
        ClientHandler clientHandler = new ClientHandler();
        MinecraftForge.EVENT_BUS.register(clientHandler);
        FMLCommonHandler.instance().bus().register(clientHandler);
    }
}
