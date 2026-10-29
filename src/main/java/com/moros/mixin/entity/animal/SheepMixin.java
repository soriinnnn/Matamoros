package com.moros.mixin.entity.animal;

import com.moros.Matamoros;
import com.moros.core.config.ModConfig;
import com.moros.core.entity.GoalHelper;
import com.moros.core.entity.fear.FearAccess;
import com.moros.core.entity.fear.FearType;
import com.moros.core.entity.fear.behaviour.AnimalFearPlayerGoal;
import com.moros.core.entity.fear.sensor.AnimalThreatSensorGoal;
import com.moros.core.entity.milk.MilkHelper;
import com.moros.core.entity.milk.MilkTimerAccess;
import com.moros.core.entity.tame.TameHelper;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepMixin implements MilkTimerAccess, FearAccess {
    @Unique
    private static final ResourceLocation MATAMOROS$WOOL_ARMOR_ID = Matamoros.id("sheep_wool_armor");

    @Unique
    private long matamoros$milkTimer = 0L;

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void matamoros$createAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.setReturnValue(cir.getReturnValue().add(Attributes.MAX_HEALTH, ModConfig.get().animals.stats.sheepHealth));
    }

    @Unique
    private void matamoros$updateWoolArmor() {
        Sheep sheep = (Sheep) (Object) this;
        if (sheep.level().isClientSide()) {
            return;
        }
        AttributeInstance armor = sheep.getAttribute(Attributes.ARMOR);
        if (armor == null) {
            return;
        }
        armor.removeModifier(MATAMOROS$WOOL_ARMOR_ID);
        if (!sheep.isSheared() && ModConfig.get().animals.stats.sheepWoolArmor > 0.0D) {
            armor.addTransientModifier(new AttributeModifier(MATAMOROS$WOOL_ARMOR_ID, ModConfig.get().animals.stats.sheepWoolArmor, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void matamoros$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        this.matamoros$updateWoolArmor();
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Sheep mob = (Sheep) (Object) this;
        InteractionResult tameResult = TameHelper.tryTame(mob, player, hand);
        if (tameResult.consumesAction()) {
            cir.setReturnValue(tameResult);
            return;
        }
        InteractionResult milkResult = MilkHelper.tryMilk(mob, player, hand, ModConfig.get().animals.milk.sheepCooldownTicks);
        if (milkResult.consumesAction()) {
            cir.setReturnValue(milkResult);
        }
    }

    @Inject(method = "setSheared", at = @At("TAIL"))
    private void matamoros$setSheared(boolean sheared, CallbackInfo ci) {
        this.matamoros$updateWoolArmor();
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void matamoros$aiStep(CallbackInfo ci) {
        Sheep sheep = (Sheep) (Object) this;
        if (!sheep.level().isClientSide() && sheep.tickCount == 1) {
            this.matamoros$updateWoolArmor();
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$addAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        tag.putLong("MatamorosMilkReadyTime", this.matamoros$milkTimer);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(CompoundTag tag, CallbackInfo ci) {
        this.matamoros$milkTimer = tag.getLong("MatamorosMilkReadyTime");
        this.matamoros$updateWoolArmor();
    }

    @Override
    public long matamoros$getMilkTimer() {
        return this.matamoros$milkTimer;
    }

    @Override
    public void matamoros$setMilkTimer(long timer) {
        this.matamoros$milkTimer = timer;
    }

    @Override
    public Set<FearType> matamoros$getFears() {
        return PREY_FEARS;
    }

    @Override
    public float matamoros$getDetectionDistance() {
        return ModConfig.get().fear.sheep.detectionDistance;
    }

    @Override
    public float matamoros$getSneakDetectionDistance() {
        return ModConfig.get().fear.sheep.sneakDetectionDistance;
    }

    @Override
    public float matamoros$getFleeSpeedModifier() {
        return ModConfig.get().fear.sheep.fleeSpeedModifier;
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void matamoros$registerGoals(CallbackInfo ci) {
        Sheep mob = (Sheep) (Object) this;
        AnimalThreatSensorGoal sensor = new AnimalThreatSensorGoal(mob);
        GoalHelper.addGoal(mob, sensor, 0);
        GoalHelper.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 1);
        GoalHelper.changeGoalPriority(mob, PanicGoal.class, 1);
    }
}
