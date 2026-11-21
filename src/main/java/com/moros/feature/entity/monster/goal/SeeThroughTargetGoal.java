package com.moros.feature.entity.monster.goal;

import com.moros.foundation.tag.ModTags;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SeeThroughTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
    public SeeThroughTargetGoal(Mob mob, Class<T> targetType) {
        this(mob, targetType, null);
    }

    public SeeThroughTargetGoal(Mob mob, Class<T> targetType, @Nullable Predicate<LivingEntity> targetPredicate) {
        super(mob, targetType, 10, false, false, null);
        this.targetConditions = TargetingConditions.forCombat()
            .range(this.getFollowDistance())
            .ignoreLineOfSight()
            .selector(target -> canSeeTarget(mob, target) && (targetPredicate == null || targetPredicate.test(target)));
    }

    private static boolean canSeeTarget(Mob mob, LivingEntity target) {
        if (mob.getSensing().hasLineOfSight(target)) {
            return true;
        }
        return BlockGetter.traverseBlocks(
            mob.getEyePosition(),
            target.getEyePosition(),
            mob.level(),
            SeeThroughTargetGoal::checkBlockVisibility,
            level -> Boolean.TRUE
        );
    }

    @Nullable
    private static Boolean checkBlockVisibility(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return Boolean.FALSE;
        }
        BlockState state = level.getBlockState(pos);
        if (state.canOcclude() && !state.is(ModTags.Blocks.ZOMBIE_SEE_THROUGH)) {
            return Boolean.FALSE;
        }
        return null;
    }
}
