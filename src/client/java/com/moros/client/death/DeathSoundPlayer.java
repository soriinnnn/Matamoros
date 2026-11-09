package com.moros.client.death;

import com.moros.player.death.DeathSoundType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvents;

public final class DeathSoundPlayer {
    private DeathSoundPlayer() {}

    public static void play(DeathSoundType type, SoundManager sound) {
        switch (type) {
            case ENDER_MAN -> {
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDERMAN_SCREAM, 0.70F, 1.0F));
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDERMAN_SCREAM, 0.95F, 1.0F));
            }
            case ENDER_DRAGON -> {
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDER_DRAGON_GROWL, 0.65F, 1.0F));
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDER_DRAGON_GROWL, 0.85F, 0.8F));
            }
            case ENDER_DRAGON_EMPOWERED -> {
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDER_DRAGON_GROWL, 0.50F, 1.0F));
                sound.play(SimpleSoundInstance.forUI(SoundEvents.ENDER_DRAGON_GROWL, 0.85F, 1.0F));
                sound.playDelayed(SimpleSoundInstance.forUI(SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6F, 0.8F), 15);
                sound.playDelayed(SimpleSoundInstance.forUI(SoundEvents.ENDER_DRAGON_GROWL, 0.65F, 1.0F), 20);
            }
        }
    }
}
