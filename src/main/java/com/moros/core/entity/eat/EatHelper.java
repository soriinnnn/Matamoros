package com.moros.core.entity.eat;

import com.moros.feature.animal.fear.FearHandler;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public final class EatHelper {
    private EatHelper() {}

    private static final Map<EntityType<?>, Set<EdibleBlock>> ENTITY_FOOD = Map.of(
        EntityType.COW, EnumSet.of(EdibleBlock.GRASS, EdibleBlock.SHORT_GRASS, EdibleBlock.TALL_GRASS, EdibleBlock.FERN, EdibleBlock.LARGE_FERN, EdibleBlock.SNOW_LAYER),
        EntityType.MOOSHROOM, EnumSet.of(EdibleBlock.GRASS, EdibleBlock.SHORT_GRASS, EdibleBlock.TALL_GRASS, EdibleBlock.FERN, EdibleBlock.LARGE_FERN, EdibleBlock.SNOW_LAYER, EdibleBlock.MYCELIUM, EdibleBlock.BROWN_MUSHROOM, EdibleBlock.RED_MUSHROOM),
        EntityType.GOAT, EnumSet.of(EdibleBlock.GRASS, EdibleBlock.SHORT_GRASS, EdibleBlock.TALL_GRASS, EdibleBlock.FERN, EdibleBlock.LARGE_FERN, EdibleBlock.DEAD_BUSH, EdibleBlock.SNOW_LAYER)
    );

    public static boolean canEat(Mob mob) {
        if (mob == null || !mob.isAlive() || mob.isRemoved()) {
            return false;
        }
        return !FearHandler.isAfraid(mob);
    }

    public static SoundEvent getEatSound(LivingEntity mob) {
        if (mob instanceof Goat) {
            return SoundEvents.GOAT_EAT;
        }
        if (mob instanceof MushroomCow) {
            return SoundEvents.MOOSHROOM_EAT;
        }
        return SoundEvents.GENERIC_EAT;
    }

    public static void applyEatEffects(Mob mob, SoundEvent sound, BlockPos pos) {
        if (mob == null || pos == null) {
            return;
        }
        Level level = mob.level();
        if (sound != null) {
            level.playSound(null, pos, sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        if (mob.getHealth() < mob.getMaxHealth()) {
            mob.heal(1.0F);
        }
    }

    public static boolean isEdibleFor(LivingEntity mob, Level level, BlockPos pos, BlockState state) {
        return getEdibleBlock(mob, level, pos, state) != null;
    }

    public static boolean isEdibleFor(LivingEntity mob, Level level, BlockPos pos) {
        return isEdibleFor(mob, level, pos, level.getBlockState(pos));
    }

    public static EdibleBlock getEdibleBlock(LivingEntity mob, Level level, BlockPos pos, BlockState state) {
        Set<EdibleBlock> foods = ENTITY_FOOD.get(mob.getType());
        if (foods == null) {
            return null;
        }
        for (EdibleBlock edible : foods) {
            if (edible.matches(level, pos, state)) {
                return edible;
            }
        }
        return null;
    }
}
