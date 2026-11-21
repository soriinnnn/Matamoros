package com.moros.foundation.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record CycleQualityPayload(int containerId) implements CustomPacketPayload {
    public static final Type<CycleQualityPayload> TYPE = new Type<>(Matamoros.id("cycle_quality"));
    public static final StreamCodec<FriendlyByteBuf, CycleQualityPayload> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        CycleQualityPayload::containerId,
        CycleQualityPayload::new
    );

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
