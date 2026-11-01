package com.moros.mixin.entity.ai;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PathNavigation.class)
public interface PathNavigationAccessor {
    @Invoker("createPath")
    Path matamoros$createPath(Set<BlockPos> targets, int range, boolean isTargetEntity, int accuracy, float maxDistance);
}
