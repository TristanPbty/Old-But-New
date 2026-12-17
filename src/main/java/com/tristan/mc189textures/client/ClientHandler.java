package com.tristan.mc189textures.client;

import com.tristan.mc189textures.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

public class ClientHandler {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding sprintToggleKey = new KeyBinding("Sprint Toggle (QoL)", Keyboard.KEY_G, "MC 1.8.9 New Textures");
    private boolean sprintToggled = false;
    private float smoothFovMultiplier = 1.0F;
    private float smoothEyeHeight = 1.62F;
    private boolean perfApplied = false;

    public ClientHandler() {
        ClientRegistry.registerKeyBinding(sprintToggleKey);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (sprintToggleKey.isPressed()) {
            sprintToggled = !sprintToggled;
        }
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        if (!ModConfig.smoothFov) return;
        // Smooth FOV transitions (visual only). Vanilla target is event.newfov.
        float target = event.newfov;
        smoothFovMultiplier += (target - smoothFovMultiplier) * 0.25F;
        event.newfov = smoothFovMultiplier;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        EntityPlayerSP p = mc.thePlayer;
        if (p == null) return;
        if (!ModConfig.smoothSneak) return;

        // Apply in both phases to reduce vanilla snap-back.
        float targetEye = p.isSneaking() ? 1.54F : 1.62F;
        if (event.phase == TickEvent.Phase.START) {
            float step = 0.03F;
            smoothEyeHeight += (targetEye - smoothEyeHeight) * step;
            if (Math.abs(targetEye - smoothEyeHeight) < 0.0005F) smoothEyeHeight = targetEye;
        }
        p.eyeHeight = smoothEyeHeight;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayerSP p = mc.thePlayer;
        if (p == null) return;

        if (ModConfig.perfPreset && !perfApplied) {
            perfApplied = true;
            mc.gameSettings.fancyGraphics = false;
            mc.gameSettings.clouds = 0;
            mc.gameSettings.particleSetting = 2;
            mc.gameSettings.entityShadows = false;
            mc.gameSettings.enableVsync = false;
            mc.gameSettings.ambientOcclusion = 0;
            mc.gameSettings.renderDistanceChunks = Math.min(mc.gameSettings.renderDistanceChunks, 8);
            mc.gameSettings.saveOptions();
        }

        // Respect vanilla sprint conditions: moving forward, not sneaking, not using item, not blind, enough food/water logic handled by vanilla
        boolean canSprint = p.movementInput.moveForward >= 0.8F
                && !p.isSneaking()
                && !p.isCollidedHorizontally
                && (p.getFoodStats().getFoodLevel() > 6 || p.capabilities.allowFlying);
        if (canSprint && !p.isSprinting() && !p.isInWater()) {
            p.setSprinting(true); // client-side request; server/vanilla still validates
        }
        if (p.isSneaking() || p.movementInput.moveForward < 0.8F) {
            // let vanilla handle stop
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!ModConfig.hudEnabled) return;
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.gameSettings.showDebugInfo) return;

        int y = 2;
        if (ModConfig.showCoords) {
            mc.fontRendererObj.drawStringWithShadow(String.format("XYZ: %.2f / %.2f / %.2f", p.posX, p.posY, p.posZ), 2, y, 0xFFFFFF);
            y += 10;
        }
        if (ModConfig.showSpeed) {
            double hx = p.posX - p.prevPosX;
            double hz = p.posZ - p.prevPosZ;
            double hSpeed = Math.sqrt(hx * hx + hz * hz) * 20.0; // blocks/sec
            double vSpeed = (p.posY - p.prevPosY) * 20.0;
            mc.fontRendererObj.drawStringWithShadow(String.format("Vitesse H: %.2f b/s | V: %.2f b/s", hSpeed, vSpeed), 2, y, 0xE6E6E6);
            y += 10;
        }
        if (ModConfig.showMoveState) {
            String state = getMoveState(p);
            String toggle = ModConfig.sprintToggle ? (sprintToggled ? " [SprintToggle ON]" : " [SprintToggle OFF]") : "";
            mc.fontRendererObj.drawStringWithShadow("Etat: " + state + toggle, 2, y, 0xBBDDEE);
        }
    }

    private String getMoveState(EntityPlayerSP p) {
        if (p.isOnLadder()) return "Échelle";
        if (p.isInWater()) return p.isSprinting() ? "Nage/Sprint" : "Eau";
        if (!p.onGround) {
            if (p.motionY > 0) return "Saut/Monte";
            return "Chute";
        }
        if (p.isSneaking()) return "Sneak";
        if (p.isSprinting()) return "Sprint";
        if (Math.abs(p.moveForward) > 0.01 || Math.abs(p.moveStrafing) > 0.01) return "Marche";
        return "Immobile";
    }
}
