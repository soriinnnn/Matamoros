package com.moros.feature.entity.animal.diet;

import com.moros.feature.entity.animal.fear.FearHandler;
import com.moros.foundation.tag.ModTags;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;

public final class EatHandler {
    private static final Map<EntityType<?>, TagKey<Block>> FOOD_TAGS = Map.of(
        EntityType.COW, ModTags.Blocks.COW_FOOD,
        EntityType.MOOSHROOM, ModTags.Blocks.MOOSHROOM_FOOD,
        EntityType.GOAT, ModTags.Blocks.GOAT_FOOD
    );

    private EatHandler() {}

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
        mob.gameEvent(GameEvent.EAT);
    }

    public static boolean isEdibleFor(LivingEntity mob, Level level, BlockPos pos) {
        return isEdibleFor(mob, level, pos, level.getBlockState(pos));
    }

    public static boolean isEdibleFor(LivingEntity mob, Level level, BlockPos pos, BlockState state) {
        TagKey<Block> foodTag = FOOD_TAGS.getOrDefault(mob.getType(), ModTags.Blocks.COW_FOOD);
        if (state.is(Blocks.SNOW) && state.getValue(SnowLayerBlock.LAYERS) <= 2) {
            BlockState belowState = level.getBlockState(pos.below());
            return belowState.is(Blocks.GRASS_BLOCK);
        }
        return state.is(foodTag);
    }

    public static void consumeBlock(Level level, BlockPos pos, BlockState state) {
        if (state.is(Blocks.SNOW)) {
            level.destroyBlock(pos, false);
            return;
        }
        if (state.is(ModTags.Blocks.GRAZING_TURF)) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
            return;
        }
        if (state.getBlock() instanceof DoublePlantBlock) {
            consumeDoublePlant(level, pos, state);
            return;
        }
        level.destroyBlock(pos, false);
    }

    private static void consumeDoublePlant(Level level, BlockPos pos, BlockState state) {
        BlockPos lower = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockPos upper = lower.above();

        if (!level.getBlockState(lower).is(state.getBlock())) {
            level.destroyBlock(pos, false);
            return;
        }

        level.setBlock(upper, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        level.setBlock(lower, Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
        level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
    }
}
