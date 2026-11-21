package com.moros.client.input;

import com.moros.config.ModConfig;
import com.moros.foundation.tag.ModTags;
import com.moros.foundation.util.Timer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public final class AutoMiningHandler {
    private static boolean isActive;
    private static int holdTicks;
    private static Timer idleTimer = new Timer(0);
    private static int selectedSlot = -1;

    private AutoMiningHandler() {}
    
    public static void initialize() {
        ClientTickEvents.START_CLIENT_TICK.register(AutoMiningHandler::onTick);
        idleTimer = new Timer(ModConfig.get().tools.mining.autoMining.idleTimeoutTicks);
    }

    private static void onTick(Minecraft client) {
        if (!ModConfig.get().tools.mining.autoMining.enabled) {
            return;
        }
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            if (isActive) {
                deactivate(client, false);
            }
            holdTicks = 0;
            return;
        }
        if (isActive) {
            handleTickActive(client, player);
        } 
        else {
            handleTickInactive(client, player);
        }
    }

    private static void handleTickActive(Minecraft client, LocalPlayer player) {
        if (client.screen != null || !player.isAlive()) {
            deactivate(client, true);
            return;
        }
        if (!isValidTool(player) || hasChangedSlot(player) || hasReceivedDamage(player)) {
            deactivate(client, true);
            return;
        }
        if (idleTimer.getTarget() > 0) {
            if (isAimingAtBlock(client)) {
                idleTimer.resetTimer();
            }
            else if (idleTimer.updateTimer()) {
                deactivate(client, true);
                return;
            }
        }
        client.options.keyAttack.setDown(true);
    }

    private static void handleTickInactive(Minecraft client, LocalPlayer player) {
        if (isValidTool(player) && isHoldingAttack(client) && isAimingAtBlock(client)) {
            holdTicks++;
            return;
        }
        holdTicks = 0;
    }

    public static boolean onMouseButton(Minecraft client, int button, int action) {
        if (!ModConfig.get().tools.mining.autoMining.enabled) {
            return false;
        }
        LocalPlayer player = client.player;
        if (player == null || client.screen != null) {
            return false;
        }
        return isActive ? handleActiveInput(client, button, action) : handleInactiveInput(client, player, button, action);
    }

    private static boolean handleActiveInput(Minecraft client, int button, int action) {
        if (action == GLFW.GLFW_PRESS) {
            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                deactivate(client, true);
                return false;
            }
            if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                deactivate(client, true);
                return true;
            }
        }
        return action == GLFW.GLFW_RELEASE && button == GLFW.GLFW_MOUSE_BUTTON_LEFT;
    }
    
    private static boolean handleInactiveInput(Minecraft client, LocalPlayer player, int button, int action) {
        if (action != GLFW.GLFW_PRESS || button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return false;
        }
        int requiredTicks = ModConfig.get().tools.mining.autoMining.activationHoldTicks;
        if (holdTicks < requiredTicks || !isHoldingAttack(client) || !isValidTool(player) || !isAimingAtBlock(client)) {
            return false;
        }
        activate(client);
        return true;
    }

    private static void activate(Minecraft client) {
        LocalPlayer player = client.player;
        isActive = true;
        holdTicks = 0;
        idleTimer.resetTimer();
        if (player != null) {
            selectedSlot = player.getInventory().selected;
            player.displayClientMessage(Component.translatable("message.matamoros.auto_mining.enabled").withStyle(ChatFormatting.GREEN), true);
        }
    }

    private static void deactivate(Minecraft client, boolean showMessage) {
        LocalPlayer player = client.player;
        isActive = false;
        holdTicks = 0;
        idleTimer.resetTimer();
        selectedSlot = -1;
        if (player != null && showMessage) {
            player.displayClientMessage(Component.translatable("message.matamoros.auto_mining.disabled").withStyle(ChatFormatting.RED), true);
        }
        boolean isLeftClickDown = GLFW.glfwGetMouseButton(client.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!isLeftClickDown) {
            client.options.keyAttack.setDown(false);
        }
    }
    
    private static boolean hasChangedSlot(LocalPlayer player) {
        return player.getInventory().selected != selectedSlot;
    }

    private static boolean hasReceivedDamage(LocalPlayer player) {
        return ModConfig.get().tools.mining.autoMining.cancelOnDamage && player.hurtTime > 0;
    }

    private static boolean isHoldingAttack(Minecraft client) {
        return client.options.keyAttack.isDown();
    }

    private static boolean isValidTool(LocalPlayer player) {
        return player.getMainHandItem().is(ModTags.Items.AUTO_MINING_TOOLS);
    }

    private static boolean isAimingAtBlock(Minecraft client) {
        return client.hitResult != null && client.hitResult.getType() == HitResult.Type.BLOCK;
    }
}
