package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.feature.player.survival.EffectRemovalAccess;
import com.moros.feature.farming.milk.effect.EffectOrderAccess;
import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import com.moros.feature.equipment.durability.ArmorDecayHandler;
import com.moros.feature.equipment.effect.ArmorResistanceHandler;
import com.moros.feature.entity.monster.util.MobDamageHelper;
import com.moros.feature.entity.monster.util.MobExperienceHandler;
import com.moros.feature.player.nutrition.PlayerNutritionHandler;
import com.moros.feature.player.survival.PlayerEnvironmentHandler;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

import com.moros.feature.player.survival.PlayerSaturationHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements EffectOrderAccess, EffectRemovalAccess {
    @Unique
    private final Deque<Holder<MobEffect>> matamoros$effectOrder = new ArrayDeque<>();
    @Unique
    private boolean matamoros$removingAllEffects;

    @Shadow
    private void detectEquipmentUpdates() {}

    @Override
    public boolean matamoros$isRemovingAllEffects() {
        return this.matamoros$removingAllEffects;
    }

    @Inject(method = "handleEquipmentChanges", at = @At("TAIL"))
    private void matamoros$handleEquipmentChanges(Map<EquipmentSlot, ItemStack> changes, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide()) {
            return;
        }
        for (EquipmentSlot slot : changes.keySet()) {
            if (slot.isArmor()) {
                ArmorDecayHandler.updateArmorDecay(entity);
                ArmorResistanceHandler.updateResistance(entity);
                break;
            }
        }
    }

    @Inject(method = "doHurtEquipment", at = @At("TAIL"))
    private void matamoros$doHurtEquipment(DamageSource source, float damage, EquipmentSlot[] slots, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide()) {
            return;
        }
        ArmorDecayHandler.updateArmorDecay(entity);
        ArmorResistanceHandler.updateResistance(entity);
    }

    @Inject(method = "onEquippedItemBroken", at = @At("TAIL"))
    private void matamoros$onEquippedItemBroken(Item item, EquipmentSlot slot, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level().isClientSide() || !slot.isArmor()) {
            return;
        }
        this.detectEquipmentUpdates();
        ArmorDecayHandler.updateArmorDecay(entity);
        ArmorResistanceHandler.updateResistance(entity);
    }

    @Inject(method = "dropFromLootTable", at = @At("HEAD"), cancellable = true)
    private void matamoros$dropFromLootTable(DamageSource damageSource, boolean hitByPlayer, CallbackInfo ci) {
        if ((Object) this instanceof Animal animal && AnimalHealthHandler.isIll(animal)) {
            ci.cancel();
        }
    }

    @Inject(method = "onEffectAdded", at = @At("TAIL"))
    private void matamoros$onEffectAdded(MobEffectInstance effect, Entity entity, CallbackInfo ci) {
        if (matamoros$isMilkIgnored(effect)) {
            return;
        }
        this.matamoros$effectOrder.addLast(effect.getEffect());
    }

    @Inject(method = "onEffectUpdated", at = @At("TAIL"))
    private void matamoros$onEffectUpdated(MobEffectInstance effect, boolean bl, Entity entity, CallbackInfo ci) {
        this.matamoros$effectOrder.remove(effect.getEffect());
        if (matamoros$isMilkIgnored(effect)) {
            return;
        }
        this.matamoros$effectOrder.addLast(effect.getEffect());
    }

    @Inject(method = "onEffectRemoved", at = @At("TAIL"))
    private void matamoros$onEffectRemoved(MobEffectInstance effect, CallbackInfo ci) {
        this.matamoros$effectOrder.remove(effect.getEffect());
    }

    @Inject(method = "removeAllEffects", at = @At("HEAD"))
    private void matamoros$removeAllEffects$head(CallbackInfoReturnable<Boolean> cir) {
        this.matamoros$removingAllEffects = true;
    }

    @Inject(method = "removeAllEffects", at = @At("RETURN"))
    private void matamoros$removeAllEffects$return(CallbackInfoReturnable<Boolean> cir) {
        this.matamoros$removingAllEffects = false;
        ArmorResistanceHandler.updateResistance((LivingEntity) (Object) this);
        if ((Object) this instanceof ServerPlayer player) {
            PlayerEnvironmentHandler.updateRainExposure(player);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (this.matamoros$effectOrder.isEmpty()) {
            return;
        }
        ListTag list = new ListTag();
        for (Holder<MobEffect> holder : this.matamoros$effectOrder) {
            ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(holder.value());
            if (id != null) {
                list.add(StringTag.valueOf(id.toString()));
            }
        }
        tag.put("matamoros:effect_order", list);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$effectOrder.clear();
        if (!tag.contains("matamoros:effect_order", Tag.TAG_LIST)) {
            return;
        }
        ListTag list = tag.getList("matamoros:effect_order", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null) {
                BuiltInRegistries.MOB_EFFECT.getHolder(id).ifPresent(this.matamoros$effectOrder::addLast);
            }
        }
    }

    @Override @Nullable
    public Holder<MobEffect> matamoros$getLastEffect() {
        LivingEntity entity = (LivingEntity) (Object) this;
        while (!this.matamoros$effectOrder.isEmpty()) {
            Holder<MobEffect> last = this.matamoros$effectOrder.peekLast();
            if (last != null && entity.hasEffect(last)) {
                return last;
            }
            this.matamoros$effectOrder.pollLast();
        }
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (matamoros$isMilkIgnored(instance)) {
                continue;
            }
            return instance.getEffect();
        }
        return null;
    }

    @Inject(method = "isInvulnerableTo", at = @At("HEAD"), cancellable = true)
    private void matamoros$isInvulnerableTo(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (MobDamageHelper.isInvulnerableTo((LivingEntity) (Object) this, source)) {
            cir.setReturnValue(true);
        }
    }

    @WrapOperation(method = "getExperienceReward", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getBaseExperienceReward()I"))
    private int matamoros$getExperienceReward(LivingEntity instance, Operation<Integer> original) {
        return MobExperienceHandler.getExperienceReward(instance, original.call(instance));
    }

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void matamoros$onEat(Level level, ItemStack itemStack, FoodProperties foodProperties, CallbackInfoReturnable<ItemStack> cir) {
        if (!((Object) this instanceof ServerPlayer player) || level.isClientSide()) {
            return;
        }
        PlayerNutritionHandler.onEat(player, itemStack);
    }
    
    @Unique
    private boolean matamoros$isMilkIgnored(MobEffectInstance instance) {
        if (instance.isInfiniteDuration()) {
            return true;
        }
        return (Object) this instanceof ServerPlayer player && instance.is(MobEffects.SATURATION) && PlayerSaturationHandler.isInitialSaturationActive(player);
    }
}
