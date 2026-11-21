package com.moros.foundation.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record IllnessSyncPayload(int entityId, boolean isIll) implements CustomPacketPayload {
    public static final Type<IllnessSyncPayload> TYPE = new Type<>(Matamoros.id("illness_sync"));
    public static final StreamCodec<FriendlyByteBuf, IllnessSyncPayload> STREAM_CODEC = CustomPacketPayload.codec(
        IllnessSyncPayload::write, 
        IllnessSyncPayload::new
    );

    public IllnessSyncPayload(FriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readBoolean());
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.entityId);
        buf.writeBoolean(this.isIll);
    }

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
