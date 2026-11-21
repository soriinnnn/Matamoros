package com.moros.mixin.inventory;

import com.moros.foundation.registry.ModItems;
import com.moros.feature.workstation.grindstone.GrindstoneMenuExtension;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneMenuResultSlotMixin {
    @Shadow(aliases = {"field_16780", "this$0"})
    private GrindstoneMenu field_16780;

    @Inject(method = "getExperienceAmount", at = @At("HEAD"), cancellable = true)
    private void matamoros$getExactExperience(Level level, CallbackInfoReturnable<Integer> cir) {
        if (this.field_16780 instanceof GrindstoneMenuExtension ext) {
            cir.setReturnValue(ext.matamoros$getXpReward());
        }
    }

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void matamoros$onTake(Player player, ItemStack itemStack, CallbackInfo ci) {
        if (!itemStack.is(ModItems.EXPERIENCE_ORB)) {
            return;
        }
        if (this.field_16780 instanceof GrindstoneMenuExtension ext) {
            ext.matamoros$onTakeMaterial(player, itemStack);
        }
        ci.cancel();
    }
}
