package com.moros.feature.entity.monster.util;

import net.minecraft.core.Direction;

public enum StepDirection {
    NONE,
    NORTH,
    SOUTH,
    EAST,
    WEST,
    UP,
    DOWN;

    public static StepDirection from(Direction direction) {
        if (direction == null) {
            return NONE;
        }
        return switch (direction) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    public Direction toDirection() {
        return switch (this) {
            case NONE -> null;
            case NORTH -> Direction.NORTH;
            case SOUTH -> Direction.SOUTH;
            case EAST -> Direction.EAST;
            case WEST -> Direction.WEST;
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
        };
    }
}