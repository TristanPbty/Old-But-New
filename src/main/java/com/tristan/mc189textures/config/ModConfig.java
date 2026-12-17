package com.tristan.mc189textures.config;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public final class ModConfig {
    private static Configuration config;
    public static boolean hudEnabled = false;
    public static boolean showCoords = true;
    public static boolean showSpeed = true;
    public static boolean showMoveState = true;
    public static boolean sprintToggle = false;
    public static boolean smoothFov = true;
    public static boolean smoothSneak = false;
    public static boolean perfPreset = true;

    private ModConfig() {}

    public static void init(File file) {
        config = new Configuration(file);
        sync();
    }

    public static void sync() {
        if (config == null) return;
        config.load();
        hudEnabled = config.getBoolean("hudEnabled", "hud", true, "Show movement/coords HUD (client-side).");
        showCoords = config.getBoolean("showCoords", "hud", true, "Show coordinates.");
        showSpeed = config.getBoolean("showSpeed", "hud", true, "Show horizontal/vertical speed.");
        showMoveState = config.getBoolean("showMoveState", "hud", true, "Show movement state.");
        sprintToggle = config.getBoolean("sprintToggle", "movement", false, "Sprint toggle (client-side QoL, respects vanilla sprint conditions).");
        smoothFov = config.getBoolean("smoothFov", "camera", true, "Smooth dynamic FOV transitions (visual only).");
        smoothSneak = config.getBoolean("smoothSneak", "camera", true, "Smooth sneak camera transition (visual only, disabled by default).");
        perfPreset = config.getBoolean("perfPreset", "performance", false, "Apply safe performance preset (Fast graphics, reduced particles, no clouds, no entity shadows, VSync off, AO off, render distance <= 8).");
        if (config.hasChanged()) config.save();
    }

    public static void save() { if (config != null && config.hasChanged()) config.save(); }
    public static Configuration getConfig() { return config; }
}
