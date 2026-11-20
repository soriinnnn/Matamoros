package com.moros.mixin.inventory;

import com.moros.config.ModConfig;
import com.moros.core.item.ModItems;
import com.moros.core.tag.ModTags;
import com.moros.equipment.item.filter.ModItemFilter;
import com.moros.world.inventory.GrindstoneMenuExtension;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.LevelEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin extends AbstractContainerMenu implements GrindstoneMenuExtension {
    @Unique
    private static final int RESULT_MENU_SLOT = 2;
    @Unique
    private static final int INPUT_SLOT = 0;
    @Unique
    private static final int ADDITIONAL_SLOT = 1;
    @Unique
    private static final int RESULT_SLOT = 0;

    @Shadow @Final
    Container repairSlots;

    @Shadow @Final
    private Container resultSlots;

    @Shadow @Final
    private ContainerLevelAccess access;

    @Shadow
    protected abstract void createResult();

    @Unique
    private final DataSlot matamoros$xpRewardSlot = DataSlot.standalone();

    protected GrindstoneMenuMixin(@Nullable MenuType<?> menuType, int i) {
        super(menuType, i);
    }

    @Override
    public int matamoros$getXpReward() {
        return this.matamoros$xpRewardSlot.get();
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void matamoros$init(int i, Inventory inventory, ContainerLevelAccess containerLevelAccess, CallbackInfo ci) {
        this.addDataSlot(this.matamoros$xpRewardSlot);
    }

    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void matamoros$computeResult(ItemStack itemStack, ItemStack itemStack2, CallbackInfoReturnable<ItemStack> cir) {
        if (ModItemFilter.isDisabled(itemStack) || ModItemFilter.isDisabled(itemStack2)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        boolean firstIsDisenchantable = itemStack.is(ModTags.Items.DISENCHANTABLE_MATERIALS);
        boolean secondIsDisenchantable = itemStack2.is(ModTags.Items.DISENCHANTABLE_MATERIALS);
        if (!firstIsDisenchantable && !secondIsDisenchantable) {
            return;
        }
        if (firstIsDisenchantable && itemStack2.isEmpty() || itemStack.isEmpty() && secondIsDisenchantable) {
            cir.setReturnValue(new ItemStack(ModItems.EXPERIENCE_ORB));
        }
        else {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Inject(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/GrindstoneMenu;broadcastChanges()V"))
    private void matamoros$updateXpReward(CallbackInfo ci) {
        ItemStack result = this.resultSlots.getItem(RESULT_SLOT);
        if (result.isEmpty()) {
            this.matamoros$xpRewardSlot.set(0);
            return;
        }
        if (!result.is(ModItems.EXPERIENCE_ORB)) {
            int reward = matamoros$getExperienceFromItem(this.repairSlots.getItem(INPUT_SLOT)) + matamoros$getExperienceFromItem(this.repairSlots.getItem(ADDITIONAL_SLOT));
            this.matamoros$xpRewardSlot.set(reward);
            return;
        }
        ItemStack material = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? this.repairSlots.getItem(INPUT_SLOT) : this.repairSlots.getItem(ADDITIONAL_SLOT);
        int reward = ModConfig.get().grindstone.materials.getMaterialXp(material);
        this.matamoros$xpRewardSlot.set(reward);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void matamoros$quickMoveStack(Player player, int i, CallbackInfoReturnable<ItemStack> cir) {
        if (i != RESULT_MENU_SLOT || !this.resultSlots.getItem(RESULT_SLOT).is(ModItems.EXPERIENCE_ORB)) {
            return;
        }
    
        int materialSlot = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? INPUT_SLOT : ADDITIONAL_SLOT;
        ItemStack material = this.repairSlots.getItem(materialSlot);
        if (material.isEmpty() || !material.is(ModTags.Items.DISENCHANTABLE_MATERIALS)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        
        int count = material.getCount();
        int materialXp = ModConfig.get().grindstone.materials.getMaterialXp(material);
        int totalXp = count * materialXp;
        
        material.setCount(0);
        this.repairSlots.setItem(materialSlot, ItemStack.EMPTY);
        this.resultSlots.setItem(RESULT_SLOT, ItemStack.EMPTY);
        this.matamoros$xpRewardSlot.set(0);
        
        if (!player.level().isClientSide()) {
            player.giveExperiencePoints(totalXp);
            this.access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0));
        }
        player.level().playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F);
        this.broadcastChanges();
        cir.setReturnValue(ItemStack.EMPTY);
    }

    @Override
    public void matamoros$onTakeMaterial(Player player, ItemStack resultStack) {
        int materialSlot = !this.repairSlots.getItem(INPUT_SLOT).isEmpty() ? INPUT_SLOT : ADDITIONAL_SLOT;
        ItemStack material = this.repairSlots.getItem(materialSlot);
        if (material.isEmpty() || !material.is(ModTags.Items.DISENCHANTABLE_MATERIALS)) {
            return;
        }
        
        int materialXp = ModConfig.get().grindstone.materials.getMaterialXp(material);
        material.shrink(1);
        if (material.isEmpty()) {
            this.repairSlots.setItem(materialSlot, ItemStack.EMPTY);
        }
        
        if (!player.level().isClientSide()) {
            player.giveExperiencePoints(materialXp);
            this.access.execute((level, pos) -> level.levelEvent(LevelEvent.SOUND_GRINDSTONE_USED, pos, 0));
        }
        player.level().playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.4F);
        resultStack.setCount(0);
        this.createResult();
    }

    @Unique
    private static int matamoros$getExperienceFromItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }
        int total = 0;
        ItemEnchantments itemEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(itemStack);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            Holder<Enchantment> holder = entry.getKey();
            int level = entry.getIntValue();
            if (!holder.is(EnchantmentTags.CURSE)) {
                total += matamoros$getEnchantmentXp(holder, level);
            }
        }
        return total;
    }

    @Unique
    private static int matamoros$getEnchantmentXp(Holder<Enchantment> holder, int level) {
        if (holder.is(ModTags.Enchantments.UNIQUE_ENCHANTMENTS)) {
            return ModConfig.get().grindstone.disenchant.uniqueEnchantment;
        }
        return switch (level) {
            case 1 -> ModConfig.get().grindstone.disenchant.level1;
            case 2 -> ModConfig.get().grindstone.disenchant.level2;
            case 3 -> ModConfig.get().grindstone.disenchant.level3;
            case 4 -> ModConfig.get().grindstone.disenchant.level4;
            default -> ModConfig.get().grindstone.disenchant.level5;
        };
    }
}
