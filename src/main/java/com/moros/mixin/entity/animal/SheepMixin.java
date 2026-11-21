package com.moros.mixin.entity.animal;

import com.moros.Matamoros;
import com.moros.config.ModConfig;
import com.moros.feature.entity.animal.ai.GoalHandler;
import com.moros.feature.entity.animal.ai.goal.AnimalBreedGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFearPlayerGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalFollowParentGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalLookAtGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalPanicGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomLookAroundGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalRandomStrollGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalSwimGoal;
import com.moros.feature.entity.animal.ai.goal.AnimalTemptGoal;
import com.moros.feature.entity.animal.ai.goal.sensor.AnimalPanicSensorGoal;
import com.moros.feature.entity.animal.fear.ThreatSensorGoal;
import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.feature.entity.animal.health.AnimalHealthHandler;
import com.moros.feature.farming.milk.milking.MilkingHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Sheep.class)
public abstract class SheepMixin {
    @Shadow
    private EatBlockGoal eatBlockGoal;

    @Unique
    private static final ResourceLocation MATAMOROS$WOOL_ARMOR_ID = Matamoros.id("sheep_wool_armor");

    @Inject(method = "registerGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$registerGoals(CallbackInfo ci) {
        Sheep mob = (Sheep) (Object) this;

        ThreatSensorGoal sensor = new ThreatSensorGoal(mob);
        GoalHandler.addGoal(mob, sensor, 0);
        GoalHandler.addGoal(mob, new AnimalPanicSensorGoal(mob), 0);

        GoalHandler.addGoal(mob, new AnimalSwimGoal(mob), 1);
        GoalHandler.addGoal(mob, new AnimalFearPlayerGoal(mob, sensor), 2);
        GoalHandler.addGoal(mob, new AnimalPanicGoal(mob, FearHandler.getFleeSpeed(mob)), 3);
        GoalHandler.addGoal(mob, new AnimalBreedGoal(mob, 1.0D), 4);
        GoalHandler.addGoal(mob, new AnimalTemptGoal(mob, 1.1D, stack -> stack.is(ItemTags.SHEEP_FOOD)), 5);
        GoalHandler.addGoal(mob, new AnimalFollowParentGoal(mob, 1.1D), 6);
        this.eatBlockGoal = new EatBlockGoal(mob);
        GoalHandler.addGoal(mob, this.eatBlockGoal, 7);
        GoalHandler.addGoal(mob, new AnimalRandomStrollGoal(mob, 1.0D), 8);
        GoalHandler.addGoal(mob, new AnimalLookAtGoal(mob, Player.class, 6.0F), 9);
        GoalHandler.addGoal(mob, new AnimalRandomLookAroundGoal(mob), 10);

        ci.cancel();
    }

    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void matamoros$mobInteract(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        Sheep mob = (Sheep) (Object) this;
        InteractionResult milkResult = MilkingHandler.tryMilk(mob, player, hand, ModConfig.get().animals.milk.sheepCooldownTicks);
        if (milkResult.consumesAction()) {
            cir.setReturnValue(milkResult);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void matamoros$readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag, CallbackInfo ci) {
        this.updateWoolArmor();
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void matamoros$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        this.updateWoolArmor();
    }

    @Inject(method = "readyForShearing", at = @At("HEAD"), cancellable = true)
    private void matamoros$readyForShearing(CallbackInfoReturnable<Boolean> cir) {
        if (AnimalHealthHandler.isIll((Sheep) (Object) this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setSheared", at = @At("TAIL"))
    private void matamoros$setSheared(boolean sheared, CallbackInfo ci) {
        this.updateWoolArmor();
    }

    @Unique
    private void updateWoolArmor() {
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
}
