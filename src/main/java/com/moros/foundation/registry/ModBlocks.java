package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.farming.crop.block.BlueBerryBushBlock;
import com.moros.feature.farming.crop.block.CabbageBlock;
import com.moros.feature.farming.crop.block.OnionBlock;
import com.moros.feature.farming.crop.block.RiceBlock;
import com.moros.feature.farming.crop.block.TomatoBlock;
import com.moros.feature.workstation.anvil.block.AdamantiumAnvilBlock;
import com.moros.feature.workstation.anvil.block.MithrilAnvilBlock;
import com.moros.feature.workstation.crafting.block.TieredCraftingTableBlock;
import com.moros.feature.workstation.crafting.tier.CraftingTier;
import com.moros.feature.workstation.enchanting.block.TieredEnchantingTableBlock;
import com.moros.feature.workstation.enchanting.tier.EnchantingTier;
import com.moros.feature.workstation.furnace.block.TieredFurnaceBlock;
import com.moros.feature.workstation.furnace.tier.FurnaceTier;
import com.moros.feature.farming.milk.block.MilkCauldronBlock;
import com.moros.feature.farming.milk.block.MilkCauldronInteractions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    private ModBlocks() {}

    public static final Block SILVER_ORE = registerBlock("silver_ore", MapColor.STONE, SoundType.STONE, 3.0F, 3.0F);
    public static final Block MITHRIL_ORE = registerBlock("mithril_ore", MapColor.STONE, SoundType.STONE, 4.0F, 1200.0F);
    public static final Block ADAMANTIUM_ORE = registerBlock("adamantium_ore", MapColor.STONE, SoundType.STONE, 5.0F, 1200.0F);

    public static final Block DEEPSLATE_SILVER_ORE = registerBlock("deepslate_silver_ore", MapColor.DEEPSLATE, SoundType.DEEPSLATE, 4.5F, 3.0F);
    public static final Block DEEPSLATE_MITHRIL_ORE = registerBlock("deepslate_mithril_ore", MapColor.DEEPSLATE, SoundType.DEEPSLATE, 5.5F, 1200.0F);
    public static final Block DEEPSLATE_ADAMANTIUM_ORE = registerBlock("deepslate_adamantium_ore", MapColor.DEEPSLATE, SoundType.DEEPSLATE, 6.5F, 1200.0F);
    
    public static final Block RAW_SILVER_BLOCK = registerBlock("raw_silver_block", MapColor.COLOR_LIGHT_GRAY, SoundType.STONE, 5.0F, 6.0F);
    public static final Block RAW_MITHRIL_BLOCK = registerBlock("raw_mithril_block", MapColor.COLOR_LIGHT_BLUE, SoundType.STONE, 5.0F, 1200.0F);
    public static final Block RAW_ADAMANTIUM_BLOCK = registerBlock("raw_adamantium_block", MapColor.COLOR_RED, SoundType.STONE, 5.0F, 1200.0F);

    public static final Block SILVER_BLOCK = registerBlock("silver_block", MapColor.COLOR_LIGHT_GRAY, SoundType.METAL, 5.0F, 6.0F);
    public static final Block ANCIENT_METAL_BLOCK = registerBlock("ancient_metal_block", MapColor.COLOR_LIGHT_GREEN, SoundType.METAL, 5.0F, 6.0F);
    public static final Block MITHRIL_BLOCK = registerBlock("mithril_block", MapColor.COLOR_LIGHT_BLUE, SoundType.METAL, 5.0F, 1200.0F);
    public static final Block ADAMANTIUM_BLOCK = registerBlock("adamantium_block", MapColor.COLOR_RED, SoundType.METAL, 5.0F, 1200.0F);

    public static final Block MITHRIL_ANVIL = registerBlock("mithril_anvil", new MithrilAnvilBlock(anvilProperties(MapColor.COLOR_LIGHT_BLUE)));
    public static final Block CHIPPED_MITHRIL_ANVIL = registerBlock("chipped_mithril_anvil", new MithrilAnvilBlock(anvilProperties(MapColor.COLOR_LIGHT_BLUE)));
    public static final Block DAMAGED_MITHRIL_ANVIL = registerBlock("damaged_mithril_anvil", new MithrilAnvilBlock(anvilProperties(MapColor.COLOR_LIGHT_BLUE)));
    public static final Block ADAMANTIUM_ANVIL = registerBlock("adamantium_anvil", new AdamantiumAnvilBlock(anvilProperties(MapColor.COLOR_RED)));

    public static final Block BRICK_FURNACE = registerBlock("brick_furnace", new TieredFurnaceBlock(furnaceProperties(MapColor.COLOR_RED, SoundType.STONE, 2.0F, 6.0F, 13), FurnaceTier.BRICK));
    public static final Block DEEPSLATE_FURNACE = registerBlock("deepslate_furnace", new TieredFurnaceBlock(furnaceProperties(MapColor.DEEPSLATE, SoundType.DEEPSLATE, 4.5F, 6.0F, 13), FurnaceTier.DEEPSLATE));
    public static final Block NETHERRACK_FURNACE = registerBlock("netherrack_furnace", new TieredFurnaceBlock(furnaceProperties(MapColor.NETHER, SoundType.NETHERRACK, 2.0F, 1200.0F, 10), FurnaceTier.NETHERRACK));

    public static final Block EMERALD_ENCHANTING_TABLE = registerBlock("emerald_enchanting_table", new TieredEnchantingTableBlock(enchantingTableProperties(MapColor.EMERALD), EnchantingTier.EMERALD));

    public static final Block FLINT_CRAFTING_TABLE = registerBlock("flint_crafting_table", new TieredCraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(2.0F, 3.0F), CraftingTier.FLINT));
    public static final Block COPPER_CRAFTING_TABLE = registerBlock("copper_crafting_table", new TieredCraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.WOOD).strength(2.5F, 3.0F), CraftingTier.COPPER));
    public static final Block SILVER_CRAFTING_TABLE = registerBlock("silver_crafting_table", new TieredCraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).sound(SoundType.WOOD).strength(2.5F, 3.0F), CraftingTier.SILVER));
    public static final Block MITHRIL_CRAFTING_TABLE = registerBlock("mithril_crafting_table", new TieredCraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).sound(SoundType.NETHERITE_BLOCK).strength(4.0F, 1200.0F).requiresCorrectToolForDrops(), CraftingTier.MITHRIL));
    public static final Block ADAMANTIUM_CRAFTING_TABLE = registerBlock("adamantium_crafting_table", new TieredCraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).sound(SoundType.NETHERITE_BLOCK).strength(5.0F, 1200.0F).requiresCorrectToolForDrops(), CraftingTier.ADAMANTIUM));

    public static final Block MILK_CAULDRON = registerBlockWithoutItem("milk_cauldron", new MilkCauldronBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));
    public static final Block BLUE_BERRY_BUSH = registerBlockWithoutItem("blue_berry_bush", new BlueBerryBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)));
    public static final Block ONION = registerBlockWithoutItem("onion", new OnionBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARROTS)));
    public static final Block TOMATO = registerBlockWithoutItem("tomato", new TomatoBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARROTS)));
    public static final Block CABBAGE = registerBlockWithoutItem("cabbage", new CabbageBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARROTS)));
    public static final Block RICE = registerBlockWithoutItem("rice", new RiceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CARROTS)));
    
    public static void initialize() {
        MilkCauldronInteractions.initialize();
        Matamoros.LOGGER.info("Registered blocks");
    }

    private static Block registerBlock(String name, MapColor mapColor, SoundType sound, float destroyTime, float blastResistance) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
            .mapColor(mapColor)
            .sound(sound)
            .strength(destroyTime, blastResistance)
            .requiresCorrectToolForDrops();
        return registerBlock(name, new Block(properties));
    }

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return registerBlockWithoutItem(name, block);
    }

    private static Block registerBlockWithoutItem(String name, Block block) {
        return Registry.register(BuiltInRegistries.BLOCK, Matamoros.id(name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(BuiltInRegistries.ITEM, Matamoros.id(name), new BlockItem(block, new Item.Properties()));
    }

    private static BlockBehaviour.Properties anvilProperties(MapColor mapColor) {
        return BlockBehaviour.Properties.of()
            .mapColor(mapColor)
            .requiresCorrectToolForDrops()
            .strength(5.0F, 1200.0F)
            .sound(SoundType.ANVIL)
            .pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties furnaceProperties(MapColor mapColor, SoundType sound, float destroyTime, float blastResistance, int lightLevel) {
        return BlockBehaviour.Properties.of()
            .mapColor(mapColor)
            .sound(sound)
            .strength(destroyTime, blastResistance)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> state.getValue(AbstractFurnaceBlock.LIT) ? lightLevel : 0);
    }

    private static BlockBehaviour.Properties enchantingTableProperties(MapColor mapColor) {
        return BlockBehaviour.Properties.of()
            .mapColor(mapColor)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .lightLevel(state -> 7)
            .strength(5.0F, 1200.0F);
    }
}
