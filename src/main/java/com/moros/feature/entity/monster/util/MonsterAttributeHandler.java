package com.moros.feature.entity.monster.util;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.warden.Warden;

public final class MonsterAttributeHandler {
    private static final double[] SLIME_ARMOR = {2.0, 4.0, 8.0};
    private static final double[] MAGMA_CUBE_ARMOR = {4.0, 8.0, 12.0};

    private MonsterAttributeHandler() {}

    public static void initialize() {
        registerArmor(EntityType.IRON_GOLEM, IronGolem.createAttributes(), 16.0, 8.0);
        registerArmor(EntityType.RAVAGER, Ravager.createAttributes(), 10.0, 4.0);
        
        registerArmor(EntityType.WITHER, WitherBoss.createAttributes(), 12.0, 8.0);
        registerArmor(EntityType.WARDEN, Warden.createAttributes(), 12.0, 8.0);
        registerArmor(EntityType.ELDER_GUARDIAN, ElderGuardian.createAttributes(), 10.0, 4.0);
        registerArmor(EntityType.SHULKER, Shulker.createAttributes(), 10.0, 4.0);

        registerArmor(EntityType.PIGLIN_BRUTE, PiglinBrute.createAttributes(), 8.0);
        registerArmor(EntityType.EVOKER, Evoker.createAttributes(), 8.0);
        registerArmor(EntityType.BLAZE, Blaze.createAttributes(), 6.0);
        registerArmor(EntityType.BREEZE, Breeze.createAttributes(), 6.0);
        registerArmor(EntityType.ENDERMAN, EnderMan.createAttributes(), 6.0);
        registerArmor(EntityType.VINDICATOR, Vindicator.createAttributes(), 6.0);

        registerArmor(EntityType.WITHER_SKELETON, AbstractSkeleton.createAttributes(), 8.0);
        registerArmor(EntityType.SKELETON, AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.28), 2.0);
        registerArmor(EntityType.STRAY, AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.28), 2.0);
        registerArmor(EntityType.BOGGED, Bogged.createAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.28), 2.0);

        registerArmor(EntityType.ZOMBIE, Zombie.createAttributes(), 4.0);
        registerArmor(EntityType.HUSK, Zombie.createAttributes(), 4.0);
        registerArmor(EntityType.ZOMBIE_VILLAGER, Zombie.createAttributes(), 4.0);
        registerArmor(EntityType.DROWNED, Drowned.createAttributes(), 4.0);
        registerArmor(EntityType.ZOMBIFIED_PIGLIN, ZombifiedPiglin.createAttributes(), 4.0);
        registerArmor(EntityType.GUARDIAN, Guardian.createAttributes(), 4.0);
        registerArmor(EntityType.PIGLIN, Piglin.createAttributes(), 4.0);
        registerArmor(EntityType.HOGLIN, Hoglin.createAttributes(), 4.0);
        registerArmor(EntityType.PILLAGER, Pillager.createAttributes(), 4.0);
        registerArmor(EntityType.WITCH, Witch.createAttributes(), 4.0);
        registerArmor(EntityType.SPIDER, Spider.createAttributes(), 4.0);

        registerArmor(EntityType.CAVE_SPIDER, CaveSpider.createCaveSpider(), 2.0);
        registerArmor(EntityType.ZOGLIN, Zoglin.createAttributes(), 2.0);
    }

    public static void applySlimeArmor(Slime slime) {
        int size = slime.getSize();
        double[] tiers = slime instanceof MagmaCube ? MAGMA_CUBE_ARMOR : SLIME_ARMOR;
        double targetArmor = size <= 1 ? tiers[0] : (size == 2 ? tiers[1] : tiers[2]);
        AttributeInstance armor = slime.getAttribute(Attributes.ARMOR);
        if (armor != null) {
            armor.setBaseValue(targetArmor);
        }
    }

    private static void registerArmor(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder builder, double armor) {
        FabricDefaultAttributeRegistry.register(type, builder.add(Attributes.ARMOR, armor));
    }

    private static void registerArmor(EntityType<? extends LivingEntity> type, AttributeSupplier.Builder builder, double armor, double toughness) {
        FabricDefaultAttributeRegistry.register(type, builder.add(Attributes.ARMOR, armor).add(Attributes.ARMOR_TOUGHNESS, toughness));
    }
}
