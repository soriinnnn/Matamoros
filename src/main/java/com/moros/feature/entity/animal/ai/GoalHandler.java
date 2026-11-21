package com.moros.feature.entity.animal.ai;

import com.moros.mixin.entity.MobAccessor;
import java.util.function.Predicate;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

public final class GoalHandler {
    public static void addGoal(PathfinderMob mob, Goal goal, int priority) {
        GoalSelector selector = ((MobAccessor) mob).matamoros$getGoalSelector();
        selector.addGoal(priority, goal);
    }

    public static void removeGoal(PathfinderMob mob, Predicate<Goal> filter) {
        GoalSelector selector = ((MobAccessor) mob).matamoros$getGoalSelector();
        selector.getAvailableGoals().stream()
            .map(WrappedGoal::getGoal)
            .filter(filter)
            .toList()
            .forEach(selector::removeGoal);
    }

    public static void changeGoalPriority(PathfinderMob mob, Predicate<Goal> filter, int priority) {
        GoalSelector selector = ((MobAccessor) mob).matamoros$getGoalSelector();
        selector.getAvailableGoals().stream()
            .map(WrappedGoal::getGoal)
            .filter(filter)
            .findFirst()
            .ifPresent(targetGoal -> {
                selector.removeGoal(targetGoal);
                selector.addGoal(priority, targetGoal);
            });
    }

    public static void changeGoalPriority(PathfinderMob mob, Class<? extends Goal> goalClass, int priority) {
        changeGoalPriority(mob, goalClass::isInstance, priority);
    }
}
