package com.moros.animal.health;

import com.moros.animal.diet.EatHandler;
import com.moros.core.tag.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public final class EnvironmentScanner {
    private EnvironmentScanner() {}

    public static boolean hasAccessibleWater(Animal animal, int radius) {
        Level level = animal.level();
        BlockPos center = animal.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -2; y <= 2; y++) {
                    cursor.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (level.getFluidState(cursor).is(Fluids.WATER)) {
                        BlockPos above = cursor.above();
                        if (level.getBlockState(above).getCollisionShape(level, above).isEmpty()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean hasAccessibleFood(Animal animal, int radius) {
        Level level = animal.level();
        BlockPos center = animal.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -2; y <= 2; y++) {
                    cursor.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (EatHandler.isEdibleFor(animal, level, cursor)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isStandingOnTurf(Animal animal) {
        Level level = animal.level();
        BlockPos below = animal.blockPosition().below();
        BlockState state = level.getBlockState(below);
        return state.is(ModTags.Blocks.GRAZING_TURF) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.MYCELIUM);
    }
}
