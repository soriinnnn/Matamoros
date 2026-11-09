package com.moros.core.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record DragonDeathSoundPayload() implements CustomPacketPayload {
    public static final Type<DragonDeathSoundPayload> TYPE = new Type<>(Matamoros.id("dragon_death_sound"));
    public static final StreamCodec<FriendlyByteBuf, DragonDeathSoundPayload> STREAM_CODEC = StreamCodec.unit(new DragonDeathSoundPayload());

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
