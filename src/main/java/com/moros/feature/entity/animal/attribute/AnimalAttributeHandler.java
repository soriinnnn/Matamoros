package com.moros.feature.entity.animal.attribute;

import com.moros.config.AnimalsConfig.AnimalStats;
import com.moros.config.ModConfig;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

public final class AnimalAttributeHandler {
    private AnimalAttributeHandler() {}
    
    public static void initialize() {
        AnimalStats stats = ModConfig.get().animals.stats;

        FabricDefaultAttributeRegistry.register(EntityType.COW, Cow.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.cowHealth));
        FabricDefaultAttributeRegistry.register(EntityType.SHEEP, Sheep.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.sheepHealth));
        FabricDefaultAttributeRegistry.register(EntityType.PIG, Pig.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.pigHealth));
        FabricDefaultAttributeRegistry.register(EntityType.GOAT, Goat.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.goatHealth)
            .add(Attributes.ATTACK_DAMAGE, stats.goatAttackDamage));
        FabricDefaultAttributeRegistry.register(EntityType.RABBIT, Rabbit.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.rabbitHealth));
        FabricDefaultAttributeRegistry.register(EntityType.POLAR_BEAR, PolarBear.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.polarBearHealth)
            .add(Attributes.ATTACK_DAMAGE, stats.polarBearAttackDamage)
            .add(Attributes.KNOCKBACK_RESISTANCE, stats.polarBearKnockbackResistance));
        FabricDefaultAttributeRegistry.register(EntityType.SNIFFER, Sniffer.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.snifferHealth));
        FabricDefaultAttributeRegistry.register(EntityType.PANDA, Panda.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.pandaHealth));
        FabricDefaultAttributeRegistry.register(EntityType.FOX, Fox.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.foxHealth));
        FabricDefaultAttributeRegistry.register(EntityType.ARMADILLO, Armadillo.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.armadilloHealth)
            .add(Attributes.ARMOR, stats.armadilloArmor));
        FabricDefaultAttributeRegistry.register(EntityType.CAMEL, Camel.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.camelHealth));
        FabricDefaultAttributeRegistry.register(EntityType.TURTLE, Turtle.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.turtleHealth)
            .add(Attributes.ARMOR, stats.turtleArmor));
        FabricDefaultAttributeRegistry.register(EntityType.DOLPHIN, Dolphin.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.dolphinHealth));
        FabricDefaultAttributeRegistry.register(EntityType.WOLF, Wolf.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.wolfHealth)
            .add(Attributes.ATTACK_DAMAGE, stats.wolfAttackDamage)
            .add(Attributes.KNOCKBACK_RESISTANCE, stats.wolfKnockbackResistance));
        FabricDefaultAttributeRegistry.register(EntityType.CAT, Cat.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.catHealth)
            .add(Attributes.ARMOR, stats.catArmor)
            .add(Attributes.MOVEMENT_SPEED, stats.catMovementSpeed));
        FabricDefaultAttributeRegistry.register(EntityType.OCELOT, Ocelot.createAttributes()
            .add(Attributes.MAX_HEALTH, stats.ocelotHealth)
            .add(Attributes.MOVEMENT_SPEED, stats.ocelotMovementSpeed));
    }

    public static void randomizeHealth(LivingEntity entity, RandomSource random, double minHealth, double maxHealth) {
        double range = Math.max(0.0D, maxHealth - minHealth);
        double health = minHealth + (range > 0.0D ? (double) random.nextInt((int) range + 1) : 0.0D);
        AttributeInstance attribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) {
            attribute.setBaseValue(health);
            entity.setHealth((float) health);
        }
    }
}
