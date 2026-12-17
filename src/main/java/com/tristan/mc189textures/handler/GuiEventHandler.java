package com.tristan.mc189textures.handler;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class GuiEventHandler {
    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiMainMenu)) return;

        GuiButton realms = null;
        GuiButton mods = null;
        for (Object o : event.buttonList) {
            if (o instanceof GuiButton) {
                GuiButton b = (GuiButton) o;
                if (b.id == 14) realms = b; // Realms
                if (b.id == 6) mods = b;    // Mods (Forge)
            }
        }

        if (realms != null) {
            realms.visible = false;
            realms.enabled = false;

            if (mods != null) {
                // Make Mods take the full row (cover both buttons' space)
                int left = Math.min(realms.xPosition, mods.xPosition);
                int right = Math.max(realms.xPosition + realms.width, mods.xPosition + mods.width);
                mods.xPosition = left;
                mods.width = right - left;
                mods.yPosition = realms.yPosition; // same row
            }
        }
    }

    @SubscribeEvent
    public void onBackgroundDraw(GuiScreenEvent.BackgroundDrawnEvent event) {
        GuiScreen gui = event.gui;
        if (gui == null) return;
        if (gui instanceof GuiMainMenu) return;
        if (gui instanceof GuiDownloadTerrain) return;

        int w = gui.width;
        int h = gui.height;
        boolean inWorld = net.minecraft.client.Minecraft.getMinecraft().theWorld != null;
        if (inWorld) {
            // In-game: keep transparent (no dirt/background overlay)
            return;
        } else {
            // Menu screens: pure black background
            GuiScreen.drawRect(0, 0, w, h, 0xFF000000);
        }
    }
}
