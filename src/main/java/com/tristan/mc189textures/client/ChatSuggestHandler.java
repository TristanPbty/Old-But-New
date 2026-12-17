package com.tristan.mc189textures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ChatSuggestHandler {
    private static final List<String> COMMANDS = Arrays.asList(
            "/advancement","/ban","/ban-ip","/banlist","/clear","/clone","/defaultgamemode","/deop",
            "/difficulty","/effect","/enchant","/execute","/fill","/gamemode","/gamerule","/give",
            "/help","/kick","/kill","/list","/me","/msg","/op","/pardon","/particle","/playsound",
            "/replaceitem","/say","/scoreboard","/seed","/setblock","/setworldspawn","/spawnpoint",
            "/spreadplayers","/stats","/stop","/summon","/teleport","/tp","/tell","/tellraw","/testfor",
            "/time","/title","/toggledownfall","/trigger","/weather","/whitelist","/worldborder","/xp"
    );

    private Field inputFieldRef;

    private GuiTextField getInput(GuiChat chat) {
        try {
            if (inputFieldRef == null) {
                inputFieldRef = GuiChat.class.getDeclaredField("inputField");
                inputFieldRef.setAccessible(true);
            }
            Object o = inputFieldRef.get(chat);
            if (o instanceof GuiTextField) return (GuiTextField) o;
        } catch (Exception ignored) {
        }
        try {
            Field f = GuiChat.class.getDeclaredField("field_146415_a");
            f.setAccessible(true);
            Object o = f.get(chat);
            if (o instanceof GuiTextField) return (GuiTextField) o;
        } catch (Exception ignored) {
        }
        return null;
    }

    @SubscribeEvent
    public void onDrawPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!(event.gui instanceof GuiChat)) return;
        GuiChat chat = (GuiChat) event.gui;
        GuiTextField input = getInput(chat);
        if (input == null) return;
        String text = input.getText();
        if (text == null || !text.startsWith("/")) return;

        List<String> matches = getSuggestions(text);
        if (matches.isEmpty()) return;

        Minecraft mc = Minecraft.getMinecraft();
        int x = 4;
        int lineH = 10;
        int max = Math.min(matches.size(), 8);
        int boxH = max * lineH + 4;
        int boxW = 0;
        for (int i = 0; i < max; i++) {
            int w = mc.fontRendererObj.getStringWidth(matches.get(i)) + 8;
            if (w > boxW) boxW = w;
        }
        int y = chat.height - 14 - boxH - 2;

        GuiScreen.drawRect(x - 2, y - 2, x + boxW, y + boxH, 0xC0101010);
        GuiScreen.drawRect(x - 2, y - 2, x + boxW, y - 1, 0x80FFFFFF);
        GuiScreen.drawRect(x - 2, y + boxH - 1, x + boxW, y + boxH, 0x80FFFFFF);

        int yy = y + 2;
        for (int i = 0; i < max; i++) {
            String m = matches.get(i);
            int color = (i == 0) ? 0xFFFFFF55 : 0xFFE0E0E0;
            mc.fontRendererObj.drawStringWithShadow(m, x + 2, yy, color);
            yy += lineH;
        }
    }

    private List<String> getSuggestions(String text) {
        String lower = text.toLowerCase();
        // Command name stage
        if (!lower.contains(" ")) {
            List<String> out = new ArrayList<String>();
            for (String cmd : COMMANDS) {
                if (cmd.startsWith(lower)) out.add(cmd);
            }
            return out;
        }

        // Argument stage (simple local suggestions)
        String[] parts = lower.split(" ", -1);
        String cmd = parts[0];
        int argIndex = parts.length - 2; // 0 = first arg
        String current = parts[parts.length - 1];

        List<String> base = argSuggestions(cmd, argIndex);
        if (base.isEmpty()) {
            // fallback: player names
            base = playerNames();
        }

        List<String> out = new ArrayList<String>();
        for (String s : base) {
            if (s.toLowerCase().startsWith(current)) out.add(s);
        }
        return out;
    }

    private List<String> argSuggestions(String cmd, int argIndex) {
        if (argIndex == 0) {
            if ("/gamemode".equals(cmd)) return Arrays.asList("survival","creative","adventure","spectator","0","1","2","3");
            if ("/difficulty".equals(cmd)) return Arrays.asList("peaceful","easy","normal","hard","0","1","2","3");
            if ("/defaultgamemode".equals(cmd)) return Arrays.asList("survival","creative","adventure","spectator");
            if ("/weather".equals(cmd)) return Arrays.asList("clear","rain","thunder");
            if ("/time".equals(cmd)) return Arrays.asList("set","add","query");
            if ("/gamerule".equals(cmd)) return Arrays.asList("doDaylightCycle","keepInventory","mobGriefing","doMobSpawning","doFireTick","naturalRegeneration","commandBlockOutput","sendCommandFeedback","showDeathMessages");
            if ("/xp".equals(cmd)) return Arrays.asList("1","5","10","30");
            if ("/effect".equals(cmd)) return Arrays.asList("clear","minecraft:speed","minecraft:strength","minecraft:regeneration","minecraft:invisibility","minecraft:jump_boost");
            if ("/enchant".equals(cmd)) return playerNames();
            if ("/give".equals(cmd) || "/tp".equals(cmd) || "/tell".equals(cmd) || "/msg".equals(cmd) || "/kick".equals(cmd) || "/ban".equals(cmd) || "/pardon".equals(cmd) || "/op".equals(cmd) || "/deop".equals(cmd) || "/clear".equals(cmd) || "/kill".equals(cmd)) return playerNames();
            if ("/setblock".equals(cmd) || "/fill".equals(cmd)) return Arrays.asList("~","minecraft:stone","minecraft:air","minecraft:dirt","minecraft:grass");
            if ("/summon".equals(cmd)) return Arrays.asList("Zombie","Skeleton","Creeper","Cow","Pig","Sheep","Villager","ArmorStand");
        }
        if (argIndex == 1) {
            if ("/time".equals(cmd)) {
                return Arrays.asList("day","night","1000","6000","0");
            }
            if ("/gamerule".equals(cmd)) return Arrays.asList("true","false");
            if ("/give".equals(cmd)) return Arrays.asList("minecraft:diamond","minecraft:stone","minecraft:apple","minecraft:iron_ingot","minecraft:diamond_sword","minecraft:bow");
            if ("/gamemode".equals(cmd)) return playerNames();
            if ("/enchant".equals(cmd)) return Arrays.asList(
                    "protection","fire_protection","feather_falling","blast_protection","projectile_protection",
                    "respiration","aqua_affinity","thorns","depth_strider","sharpness","smite","bane_of_arthropods",
                    "knockback","fire_aspect","looting","efficiency","silk_touch","unbreaking","fortune",
                    "power","punch","flame","infinity","luck_of_the_sea","lure"
            );
            if ("/effect".equals(cmd)) return Arrays.asList("1","5","10","30","60");
            if ("/xp".equals(cmd)) return playerNames();
        }
        if (argIndex == 2) {
            if ("/time".equals(cmd)) return Arrays.asList("day","night","1000","6000","0");
            if ("/enchant".equals(cmd)) return Arrays.asList("1","2","3","4","5");
            if ("/effect".equals(cmd)) return Arrays.asList("1","10","30","60","120");
            if ("/give".equals(cmd)) return Arrays.asList("1","16","32","64");
        }
        return Collections.emptyList();
    }

    private List<String> playerNames() {
        List<String> names = new ArrayList<String>();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.sendQueue != null) {
            try {
                for (Object o : mc.thePlayer.sendQueue.getPlayerInfoMap()) {
                    if (o instanceof NetworkPlayerInfo) {
                        NetworkPlayerInfo info = (NetworkPlayerInfo) o;
                        if (info.getGameProfile() != null && info.getGameProfile().getName() != null) {
                            names.add(info.getGameProfile().getName());
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        return names;
    }
}
