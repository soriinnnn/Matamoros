package com.moros.mixin.entity.monster;

import com.moros.feature.entity.monster.util.MonsterAttributeHandler;
import com.moros.feature.world.moon.HaloMoonHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slime.class)
public abstract class SlimeMixin {
    @Inject(method = "setSize", at = @At("TAIL"))
    private void matamoros$setSize$applyArmor(int size, boolean resetHealth, CallbackInfo ci) {
        MonsterAttributeHandler.applySlimeArmor((Slime) (Object) this);
    }

    @Inject(method = "checkSlimeSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void matamoros$checkSlimeSpawnRules$allowSpawn(EntityType<Slime> entityType, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        if (!(level instanceof ServerLevelAccessor serverLevelAccessor) || !HaloMoonHandler.shouldReplaceWithSlimes(level, MobCategory.MONSTER, pos)) {
            return;
        }
        cir.setReturnValue(
            level.getDifficulty() != Difficulty.PEACEFUL && 
            Monster.isDarkEnoughToSpawn(serverLevelAccessor, pos, random) && 
            Mob.checkMobSpawnRules(entityType, level, spawnType, pos, random)
        );
    }
}
