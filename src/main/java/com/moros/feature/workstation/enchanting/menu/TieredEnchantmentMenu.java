package com.moros.feature.workstation.enchanting.menu;

import com.moros.config.ModConfig;
import com.moros.foundation.registry.ModBlocks;
import com.moros.foundation.registry.ModMenus;
import com.moros.feature.workstation.enchanting.tier.EnchantingTier;
import com.moros.mixin.entity.PlayerAccessor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TieredEnchantmentMenu extends AbstractContainerMenu {
    public static final int ITEM_SLOT = 0;
    public static final int LAPIS_SLOT = 1;
    public static final int OPTIONS_COUNT = 3;
    public static final int REROLL_BUTTON_ID = 3;
    private static final int PLAYER_START = 2;
    private static final int PLAYER_END = PLAYER_START + 36;
    
    private final EnchantingTier tier;
    private final DataSlot tierSlot = DataSlot.standalone();
    private final ContainerLevelAccess access;
    private final Container enchantSlots;
    private final DataSlot enchantmentSeed = DataSlot.standalone();
    private final RandomSource random = RandomSource.create();

    public final int[] xpCosts = new int[OPTIONS_COUNT];
    public final int[] enchantClue = new int[OPTIONS_COUNT];
    public final int[] levelClue = new int[OPTIONS_COUNT];

    public TieredEnchantmentMenu(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ContainerLevelAccess.NULL, null);
    }

    public TieredEnchantmentMenu(int syncId, Inventory playerInventory, ContainerLevelAccess access, @Nullable EnchantingTier tier) {
        super(ModMenus.TIERED_ENCHANTMENT, syncId);
        this.tier = tier;
        this.tierSlot.set(tier != null ? tier.ordinal() : EnchantingTier.DIAMOND.ordinal());
        this.access = access;
        Arrays.fill(enchantClue, -1);
        Arrays.fill(levelClue, -1);
        
        this.enchantSlots = new NotifyingContainer(2, this::slotsChanged);
        this.addSlot(new EnchantableSlot(this.enchantSlots, ITEM_SLOT, 15, 47));
        this.addSlot(new LapisSlot(this.enchantSlots, LAPIS_SLOT, 35, 47));
        this.addPlayerInventory(playerInventory, 8, 84);
        this.addEnchantingDataSlots(playerInventory.player);
        this.addDataSlot(this.tierSlot);
    }

    public boolean isSpecialItem() {
        ItemStack stack = this.enchantSlots.getItem(ITEM_SLOT);
        return stack.is(Items.GOLDEN_APPLE);
    }

    public boolean canReroll() {
        ItemStack stack = this.enchantSlots.getItem(ITEM_SLOT);
        return !stack.isEmpty() && !isSpecialItem();
    }

    public EnchantingTier getTier() {
        return this.tier != null ? this.tier : EnchantingTier.of(this.tierSlot.get());
    }

    public int getEnchantmentSeed() {
        return this.enchantmentSeed.get();
    }

    public int getLapisCount() {
        return this.enchantSlots.getItem(LAPIS_SLOT).getCount();
    }

    public boolean canAfford(Player player, int xpCost, int lapisCost) {
        return player.isCreative() || (player.totalExperience >= xpCost && this.enchantSlots.getItem(LAPIS_SLOT).getCount() >= lapisCost);
    }
    
    @Override
    public void slotsChanged(Container container) {
        if (container != this.enchantSlots) {
            return;
        }
        
        ItemStack stack = container.getItem(ITEM_SLOT);
        if (stack.is(Items.GOLDEN_APPLE)) {
            resetOptions();
            this.xpCosts[0] = ModConfig.get().enchanting.goldenApple.experienceCost;
            this.broadcastChanges();
            return;
        }
        if (isEnchantable(stack)) {
            this.access.execute((level, pos) -> {
                resetOptions();
                updateOptions(level, pos, stack);
                this.broadcastChanges();
            });
            return;
        }

        resetOptions();
        this.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == REROLL_BUTTON_ID) {
            return reroll(player);
        }
        if (id < 0 || id >= OPTIONS_COUNT) { 
            return false;
        }

        ItemStack stack = this.enchantSlots.getItem(ITEM_SLOT);
        if (stack.isEmpty() || this.xpCosts[id] <= 0) {
            return false;
        }
        return enchantItem(player, stack, id);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.enchantSlots));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.EMERALD_ENCHANTING_TABLE) || stillValid(this.access, player, Blocks.ENCHANTING_TABLE);
    }

    @Override @NotNull
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        
        if (index < PLAYER_START) {
            if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        }
        else if (stack.is(Items.LAPIS_LAZULI)) {
            if (!this.moveItemStackTo(stack, LAPIS_SLOT, LAPIS_SLOT + 1, true)) {
                return ItemStack.EMPTY;
            }
        }
        else {
            Slot itemSlot = this.slots.get(ITEM_SLOT);
            if (itemSlot.hasItem() || !itemSlot.mayPlace(stack)) {
                return ItemStack.EMPTY;
            }
            itemSlot.setByPlayer(stack.copyWithCount(1));
            stack.shrink(1);
        }
        
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        }
        else {
            slot.setChanged();
        }
        
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
    }
    
    private static boolean isEnchantable(ItemStack stack) {
        return !stack.isEmpty() && stack.isEnchantable();
    }

    private static int countBookshelves(Level level, BlockPos pos) {
        int count = 0;
        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            if (EnchantingTableBlock.isValidBookShelf(level, pos, offset)) {
                count++;
            }
        }
        return count;
    }

    private void addPlayerInventory(Inventory inventory, int x, int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, x + col * 18, y + 58));
        }
    }

    private void addEnchantingDataSlots(Player player) {
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            this.addDataSlot(DataSlot.shared(this.xpCosts, i));
        }
        this.addDataSlot(this.enchantmentSeed).set(player.getEnchantmentSeed());
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            this.addDataSlot(DataSlot.shared(this.enchantClue, i));
        }
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            this.addDataSlot(DataSlot.shared(this.levelClue, i));
        }
    }

    private void resetOptions() {
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            this.xpCosts[i] = 0;
            this.enchantClue[i] = -1;
            this.levelClue[i] = -1;
        }
    }

    private void updateOptions(Level level, BlockPos pos, ItemStack stack) {
        int bookshelves = Math.min(this.getTier().getMaxBookshelves(), countBookshelves(level, pos));
        int[] rawLevels = getRawLevels(bookshelves);
        applyCosts(rawLevels);
        rollClues(level.registryAccess(), stack, rawLevels);
    }

    private int[] getRawLevels(int max) {
        this.random.setSeed(this.enchantmentSeed.get());
        int lower = max / 3;
        int upper = 2 * max / 3;
        int tierMax = this.getTier().getMaxEnchantmentLevel();

        int[] levels = {
            Math.clamp(1 + this.random.nextInt(2) + this.random.nextInt(lower + 1), 1, tierMax), 
            Math.clamp((int) (2 + this.random.nextInt(3) + this.random.triangle((upper - lower) * 1.5, 2.0)), 2, tierMax), 
            Math.clamp(this.random.nextInt(4) - 2 + max, 3, tierMax)
        };
        Arrays.sort(levels);
        return levels;
    }

    private void applyCosts(int[] rawLevels) {
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            if (rawLevels[i] < i + 1) {
                this.xpCosts[i] = 0;
            }
            else {
                this.xpCosts[i] = ModConfig.get().enchanting.getCost(rawLevels[i]);
            }
        }
    }

    private void rollClues(RegistryAccess registries, ItemStack stack, int[] rawLevels) {
        Registry<Enchantment> registry = registries.registryOrThrow(Registries.ENCHANTMENT);
        if (registry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).isEmpty()) {
            return;
        }

        IdMap<Holder<Enchantment>> idMap = registry.asHolderIdMap();
        for (int i = 0; i < OPTIONS_COUNT; i++) {
            if (this.xpCosts[i] <= 0) {
                continue;
            }

            List<EnchantmentInstance> list = this.getEnchantmentList(registries, stack, i, rawLevels[i]);
            if (list.isEmpty()) {
                continue;
            }

            EnchantmentInstance clue = list.get(this.random.nextInt(list.size()));
            this.enchantClue[i] = idMap.getId(clue.enchantment);
            this.levelClue[i] = clue.level;
        }
    }

    private void refreshSeed(Player player) {
        ((PlayerAccessor) player).matamoros$setEnchantmentSeed(this.random.nextInt());
        this.enchantmentSeed.set(player.getEnchantmentSeed());
        this.slotsChanged(this.enchantSlots);
    }

    private void pay(Player player, int xpCost, int lapisCost) {
        if (player.isCreative()) {
            return;
        }
        player.giveExperiencePoints(-xpCost);
        this.enchantSlots.getItem(LAPIS_SLOT).shrink(lapisCost);
    }

    private boolean reroll(Player player) {
        if (!canReroll()) {
            return false;
        }
        int xpCost = ModConfig.get().enchanting.reroll.experienceCost;
        int lapisCost = ModConfig.get().enchanting.reroll.lapisCost;
        if (!canAfford(player, xpCost, lapisCost)) {
            return false;
        }
        pay(player, xpCost, lapisCost);
        refreshSeed(player);
        this.access.execute((level, pos) -> playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP));
        return true;
    }

    private boolean enchantGoldenApple(Player player, ItemStack stack, int id) {
        if (id != 0) {
            return false;
        }

        int xpCost = ModConfig.get().enchanting.goldenApple.experienceCost;
        int lapisCost = ModConfig.get().enchanting.goldenApple.lapisCost;
        if (!canAfford(player, xpCost, lapisCost)) {
            return false;
        }

        this.access.execute((level, pos) -> {
            ItemStack result = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
            this.enchantSlots.setItem(ITEM_SLOT, result);
            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, result, 1);
            }
            pay(player, xpCost, lapisCost);
            refreshSeed(player);
            playSound(level, pos, SoundEvents.ENCHANTMENT_TABLE_USE);
        });
        return true;
    }

    private boolean enchantItem(Player player, ItemStack stack, int id) {
        if (stack.is(Items.GOLDEN_APPLE)) {
            return enchantGoldenApple(player, stack, id);
        }

        int xpCost = this.xpCosts[id];
        int lapisCost = id + 1;
        if (!canAfford(player, xpCost, lapisCost)) {
            return false;
        }

        this.access.execute((level, pos) -> {
            int enchantingLevel = ModConfig.get().enchanting.getLevel(xpCost);
            List<EnchantmentInstance> enchantments = this.getEnchantmentList(level.registryAccess(), stack, id, enchantingLevel);
            if (enchantments.isEmpty()) {
                return;
            }
            ItemStack enchanted = stack;
            if (stack.is(Items.BOOK)) {
                enchanted = stack.transmuteCopy(Items.ENCHANTED_BOOK);
                this.enchantSlots.setItem(ITEM_SLOT, enchanted);
            }
            for (EnchantmentInstance instance : enchantments) {
                enchanted.enchant(instance.enchantment, instance.level);
            }
            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, enchanted, lapisCost);
            }
            pay(player, xpCost, lapisCost);
            refreshSeed(player);
            playSound(level, pos, SoundEvents.ENCHANTMENT_TABLE_USE);
        });
        return true;
    }

    private List<EnchantmentInstance> getEnchantmentList(RegistryAccess registries, ItemStack stack, int slot, int level) {
        this.random.setSeed(this.enchantmentSeed.get() + slot);
        Optional<HolderSet.Named<Enchantment>> tag = registries.registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (tag.isEmpty()) {
            return List.of();
        }
        List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(this.random, stack, level, tag.get().stream());
        if (stack.is(Items.BOOK) && list.size() > 1) {
            list.remove(this.random.nextInt(list.size()));
        }
        return list;
    }
}
