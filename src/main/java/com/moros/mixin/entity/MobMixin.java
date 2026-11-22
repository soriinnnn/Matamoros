package com.moros.mixin.entity;

import com.moros.feature.equipment.durability.ArmorDecayHandler;
import com.moros.feature.equipment.durability.DurabilityGenerator;
import com.moros.feature.equipment.effect.ArmorResistanceHandler;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import com.moros.feature.equipment.quality.QualityGenerator;
import com.moros.feature.world.dimension.underworld.UnderworldSpawnHandler;
import com.moros.feature.world.moon.MoonEventHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Unique
    private static final double IRON_GOLEM_ATTACK_RANGE_SQR = 16.0;
    
    @Inject(method = "populateDefaultEquipmentSlots", at = @At("RETURN"))
    private void matamoros$populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        Mob mob = (Mob) (Object) this;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack replaced = ModItemFilter.replace(stack);
            if (replaced != stack) {
                mob.setItemSlot(slot, replaced);
            }
            QualityGenerator.applyRandomQualityIfQualifiable(replaced, random);
            DurabilityGenerator.applyRandomDurabilityIfDamageable(replaced, random);
        }
        ArmorDecayHandler.updateArmorDecay(mob);
    }

    @Redirect(method = "dropCustomDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setDamageValue(I)V"))
    private void matamoros$dropCustomDeathLoot(ItemStack stack, int vanillaRandomDamage) {
        stack.setDamageValue(Math.min(stack.getDamageValue(), stack.getMaxDamage() - 1));
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void matamoros$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        Mob mob = (Mob) (Object) this;
        ServerLevel serverLevel = level.getLevel();
        MoonEventHandler.onSpawn(mob, serverLevel);
        UnderworldSpawnHandler.onSpawn(mob, serverLevel);
        ArmorResistanceHandler.updateResistance(mob);
    }

    @Inject(method = "isWithinMeleeAttackRange", at = @At("HEAD"), cancellable = true)
    private void matamoros$isWithinMeleeAttackRange$ironGolem(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        Mob mob = (Mob) (Object) this;
        if (mob.getType() == EntityType.IRON_GOLEM && mob.distanceToSqr(entity) <= IRON_GOLEM_ATTACK_RANGE_SQR) {
            cir.setReturnValue(true);
        }
    }
}
