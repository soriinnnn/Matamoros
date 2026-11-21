package com.moros.feature.entity.animal.production;

import com.moros.feature.farming.crop.soil.FertilizedSoilHandler;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.NotNull;

public class ManureItem extends Item {
    public ManureItem(Item.Properties properties) {
        super(properties);
    }

    @Override @NotNull
    public InteractionResult useOn(UseOnContext context) {
        return FertilizedSoilHandler.tryFertilize(context);
    }
}
