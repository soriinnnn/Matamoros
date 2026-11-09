package com.moros.core.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record GlobalDeathSoundPayload() implements CustomPacketPayload {
    public static final Type<GlobalDeathSoundPayload> TYPE = new Type<>(Matamoros.id("dragon_death_sound"));
    public static final StreamCodec<FriendlyByteBuf, GlobalDeathSoundPayload> STREAM_CODEC = StreamCodec.unit(new GlobalDeathSoundPayload());

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
