package com.moros.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.config.ModConfig;
import com.moros.equipment.combat.ExperienceDamageHandler;
import com.moros.equipment.durability.ArmorDecayHandler;
import com.moros.equipment.reach.PlayerReachHandler;
import com.moros.mining.requirement.ToolRequirementHandler;
import com.moros.mining.speed.MiningSpeedHandler;
import com.moros.player.attribute.PlayerAttributeHandler;
import com.moros.player.death.PlayerDeathAccess;
import com.moros.player.death.PlayerDeathHandler;
import com.moros.player.nutrition.PlayerNutritionAccess;
import com.moros.player.nutrition.PlayerNutritionHandler;
import com.moros.player.survival.PlayerFirstJoinAccess;
import com.moros.player.survival.PlayerRegenAccess;
import com.moros.player.survival.PlayerRegenHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements PlayerRegenAccess, PlayerFirstJoinAccess, PlayerDeathAccess, PlayerNutritionAccess {
    @Unique
    private int matamoros$lastExperienceLevel = -1;

    @Unique
    private int matamoros$naturalRegenTimer = 0;

    @Unique
    private boolean matamoros$hasJoinedBefore = false;

    @Unique
    private boolean matamoros$hasDiedBefore = false;

    @Unique
    private int matamoros$saturationTargetPlayTime = -1;

    @Unique
    private int matamoros$phytonutrients = PlayerNutritionHandler.DEFAULT_PHYTONUTRIENT_TICKS;

    @Unique
    private int matamoros$sugar = PlayerNutritionHandler.DEFAULT_SUGAR_TICKS;

    @Override
    public int matamoros$getNaturalRegenTimer() {
        return this.matamoros$naturalRegenTimer;
    }

    @Override
    public void matamoros$setNaturalRegenTimer(int timer) {
        this.matamoros$naturalRegenTimer = timer;
    }

    @Override
    public boolean matamoros$hasJoinedBefore() {
        return this.matamoros$hasJoinedBefore;
    }

    @Override
    public void matamoros$setJoinedBefore(boolean joined) {
        this.matamoros$hasJoinedBefore = joined;
    }

    @Override
    public boolean matamoros$hasDiedBefore() {
        return this.matamoros$hasDiedBefore;
    }

    @Override
    public void matamoros$setDiedBefore(boolean died) {
        this.matamoros$hasDiedBefore = died;
    }

    @Override
    public int matamoros$getSaturationTargetPlayTime() {
        return this.matamoros$saturationTargetPlayTime;
    }

    @Override
    public void matamoros$setSaturationTargetPlayTime(int playTime) {
        this.matamoros$saturationTargetPlayTime = playTime;
    }

    @Override
    public int matamoros$getPhytonutrients() {
        return this.matamoros$phytonutrients;
    }

    @Override
    public void matamoros$setPhytonutrients(int phytonutrients) {
        this.matamoros$phytonutrients = phytonutrients;
    }

    @Override
    public int matamoros$getSugar() {
        return this.matamoros$sugar;
    }

    @Override
    public void matamoros$setSugar(int sugar) {
        this.matamoros$sugar = sugar;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("matamoros:natural_regen_timer", this.matamoros$naturalRegenTimer);
        tag.putBoolean("matamoros:has_joined_before", this.matamoros$hasJoinedBefore);
        tag.putBoolean("matamoros:has_died_before", this.matamoros$hasDiedBefore);
        tag.putInt("matamoros:saturation_target_play_time", this.matamoros$saturationTargetPlayTime);
        tag.putInt("matamoros:phytonutrients", this.matamoros$phytonutrients);
        tag.putInt("matamoros:sugar", this.matamoros$sugar);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("matamoros:natural_regen_timer", Tag.TAG_INT)) {
            this.matamoros$naturalRegenTimer = tag.getInt("matamoros:natural_regen_timer");
        }
        if (tag.contains("matamoros:has_joined_before", Tag.TAG_BYTE)) {
            this.matamoros$hasJoinedBefore = tag.getBoolean("matamoros:has_joined_before");
        }
        if (tag.contains("matamoros:has_died_before", Tag.TAG_BYTE)) {
            this.matamoros$hasDiedBefore = tag.getBoolean("matamoros:has_died_before");
        }
        if (tag.contains("matamoros:saturation_target_play_time", Tag.TAG_INT)) {
            this.matamoros$saturationTargetPlayTime = tag.getInt("matamoros:saturation_target_play_time");
        }
        if (tag.contains("matamoros:phytonutrients", Tag.TAG_INT)) {
            this.matamoros$phytonutrients = tag.getInt("matamoros:phytonutrients");
        }
        if (tag.contains("matamoros:sugar", Tag.TAG_INT)) {
            this.matamoros$sugar = tag.getInt("matamoros:sugar");
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void matamoros$tick(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide()) {
            if (player.experienceLevel != this.matamoros$lastExperienceLevel) {
                this.matamoros$lastExperienceLevel = player.experienceLevel;
                PlayerAttributeHandler.updateMaxFood(player);
            }
            return;
        }
        if (player.experienceLevel != this.matamoros$lastExperienceLevel) {
            this.matamoros$lastExperienceLevel = player.experienceLevel;
            PlayerAttributeHandler.updateMaxFood(player);
            PlayerAttributeHandler.updateMaxHealth(player);
        }
        this.matamoros$naturalRegenTimer = PlayerRegenHandler.tick(player, this.matamoros$naturalRegenTimer);
    }

    @Inject(method = "entityInteractionRange", at = @At("HEAD"), cancellable = true)
    private void matamoros$getEntityInteractionRange(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(PlayerReachHandler.getEntityInteractionRange((Player) (Object) this));
    }

    @Inject(method = "blockInteractionRange", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBlockInteractionRange(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(PlayerReachHandler.getBlockInteractionRange((Player) (Object) this));
    }
    
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void matamoros$getDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(MiningSpeedHandler.calculateSpeed((Player) (Object) this, state, cir.getReturnValue()));
    }

    @Inject(method = "hasCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void matamoros$hasCorrectToolForDrops(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;
        if (!ToolRequirementHandler.canHarvest(player.getMainHandItem(), state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hurtArmor", at = @At("HEAD"), cancellable = true)
    private void matamoros$hurtArmor(DamageSource damageSource, float damageAmount, CallbackInfo ci) {
        ArmorDecayHandler.hurtArmor((Player) (Object) this, damageSource, damageAmount);
        ci.cancel();
    }

    @ModifyVariable(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getWeaponItem()Lnet/minecraft/world/item/ItemStack;"), ordinal = 0)
    private float matamoros$attack(float damage) {
        return ExperienceDamageHandler.applyDamageBonus((Player) (Object) this, damage);
    }

    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float matamoros$causeFoodExhaustion(float exhaustion) {
        return exhaustion * ModConfig.get().player.hunger.exhaustionMultiplier;
    }

    @WrapOperation(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"))
    private boolean matamoros$dropEquipment(GameRules rules, GameRules.Key<GameRules.BooleanValue> key, Operation<Boolean> original) {
        if ((Object) this instanceof ServerPlayer player && PlayerDeathHandler.shouldKeepInventory(player)) {
            return true;
        }
        return original.call(rules, key);
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void matamoros$getBaseExperienceReward(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ServerPlayer player && PlayerDeathHandler.shouldKeepInventory(player)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void matamoros$canEat(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    @WrapOperation(method = "giveExperiencePoints", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;increaseScore(I)V"))
    private void matamoros$giveExperiencePoints$ignoreNegativeScore(Player player, int points, Operation<Void> original) {
        if (points > 0) {
            original.call(player, points);
        }
    }
}
