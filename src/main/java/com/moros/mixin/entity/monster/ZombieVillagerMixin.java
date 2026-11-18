package com.moros.mixin.entity.monster;

import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerMixin {
    @Unique
    private static final int ENCHANTED_CONVERSION_TICKS = 200;

    @Shadow
    private void startConverting(@Nullable UUID conversionStarter, int conversionTime) {}

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract$enchantedGoldenAppleCure(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            return;
        }
        ZombieVillager villager = (ZombieVillager) (Object) this;
        if (!villager.hasEffect(MobEffects.WEAKNESS) || villager.isConverting()) {
            cir.setReturnValue(InteractionResult.CONSUME);
            return;
        }
        stack.consume(1, player);
        if (!villager.level().isClientSide) {
            this.startConverting(player.getUUID(), ENCHANTED_CONVERSION_TICKS);
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
