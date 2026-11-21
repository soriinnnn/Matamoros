package com.moros.foundation.network;

import com.moros.Matamoros;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

public record ToggleCraftingPayload(int containerId) implements CustomPacketPayload {
    public static final Type<ToggleCraftingPayload> TYPE = new Type<>(Matamoros.id("toggle_crafting"));
    public static final StreamCodec<FriendlyByteBuf, ToggleCraftingPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ToggleCraftingPayload::containerId, ToggleCraftingPayload::new);

    @Override @NotNull
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
