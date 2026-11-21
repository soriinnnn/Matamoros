package com.moros.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moros.feature.world.structure.VillageSpawnHandler;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {
    @WrapOperation(method = "placeEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;createEntityIgnoreException(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/nbt/CompoundTag;)Ljava/util/Optional;"))
    private Optional<Entity> matamoros$placeEntities$filterStructureEntities(ServerLevelAccessor levelAccessor, CompoundTag tag, Operation<Optional<Entity>> original) {
        Optional<Entity> result = original.call(levelAccessor, tag);
        if (result.isPresent() && VillageSpawnHandler.shouldBlockStructureEntity(levelAccessor, result.get())) {
            return Optional.empty();
        }
        return result;
    }
}
