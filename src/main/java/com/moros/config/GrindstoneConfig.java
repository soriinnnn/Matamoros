package com.moros.config;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GrindstoneConfig {
    public Disenchant disenchant = new Disenchant();
    public Materials materials = new Materials();

    public static class Disenchant {
        public int level1 = 25;
        public int level2 = 50;
        public int level3 = 125;
        public int level4 = 250;
        public int level5 = 350;
        public int uniqueEnchantment = 175;
    }

    public static class Materials {
        public int redstone = 5;
        public int quartz = 10;
        public int lapis = 25;
        public int amethyst = 35;
        public int emerald = 50;
        public int diamond = 100;
        
        public int getMaterialXp(ItemStack stack) {
            if (stack.is(Items.REDSTONE)) {
                return this.redstone;
            }
            if (stack.is(Items.QUARTZ)) {
                return this.quartz;
            }
            if (stack.is(Items.LAPIS_LAZULI)) {
                return this.lapis;
            }
            if (stack.is(Items.AMETHYST_SHARD)) {
                return this.amethyst;
            }
            if (stack.is(Items.EMERALD)) {
                return this.emerald;
            }
            if (stack.is(Items.DIAMOND)) {
                return this.diamond;
            }
            return 0;
        }
    }
}
