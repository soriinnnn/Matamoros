package com.moros.foundation.registry;

import com.moros.Matamoros;
import com.moros.feature.farming.milk.projectile.MilkAreaEffectCloud;
import com.moros.feature.farming.milk.projectile.MilkArrow;
import com.moros.feature.farming.milk.projectile.ThrownMilkBottle;
import com.moros.feature.entity.monster.arthropod.WoodSpider;
import com.moros.feature.entity.monster.elemental.EndRockElemental;
import com.moros.feature.entity.monster.elemental.NetherrackElemental;
import com.moros.feature.entity.monster.elemental.ObsidianElemental;
import com.moros.feature.entity.monster.elemental.StoneElemental;
import com.moros.feature.entity.monster.slime.BlackSlime;
import com.moros.feature.entity.monster.undead.BoneLord;
import com.moros.feature.entity.monster.undead.Ghoul;
import com.moros.feature.entity.monster.undead.InvisibleStalker;
import com.moros.feature.entity.monster.undead.Longdead;
import com.moros.feature.entity.monster.undead.Revenant;
import com.moros.feature.entity.monster.undead.Shadow;
import com.moros.feature.entity.monster.undead.Wight;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    private ModEntities() {}

    public static final EntityType<ThrownMilkBottle> THROWN_MILK_BOTTLE = register(
        "thrown_milk_bottle",
        EntityType.Builder.<ThrownMilkBottle>of(ThrownMilkBottle::new, MobCategory.MISC)
            .sized(0.25F, 0.25F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build()
    );

    public static final EntityType<MilkAreaEffectCloud> MILK_AREA_EFFECT_CLOUD = register(
        "milk_area_effect_cloud",
        EntityType.Builder.<MilkAreaEffectCloud>of(MilkAreaEffectCloud::new, MobCategory.MISC)
            .fireImmune()
            .sized(6.0F, 0.5F)
            .clientTrackingRange(10)
            .updateInterval(Integer.MAX_VALUE)
            .build()
    );

    public static final EntityType<MilkArrow> MILK_ARROW = register(
        "milk_arrow",
        EntityType.Builder.<MilkArrow>of(MilkArrow::new, MobCategory.MISC)
            .sized(0.5F, 0.5F)
            .clientTrackingRange(4)
            .updateInterval(20)
            .build()
    );

    public static final EntityType<Ghoul> GHOUL = register(
        "ghoul",
        EntityType.Builder.of(Ghoul::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<Shadow> SHADOW = register(
        "shadow",
        EntityType.Builder.of(Shadow::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<Wight> WIGHT = register(
        "wight",
        EntityType.Builder.of(Wight::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<Revenant> REVENANT = register(
        "revenant",
        EntityType.Builder.of(Revenant::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<InvisibleStalker> INVISIBLE_STALKER = register(
        "invisible_stalker",
        EntityType.Builder.of(InvisibleStalker::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<Longdead> LONGDEAD = register(
        "longdead",
        EntityType.Builder.of(Longdead::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<BoneLord> BONE_LORD = register(
        "bone_lord",
        EntityType.Builder.of(BoneLord::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<WoodSpider> WOOD_SPIDER = register(
        "wood_spider",
        EntityType.Builder.of(WoodSpider::new, MobCategory.MONSTER)
            .sized(0.8F, 0.45F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<BlackSlime> BLACK_SLIME = register(
        "black_slime",
        EntityType.Builder.of(BlackSlime::new, MobCategory.MONSTER)
            .sized(0.52F, 0.52F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<StoneElemental> STONE_ELEMENTAL = register(
        "stone_elemental",
        EntityType.Builder.of(StoneElemental::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<ObsidianElemental> OBSIDIAN_ELEMENTAL = register(
        "obsidian_elemental",
        EntityType.Builder.of(ObsidianElemental::new, MobCategory.MONSTER)
            .fireImmune()
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<NetherrackElemental> NETHERRACK_ELEMENTAL = register(
        "netherrack_elemental",
        EntityType.Builder.of(NetherrackElemental::new, MobCategory.MONSTER)
            .fireImmune()
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static final EntityType<EndRockElemental> END_ROCK_ELEMENTAL = register(
        "end_rock_elemental",
        EntityType.Builder.of(EndRockElemental::new, MobCategory.MONSTER)
            .sized(0.75F, 1.95F)
            .clientTrackingRange(8)
            .build()
    );

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(GHOUL, Ghoul.createAttributes());
        FabricDefaultAttributeRegistry.register(SHADOW, Shadow.createAttributes());
        FabricDefaultAttributeRegistry.register(WIGHT, Wight.createAttributes());
        FabricDefaultAttributeRegistry.register(REVENANT, Revenant.createAttributes());
        FabricDefaultAttributeRegistry.register(INVISIBLE_STALKER, InvisibleStalker.createAttributes());
        FabricDefaultAttributeRegistry.register(LONGDEAD, Longdead.createAttributes());
        FabricDefaultAttributeRegistry.register(BONE_LORD, BoneLord.createAttributes());
        FabricDefaultAttributeRegistry.register(WOOD_SPIDER, WoodSpider.createAttributes());
        FabricDefaultAttributeRegistry.register(BLACK_SLIME, BlackSlime.createAttributes());
        FabricDefaultAttributeRegistry.register(STONE_ELEMENTAL, StoneElemental.createAttributes());
        FabricDefaultAttributeRegistry.register(OBSIDIAN_ELEMENTAL, ObsidianElemental.createAttributes());
        FabricDefaultAttributeRegistry.register(NETHERRACK_ELEMENTAL, NetherrackElemental.createAttributes());
        FabricDefaultAttributeRegistry.register(END_ROCK_ELEMENTAL, EndRockElemental.createAttributes());
        Matamoros.LOGGER.info("Registered entities");
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name, EntityType<T> type) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, Matamoros.id(name), type);
    }
}
