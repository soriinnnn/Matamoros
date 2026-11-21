package com.moros.mixin.entity.monster;

import com.moros.feature.entity.monster.util.MonsterAttributeHandler;
import net.minecraft.world.entity.monster.MagmaCube;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MagmaCube.class)
public abstract class MagmaCubeMixin {
    @Inject(method = "setSize", at = @At("TAIL"))
    private void matamoros$setSize$applyArmor(int size, boolean resetHealth, CallbackInfo ci) {
        MonsterAttributeHandler.applySlimeArmor((MagmaCube) (Object) this);
    }
}
