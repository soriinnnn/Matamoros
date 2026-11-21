package com.moros.client.mixin.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenOverlayMixin {
    @Inject(method = "getGameInformation", at = @At("RETURN"), cancellable = true)
    private void matamoros$getGameInformation$filter(CallbackInfoReturnable<List<String>> cir) {
        List<String> original = cir.getReturnValue();
        List<String> filtered = new ArrayList<>();
        for (String line : original) {
            if (line.startsWith("Minecraft ") || line.contains(" fps")) {
                filtered.add(line);
            }
        }
        cir.setReturnValue(filtered);
    }

    @Inject(method = "getSystemInformation", at = @At("RETURN"), cancellable = true)
    private void matamoros$getSystemInformation$filter(CallbackInfoReturnable<List<String>> cir) {
        List<String> original = cir.getReturnValue();
        List<String> filtered = new ArrayList<>();
        for (String line : original) {
            if (line.startsWith("Mem:")) {
                filtered.add(line);
                break;
            }
        }
        cir.setReturnValue(filtered);
    }
}
