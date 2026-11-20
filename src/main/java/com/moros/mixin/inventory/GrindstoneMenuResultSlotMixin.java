package com.moros.mixin.inventory;

import com.moros.world.inventory.GrindstoneMenuExtension;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneMenuResultSlotMixin {
    @Final @Shadow(aliases = {"field_16780", "this$0"})
    private GrindstoneMenu field_16780;

    @Inject(method = "getExperienceAmount", at = @At("HEAD"), cancellable = true)
    private void matamoros$getExperienceAmount(Level level, CallbackInfoReturnable<Integer> cir) {
        if (this.field_16780 instanceof GrindstoneMenuExtension ext) {
            cir.setReturnValue(ext.matamoros$getXpReward());
        }
    }
}
