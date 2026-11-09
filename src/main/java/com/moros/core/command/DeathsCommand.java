package com.moros.core.command;

import com.moros.core.world.WorldDeathData;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public final class DeathsCommand {
    private DeathsCommand() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("deaths").executes(context -> {
                ServerLevel level = context.getSource().getLevel();
                int deaths = WorldDeathData.get(level).getDeaths();
                Component message = deaths == 1 ? Component.translatable("commands.matamoros.deaths.single") : Component.translatable("commands.matamoros.deaths.multiple", deaths);
                context.getSource().sendSuccess(() -> message, false);
                return deaths;
            }));
        });
    }
}
