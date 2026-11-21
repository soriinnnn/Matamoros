package com.moros.feature.entity.monster.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record BlockTarget(ResourceKey<Level> dimension, BlockPos pos) {}