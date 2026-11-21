package com.moros.feature.workstation.enchanting.block.entity;

import com.moros.foundation.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TieredEnchantingTableBlockEntity extends BlockEntity implements Nameable {
    private static final RandomSource RANDOM = RandomSource.create();

    @Nullable
    private Component name;

    public int time;
    public float flip;
    public float oFlip;
    public float flipT;
    public float flipA;
    public float open;
    public float oOpen;
    public float rot;
    public float oRot;
    public float tRot;

    public TieredEnchantingTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIERED_ENCHANTING_TABLE, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.hasCustomName()) {
            tag.putString("CustomName", Component.Serializer.toJson(this.name, registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("CustomName", Tag.TAG_STRING)) {
            this.name = parseCustomNameSafe(tag.getString("CustomName"), registries);
        }
    }

    @Override @NotNull
    public Component getName() {
        return this.name != null ? this.name : Component.translatable("container.enchant");
    }

    public void setCustomName(@Nullable Component name) {
        this.name = name;
    }

    @Nullable @Override
    public Component getCustomName() {
        return this.name;
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.name = input.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.CUSTOM_NAME, this.name);
    }

    public static void bookAnimationTick(Level level, BlockPos pos, BlockState state, TieredEnchantingTableBlockEntity blockEntity) {
        blockEntity.oOpen = blockEntity.open;
        blockEntity.oRot = blockEntity.rot;
        Player player = level.getNearestPlayer((double) pos.getX() + 0.5, (double) pos.getY() + 0.5, (double) pos.getZ() + 0.5, 3.0, false);
        if (player != null) {
            double d = player.getX() - ((double) pos.getX() + 0.5);
            double e = player.getZ() - ((double) pos.getZ() + 0.5);
            blockEntity.tRot = (float) Mth.atan2(e, d);
            blockEntity.open += 0.1F;
            if (blockEntity.open < 0.5F || RANDOM.nextInt(40) == 0) {
                float f = blockEntity.flipT;
                do {
                    blockEntity.flipT += (float) (RANDOM.nextInt(4) - RANDOM.nextInt(4));
                } while (f == blockEntity.flipT);
            }
        }
        else {
            blockEntity.tRot += 0.02F;
            blockEntity.open -= 0.1F;
        }

        while (blockEntity.rot >= (float) Math.PI) {
            blockEntity.rot -= (float) (Math.PI * 2);
        }
        while (blockEntity.rot < (float) -Math.PI) {
            blockEntity.rot += (float) (Math.PI * 2);
        }

        while (blockEntity.tRot >= (float) Math.PI) {
            blockEntity.tRot -= (float) (Math.PI * 2);
        }
        while (blockEntity.tRot < (float) -Math.PI) {
            blockEntity.tRot += (float) (Math.PI * 2);
        }

        float g = blockEntity.tRot - blockEntity.rot;
        while (g >= (float) Math.PI) {
            g -= (float) (Math.PI * 2);
        }
        while (g < (float) -Math.PI) {
            g += (float) (Math.PI * 2);
        }

        blockEntity.rot += g * 0.4F;
        blockEntity.open = Mth.clamp(blockEntity.open, 0.0F, 1.0F);
        blockEntity.time++;
        blockEntity.oFlip = blockEntity.flip;
        float h = (blockEntity.flipT - blockEntity.flip) * 0.4F;
        h = Mth.clamp(h, -0.2F, 0.2F);
        blockEntity.flipA += (h - blockEntity.flipA) * 0.9F;
        blockEntity.flip += blockEntity.flipA;
    }
}
