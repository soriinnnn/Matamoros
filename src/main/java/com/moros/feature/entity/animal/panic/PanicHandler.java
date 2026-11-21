package com.moros.feature.entity.animal.panic;

import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;

import java.util.function.Function;

public final class PanicHandler {
    private PanicHandler() {}

    public static boolean isPanicking(Mob mob) {
        return mob instanceof Panickable panickable && panickable.matamoros$isPanicking();
    }

    public static void setPanicking(Mob mob, boolean panicking) {
        if (mob instanceof Panickable panickable) {
            panickable.matamoros$setPanicking(panicking);
        }
    }

    public static void clearPanic(Mob mob) {
        setPanicking(mob, false);
    }
}
