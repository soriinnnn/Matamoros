package com.moros.feature.equipment.property;
import com.moros.foundation.registry.ModItems;

import com.moros.Matamoros;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class CustomItemAttributes {
    private CustomItemAttributes() {}

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(CustomItemAttributes::setItemsAttributes);
        Matamoros.LOGGER.info("Registered custom item attribute modifications");
    }
    
    private static void setItemsAttributes(DefaultItemComponentEvents.ModifyContext context) {
        set(context, ModItems.FLINT_KNIFE, 2.0F, 3.2F);
        set(context, ModItems.SILVER_DAGGER, 3.0F, 4.0F);
        set(context, ModItems.COPPER_DAGGER, 4.0F, 4.0F);
        set(context, ModItems.GOLD_DAGGER, 4.0F, 4.0F);
        set(context, ModItems.IRON_DAGGER, 5.0F, 4.0F);
        set(context, ModItems.MITHRIL_DAGGER, 6.0F, 4.0F);
        set(context, ModItems.ADAMANTIUM_DAGGER, 7.0F, 4.0F);

        set(context, ModItems.SILVER_HAMMER, 9.0F, 0.8F);
        set(context, ModItems.COPPER_HAMMER, 10.0F, 0.8F);
        set(context, ModItems.GOLD_HAMMER, 10.0F, 0.8F);
        set(context, ModItems.IRON_HAMMER, 11.0F, 0.8F);
        set(context, ModItems.MITHRIL_HAMMER, 12.0F, 0.8F);
        set(context, ModItems.ADAMANTIUM_HAMMER, 13.0F, 0.8F);

        set(context, Items.WOODEN_SWORD, 3.0F, 2.4F);
        set(context, Items.STONE_SWORD, 4.0F, 2.4F);
        set(context, ModItems.SILVER_SWORD, 4.0F, 2.4F);
        set(context, ModItems.COPPER_SWORD, 5.0F, 2.4F);
        set(context, Items.GOLDEN_SWORD, 5.0F, 2.4F);
        set(context, Items.IRON_SWORD, 6.0F, 2.4F);
        set(context, ModItems.MITHRIL_SWORD, 7.0F, 2.4F);
        set(context, Items.DIAMOND_SWORD, 7.0F, 2.4F);
        set(context, ModItems.ADAMANTIUM_SWORD, 8.0F, 2.4F);
        set(context, Items.NETHERITE_SWORD, 8.0F, 2.4F);

        set(context, ModItems.FLINT_HATCHET, 4.0F, 2.0F);
        set(context, ModItems.FLINT_AXE, 6.0F, 1.2F);
        set(context, Items.WOODEN_AXE, 6.0F, 1.2F);
        set(context, Items.STONE_AXE, 7.0F, 1.2F);
        set(context, ModItems.SILVER_AXE, 7.0F, 1.2F);
        set(context, ModItems.COPPER_AXE, 8.0F, 1.2F);
        set(context, Items.GOLDEN_AXE, 8.0F, 1.2F);
        set(context, Items.IRON_AXE, 9.0F, 1.2F);
        set(context, ModItems.MITHRIL_AXE, 10.0F, 1.2F);
        set(context, Items.DIAMOND_AXE, 10.0F, 1.2F);
        set(context, ModItems.ADAMANTIUM_AXE, 11.0F, 1.2F);
        set(context, Items.NETHERITE_AXE, 11.0F, 1.2F);

        set(context, Items.WOODEN_PICKAXE, 2.0F, 1.6F);
        set(context, Items.STONE_PICKAXE, 3.0F, 1.6F);
        set(context, ModItems.SILVER_PICKAXE, 3.0F, 1.6F);
        set(context, ModItems.COPPER_PICKAXE, 4.0F, 1.6F);
        set(context, Items.GOLDEN_PICKAXE, 4.0F, 1.6F);
        set(context, Items.IRON_PICKAXE, 5.0F, 1.6F);
        set(context, ModItems.MITHRIL_PICKAXE, 6.0F, 1.6F);
        set(context, Items.DIAMOND_PICKAXE, 6.0F, 1.6F);
        set(context, ModItems.ADAMANTIUM_PICKAXE, 7.0F, 1.6F);
        set(context, Items.NETHERITE_PICKAXE, 7.0F, 1.6F);
        
        set(context, ModItems.FLINT_SHOVEL, 2.0F, 1.6F);
        set(context, Items.WOODEN_SHOVEL, 2.0F, 1.6F);
        set(context, Items.STONE_SHOVEL, 3.0F, 1.6F);
        set(context, ModItems.SILVER_SHOVEL, 3.0F, 1.6F);
        set(context, ModItems.COPPER_SHOVEL, 4.0F, 1.6F);
        set(context, Items.GOLDEN_SHOVEL, 4.0F, 1.6F);
        set(context, Items.IRON_SHOVEL, 5.0F, 1.6F);
        set(context, ModItems.MITHRIL_SHOVEL, 6.0F, 1.6F);
        set(context, Items.DIAMOND_SHOVEL, 6.0F, 1.6F);
        set(context, ModItems.ADAMANTIUM_SHOVEL, 7.0F, 1.6F);
        set(context, Items.NETHERITE_SHOVEL, 7.0F, 1.6F);

        set(context, Items.WOODEN_HOE, 1.0F, 3.2F);
        set(context, Items.STONE_HOE, 2.0F, 3.2F);
        set(context, ModItems.SILVER_HOE, 2.0F, 3.2F);
        set(context, ModItems.COPPER_HOE, 3.0F, 3.2F);
        set(context, Items.GOLDEN_HOE, 3.0F, 3.2F);
        set(context, Items.IRON_HOE, 4.0F, 3.2F);
        set(context, ModItems.MITHRIL_HOE, 5.0F, 3.2F);
        set(context, Items.DIAMOND_HOE, 5.0F, 3.2F);
        set(context, ModItems.ADAMANTIUM_HOE, 6.0F, 3.2F);
        set(context, Items.NETHERITE_HOE, 6.0F, 3.2F);

        set(context, Items.MACE, 12.0F, 1.0F);
        set(context, Items.TRIDENT, 7.0F, 1.6F);
    }

    private static void set(DefaultItemComponentEvents.ModifyContext context, Item item, float damage, float speed) {
        context.modify(item, builder -> builder.set(DataComponents.ATTRIBUTE_MODIFIERS, createAttributes(damage, speed)));
    }

    private static ItemAttributeModifiers createAttributes(float damage, float speed) {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed - 4.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build();
    }
}
