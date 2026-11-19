package com.moros.monster.goal;

import com.moros.core.tag.ModTags;
import com.moros.core.util.Timer;
import com.moros.monster.util.BlockTarget;
import com.moros.monster.util.MiningEntry;
import com.moros.monster.util.StepDirection;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

public class BreakBlockGoal extends Goal {
    private static final int BLOCK_MINING_PROGRESS_REQUIRED = 800;
    private static final int HAND_MINING_PROGRESS_PER_TICK = 2;
    private static final int TOOL_MINING_PROGRESS_PER_TICK = 4;
    private static final double MAX_MINING_DISTANCE_SQR = 25.0D;
    private static final int PATH_INTERVAL_TICKS = 20;
    private static final int ANIMATION_INTERVAL_TICKS = 20;
    
    private static final int BREAK_STAGES = 10;
    private static final int MAX_BREAK_STAGE = BREAK_STAGES - 1;

    public static final Map<BlockTarget, MiningEntry> MINING_PROGRESS = new ConcurrentHashMap<>();

    private final Mob mob;
    private final Timer pathTimer;
    private final Timer animationTimer;
    private BlockPos targetPos;
    private BlockState targetState;
    private BlockTarget targetKey;
    private int lastBreakStage;
    
    public BreakBlockGoal(Mob mob) {
        this.mob = mob;
        this.pathTimer = new Timer(PATH_INTERVAL_TICKS);
        this.animationTimer = new Timer(ANIMATION_INTERVAL_TICKS);
        this.lastBreakStage = -1;
    }

    @Override
    public boolean canUse() {
        if (!isGriefingAllowed(this.mob.level())) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || canAttackTarget(target) || hasValidPath()) {
            return false;
        }

        Level level = this.mob.level();
        int height = Math.max(1, Mth.ceil(this.mob.getBbHeight()));
        StepDirection horizontal = getHorizontalDirectionToward(this.mob, target);
        StepDirection vertical = getVerticalDirectionToward(this.mob, target);

        for (BlockPos candidate : getBreakCandidates(this.mob.blockPosition(), height, horizontal, vertical)) { 
            if (candidate.distToCenterSqr(this.mob.position()) > MAX_MINING_DISTANCE_SQR) {
                continue;
            }
            BlockState state = level.getBlockState(candidate);
            if (isBlockBreakable(level, candidate, state)) {
                this.targetPos = candidate;
                this.targetState = state;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        if (!isGriefingAllowed(this.mob.level())) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        if (target == null || canAttackTarget(target) || hasValidPath()) {
            return false;
        }
        if (this.pathTimer.updateTimer() && isTargetReachable(target)) {
            return false;
        }
        BlockState current = this.mob.level().getBlockState(this.targetPos);
        if (current.getBlock() != this.targetState.getBlock()) {
            return false;
        }
        return this.targetPos.distToCenterSqr(this.mob.position()) <= MAX_MINING_DISTANCE_SQR;
    }

    @Override
    public void start() {
        this.targetKey = new BlockTarget(this.mob.level().dimension(), this.targetPos);
        MINING_PROGRESS.putIfAbsent(this.targetKey, new MiningEntry(0, this.mob.level().getGameTime()));
    }

    @Override
    public void stop() {
        this.animationTimer.resetTimer();
        this.targetPos = null;
        this.targetState = null;
        this.targetKey = null;
        this.lastBreakStage = -1;
    }

    @Override
    public void tick() {
        Level level = this.mob.level();

        this.mob.getLookControl().setLookAt(this.mob.getTarget(), 30.0F, 30.0F);
        if (this.animationTimer.updateTimer()) {
            SoundType sound = this.targetState.getSoundType();
            level.playSound(null, this.targetPos, sound.getHitSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 4.0F, sound.getPitch() * 0.5F);
            this.mob.swing(InteractionHand.MAIN_HAND);
        }

        MiningEntry entry = MINING_PROGRESS.get(this.targetKey);
        if (entry == null) {
            return;
        }
        int progress = entry.progress() + getMiningProgress(this.mob, this.targetState);
        MINING_PROGRESS.put(this.targetKey, new MiningEntry(progress, level.getGameTime()));
        
        int stage = Math.min(MAX_BREAK_STAGE, progress * BREAK_STAGES / BLOCK_MINING_PROGRESS_REQUIRED);
        if (stage != this.lastBreakStage) {
            level.destroyBlockProgress(this.mob.getId(), this.targetPos, stage);
            this.lastBreakStage = stage;
        }

        if (progress >= BLOCK_MINING_PROGRESS_REQUIRED) {
            level.destroyBlock(this.targetPos, true, this.mob);
            level.destroyBlockProgress(this.mob.getId(), this.targetPos, -1);
            MINING_PROGRESS.remove(this.targetKey);
        }
    }

    private static boolean isGriefingAllowed(Level level) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return false;
        }
        Difficulty difficulty = level.getDifficulty();
        return difficulty == Difficulty.NORMAL || difficulty == Difficulty.HARD;
    }

    private boolean canAttackTarget(LivingEntity target) {
        return this.mob.isWithinMeleeAttackRange(target) && this.mob.getSensing().hasLineOfSight(target);
    }
    
    private boolean hasValidPath() {
        Path path = this.mob.getNavigation().getPath();
        return path != null && (!path.isDone() || path.canReach());
    }
    
    private boolean isTargetReachable(LivingEntity target) {
        Path path = this.mob.getNavigation().createPath(target, 1);
        return path != null && path.canReach();
    }

    private static boolean isBlockBreakable(Level level, BlockPos pos, BlockState state) {
        if (!hasCollision(level, pos)) {
            return false;
        }
        if (state.getDestroySpeed(level, pos) < 0.0F) {
            return false;
        }
        return !state.is(ModTags.Blocks.MOB_UNBREAKABLE_BLOCKS);
    }

    private static boolean hasCollision(Level level, BlockPos pos) {
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static int getMiningProgress(Mob mob, BlockState state) {
        return mob.getMainHandItem().isCorrectToolForDrops(state) ? TOOL_MINING_PROGRESS_PER_TICK : HAND_MINING_PROGRESS_PER_TICK;
    }
    
    private static StepDirection getHorizontalDirectionToward(Mob mob, LivingEntity target) {
        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        if (dx * dx + dz * dz < 0.25D) {
            return StepDirection.NONE;
        }
        return StepDirection.from(Direction.getNearest(dx, 0.0D, dz));
    }

    private static StepDirection getVerticalDirectionToward(Mob mob, LivingEntity target) {
        double dy = target.getY() - mob.getY();
        if (dy > 1.0D) {
            return StepDirection.UP;
        }
        if (dy < -1.0D) {
            return StepDirection.DOWN;
        }
        return StepDirection.NONE;
    }
    
    private static List<BlockPos> getBreakCandidates(BlockPos origin, int height, StepDirection horizontal, StepDirection vertical) {
        Direction dir = horizontal.toDirection();
        if (dir == null) {
            return switch (vertical) {
                case UP -> List.of(origin.above(height));
                case DOWN -> List.of(origin.below());
                default -> List.of();
            };
        }
        
        BlockPos front = origin.relative(dir);
        int start = (vertical == StepDirection.UP) ? height : height - 1;
        int end = switch (vertical) {
            case UP -> 1;
            case DOWN -> -1;
            default -> 0;
        };

        List<BlockPos> candidates = new ArrayList<>();
        for (int i = start; i >= end; i--) {
            candidates.add(front.above(i));
        }
        if (vertical == StepDirection.UP) {
            candidates.add(origin.above(height));
        }
        return candidates;
    }
}
