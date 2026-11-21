package com.moros.feature.equipment.tool.requirement;

public enum HarvestLevel {
    HAND(0),
    FLINT(1),
    COPPER(2),
    IRON(3),
    MITHRIL(4),
    ADAMANTIUM(5);

    private final int level;

    HarvestLevel(int level) {
        this.level = level;
    }

    public int getLevel() {
        return this.level;
    }

    public boolean canHarvest(HarvestLevel required) {
        return this.level >= required.level;
    }
}
