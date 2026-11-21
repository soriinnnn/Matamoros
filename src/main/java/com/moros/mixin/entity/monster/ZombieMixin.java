package com.moros.mixin.entity.monster;

import com.moros.feature.entity.monster.goal.BreakBlockGoal;
import com.moros.feature.entity.monster.goal.LookAtTargetGoal;
import com.moros.feature.entity.monster.goal.SeeThroughTargetGoal;
import com.moros.feature.entity.monster.goal.TargetAwareLookAtPlayerGoal;
import com.moros.feature.entity.monster.goal.TargetAwareRandomLookAroundGoal;
import com.moros.feature.entity.monster.goal.TargetAwareRandomStrollGoal;
import com.moros.feature.entity.monster.util.ZombieBehaviorHandler;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Zombie.class)
public abstract class ZombieMixin extends Monster {
    @Unique
    private static final int DROWNED_AIR_DRAIN_TICKS = 90;
    @Unique
    private static final int MIN_AIR_SUPPLY = -19;
    @Unique
    private static final int PICKUP_REACH_XZ = 3;
    @Unique
    private static final float DEFAULT_MEAT_HEAL = 2.0F;

    protected ZombieMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "addBehaviourGoals", at = @At("HEAD"), cancellable = true)
    private void matamoros$addBehaviourGoals(CallbackInfo ci) {
        Zombie zombie = (Zombie) (Object) this;
        if (!ZombieBehaviorHandler.isEnhancedZombie(zombie)) {
            return;
        }
        this.goalSelector.removeAllGoals(goal -> goal instanceof RandomLookAroundGoal || goal instanceof LookAtPlayerGoal);
        this.goalSelector.addGoal(1, new LookAtTargetGoal(zombie));
        this.goalSelector.addGoal(1, new BreakBlockGoal(zombie));
        this.goalSelector.addGoal(2, new ZombieAttackGoal(zombie, 1.0, false));
        this.goalSelector.addGoal(6, new MoveThroughVillageGoal(zombie, 1.0, true, 4, zombie::canBreakDoors));
        this.goalSelector.addGoal(7, new TargetAwareRandomStrollGoal(zombie, 1.0));
        this.goalSelector.addGoal(8, new TargetAwareLookAtPlayerGoal(zombie, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new TargetAwareRandomLookAroundGoal(zombie));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(zombie).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new SeeThroughTargetGoal<>(zombie, Player.class));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(zombie, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(zombie, IronGolem.class, true));
        this.targetSelector.addGoal(4, new SeeThroughTargetGoal<>(zombie, Animal.class, target -> !(target instanceof Cat)));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(zombie, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
        ci.cancel();
    }

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void matamoros$finalizeSpawn$enableLootPickup(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        Zombie zombie = (Zombie) (Object) this;
        if (ZombieBehaviorHandler.isEnhancedZombie(zombie)) {
            zombie.setCanPickUpLoot(true);
        }
    }

    @Inject(method = "wantsToPickUp", at = @At("HEAD"), cancellable = true)
    private void matamoros$wantsToPickUp$meat(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Zombie zombie = (Zombie) (Object) this;
        if (ZombieBehaviorHandler.isEnhancedZombie(zombie) && stack.is(ItemTags.MEAT)) {
            cir.setReturnValue(true);
        }
    }

    @Override @NotNull
    protected Vec3i getPickupReach() {
        Vec3i base = super.getPickupReach();
        if (ZombieBehaviorHandler.isEnhancedZombie((Zombie) (Object) this)) {
            return base.offset(PICKUP_REACH_XZ, 0, PICKUP_REACH_XZ);
        }
        return base;
    }

    @Override
    protected void pickUpItem(ItemEntity itemEntity) {
        Zombie zombie = (Zombie) (Object) this;
        ItemStack stack = itemEntity.getItem();
        if (!ZombieBehaviorHandler.isEnhancedZombie(zombie) || !stack.is(ItemTags.MEAT)) {
            super.pickUpItem(itemEntity);
            return;
        }
        
        int count = stack.getCount();
        FoodProperties food = stack.get(DataComponents.FOOD);
        float healPerItem = food != null ? food.nutrition() : DEFAULT_MEAT_HEAL;
        
        zombie.heal(healPerItem * count);
        zombie.take(itemEntity, count);
        itemEntity.discard();
        zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.GENERIC_EAT, zombie.getSoundSource(), 1.0F, 1.0F);
    }

    @Inject(method = "doHurtTarget", at = @At("RETURN"))
    private void matamoros$doHurtTarget$drainAir(Entity target, CallbackInfoReturnable<Boolean> cir) {
        Zombie zombie = (Zombie) (Object) this;
        if (!(target instanceof Player player) || zombie.getType() != EntityType.DROWNED || !cir.getReturnValue()) {
            return;
        }
        if (player.isCreative() || !player.isEyeInFluid(FluidTags.WATER) || MobEffectUtil.hasWaterBreathing(player)) {
            return;
        }
        player.setAirSupply(Math.clamp(player.getAirSupply() - DROWNED_AIR_DRAIN_TICKS, MIN_AIR_SUPPLY, player.getMaxAirSupply()));
    }
}
