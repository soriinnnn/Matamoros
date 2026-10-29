package com.moros.mixin.entity;

import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.item.durability.ArmorDecayHandler;
import com.moros.core.item.durability.DurabilityGenerator;
import com.moros.core.item.filter.ModItemFilter;
import com.moros.core.item.quality.QualityGenerator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobMixin implements FearAccess {
    @Unique
    private FearType matamoros$currentFear = FearType.NONE;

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
    
    @Override
    public FearType matamoros$getCurrentFear() {
        return this.matamoros$currentFear;
    }

    @Override
    public void matamoros$setCurrentFear(FearType type) {
        if (type == null) {
            this.matamoros$currentFear = FearType.NONE;
            return;
        }
        this.matamoros$currentFear = type;
    }
}
