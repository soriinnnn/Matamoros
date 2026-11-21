package com.moros.foundation.network;

import com.moros.Matamoros;
import com.moros.feature.player.death.DeathSoundType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record GlobalDeathSoundPayload(DeathSoundType soundType) implements CustomPacketPayload {
    public static final Type<GlobalDeathSoundPayload> TYPE = new Type<>(Matamoros.id("dragon_death_sound"));
    public static final StreamCodec<FriendlyByteBuf, GlobalDeathSoundPayload> STREAM_CODEC = CustomPacketPayload.codec(
        GlobalDeathSoundPayload::write,
        GlobalDeathSoundPayload::new
    );

    public GlobalDeathSoundPayload(FriendlyByteBuf buf) {
        this(buf.readEnum(DeathSoundType.class));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(this.soundType);
    }

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
