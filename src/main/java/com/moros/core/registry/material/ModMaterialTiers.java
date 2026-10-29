package com.moros.core.registry.material;

import com.moros.Matamoros;
import com.moros.core.registry.item.ModItems;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public final class ModMaterialTiers {
    private ModMaterialTiers() {}
    
    // {durability, mining_speed, ad_bonus, enchantability}
    // wood = {59, 2.0F, 0.0F, 15}
    // stone = {131, 4.0F, 1.0F, 5}
    // copper = {190, 5.0F, 1.0F, 13}
    // iron = {250, 6.0F, 2.0F, 14}
    // gold = {32, 12.0F, 0.0F, 22}
    // diamond = {1561, 8.0F, 3.0F, 10}
    // netherite = {2031, 9.0F, 4.0F, 15}
    
    // Some attributes are overriden at the initialization of the mod
    public static final Tier FLINT = new MaterialTier(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 59, 2.0F, 0.0F, 15, () -> Ingredient.of(Items.FLINT));
    public static final Tier COPPER = new MaterialTier(BlockTags.INCORRECT_FOR_STONE_TOOL, 190, 5.0F, 1.0F, 13, () -> Ingredient.of(Items.COPPER_INGOT));
    public static final Tier SILVER = new MaterialTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 250, 6.0F, 2.0F, 14, () -> Ingredient.of(ModItems.SILVER_INGOT));
    public static final Tier MITHRIL = new MaterialTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0F, 3.0F, 10, () -> Ingredient.of(ModItems.MITHRIL_INGOT));
    public static final Tier ADAMANTIUM = new MaterialTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0F, 4.0F, 15, () -> Ingredient.of(ModItems.ADAMANTIUM_INGOT));

    private record MaterialTier(TagKey<Block> incorrectBlocksForDrops, int uses, float speed, float attackDamageBonus, int enchantmentValue, Supplier<Ingredient> repairIngredient) implements Tier {
        @Override
        public int getUses() {
            return this.uses;
        }

        @Override
        public float getSpeed() {
            return this.speed;
        }

        @Override
        public float getAttackDamageBonus() {
            return this.attackDamageBonus;
        }

        @Override @NotNull
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return this.incorrectBlocksForDrops;
        }

        @Override
        public int getEnchantmentValue() {
            return this.enchantmentValue;
        }

        @Override @NotNull
        public Ingredient getRepairIngredient() {
            return this.repairIngredient.get();
        }
    }

    public static void initialize() {
        Matamoros.LOGGER.info("Registered material tiers");
    }
}
