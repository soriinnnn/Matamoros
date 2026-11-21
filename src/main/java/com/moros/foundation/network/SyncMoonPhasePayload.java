package com.moros.foundation.network;

import com.moros.Matamoros;
import com.moros.feature.world.moon.MoonPhaseType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record SyncMoonPhasePayload(MoonPhaseType phase) implements CustomPacketPayload {
    public static final Type<SyncMoonPhasePayload> TYPE = new Type<>(Matamoros.id("sync_moon_phase"));
    public static final StreamCodec<FriendlyByteBuf, SyncMoonPhasePayload> STREAM_CODEC = CustomPacketPayload.codec(SyncMoonPhasePayload::write, SyncMoonPhasePayload::new);

    public SyncMoonPhasePayload(FriendlyByteBuf buf) {
        this(buf.readEnum(MoonPhaseType.class));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeEnum(this.phase);
    }

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
