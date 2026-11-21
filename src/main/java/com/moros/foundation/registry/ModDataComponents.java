package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.equipment.quality.ItemQuality;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModDataComponents {
    private ModDataComponents() {}

    public static final DataComponentType<ItemQuality> QUALITY = register("quality", builder -> builder.persistent(ItemQuality.CODEC).networkSynchronized(ItemQuality.STREAM_CODEC));

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Matamoros.id(name), builderOperator.apply(DataComponentType.builder()).build());
    }
    
    public static void initialize() {
        Matamoros.LOGGER.info("Registered data components");
    }
}
