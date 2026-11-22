package com.moros.client.mixin.screen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.client.feature.death.DeathQuoteHandler;
import com.moros.config.ModConfig;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {
    @Unique
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    @Unique
    private static final int QUOTE_Y = 85;

    @Shadow
    private int delayTicker;
    @Shadow @Final
    private boolean hardcore;
    @Shadow @Final
    private List<Button> exitButtons;
    @Shadow
    private Button exitToTitleButton;

    @Unique
    private Component matamoros$selectedQuote;
    @Unique
    private int matamoros$savedDelayTicker = -1;

    protected DeathScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void matamoros$init$head(CallbackInfo ci) {
        if (this.delayTicker > 0) {
            this.matamoros$savedDelayTicker = this.delayTicker;
        }
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void matamoros$init$tail(CallbackInfo ci) {
        if (this.matamoros$savedDelayTicker > 0) {
            this.delayTicker = this.matamoros$savedDelayTicker;
            if (this.delayTicker >= 20 && this.exitToTitleButton != null) {
                this.exitToTitleButton.active = true;
            }
            if (!this.exitButtons.isEmpty()) {
                Button respawnButton = this.exitButtons.getFirst();
                respawnButton.active = this.delayTicker >= ModConfig.get().player.death.respawnDelaySeconds * 20;
            }
        }
        if (this.matamoros$selectedQuote == null) {
            this.matamoros$selectedQuote = DeathQuoteHandler.getRandomQuote(RandomSource.create());
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void matamoros$tick$respawnDelay(CallbackInfo ci) {
        if (this.hardcore) {
            return;
        }
        if (this.delayTicker >= 20 && this.exitToTitleButton != null) {
            this.exitToTitleButton.active = true;
        }
        if (this.exitButtons.isEmpty()) {
            return;
        }
        Button respawnButton = this.exitButtons.getFirst();
        respawnButton.active = this.delayTicker >= ModConfig.get().player.death.respawnDelaySeconds * 20;
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", ordinal = 1))
    private void matamoros$render$causeOfDeath(GuiGraphics graphics, Font font, Component causeOfDeath, int x, int y, int color, Operation<Void> original) {
        if (this.hardcore) {
            original.call(graphics, font, causeOfDeath, x, y, color);
        }
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawCenteredString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V", ordinal = 2))
    private void matamoros$render$deathTexts(GuiGraphics graphics, Font font, Component deathScore, int x, int y, int color, Operation<Void> original) {
        if (this.hardcore) {
            original.call(graphics, font, deathScore, x, y, color);
            return;
        }
        int currentY = matamoros$renderQuote(graphics, font, QUOTE_Y);
        matamoros$renderTimer(graphics, font, currentY);
    }

    @Unique
    private int matamoros$renderQuote(GuiGraphics graphics, Font font, int startY) {
        if (this.matamoros$selectedQuote == null) {
            return startY;
        }
        int lineY = startY;
        List<FormattedCharSequence> lines = font.split(this.matamoros$selectedQuote, Math.max(100, this.width - 40));
        for (FormattedCharSequence line : lines) {
            graphics.drawCenteredString(font, line, this.width / 2, lineY, TEXT_COLOR);
            lineY += font.lineHeight + 2;
        }
        return lineY;
    }

    @Unique
    private void matamoros$renderTimer(GuiGraphics graphics, Font font, int startY) {
        int delayTicks = ModConfig.get().player.death.respawnDelaySeconds * 20;
        int remainingSeconds = Math.max(0, (delayTicks - this.delayTicker + 19) / 20);
        if (remainingSeconds > 0) {
            graphics.drawCenteredString(font, Component.translatable("deathScreen.matamoros.respawn_timer", remainingSeconds), this.width / 2, startY + 4, TEXT_COLOR);
        }
    }
}
