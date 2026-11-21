package com.moros.foundation.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record PlayerReadyPayload() implements CustomPacketPayload {
    public static final Type<PlayerReadyPayload> TYPE = new Type<>(Matamoros.id("player_ready"));
    public static final StreamCodec<FriendlyByteBuf, PlayerReadyPayload> STREAM_CODEC = StreamCodec.unit(new PlayerReadyPayload());

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
