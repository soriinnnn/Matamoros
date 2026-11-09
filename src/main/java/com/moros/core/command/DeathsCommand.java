package com.moros.core.command;

import com.moros.core.network.GlobalDeathSoundPayload;
import com.moros.core.world.WorldDeathData;
import com.moros.player.death.DeathSoundType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;

public final class DeathsCommand {
    private DeathsCommand() {}

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("deaths")
                .executes(context -> {
                    ServerLevel level = context.getSource().getLevel();
                    int deaths = WorldDeathData.get(level).getDeaths();
                    Component message = deaths == 1 ? Component.translatable("commands.matamoros.deaths.single") : Component.translatable("commands.matamoros.deaths.multiple", deaths);
                    context.getSource().sendSuccess(() -> message, false);
                    return deaths;
                })
                .then(Commands.literal("test")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("ender_man").executes(context -> testSound(context.getSource(), DeathSoundType.ENDER_MAN)))
                    .then(Commands.literal("ender_dragon").executes(context -> testSound(context.getSource(), DeathSoundType.ENDER_DRAGON)))
                    .then(Commands.literal("ender_dragon_empowered").executes(context -> testSound(context.getSource(), DeathSoundType.ENDER_DRAGON_EMPOWERED)))
                )
                .then(Commands.argument("player", EntityArgument.player()).executes(context -> {
                    ServerPlayer target = EntityArgument.getPlayer(context, "player");
                    ServerScoreboard scoreboard = target.server.getScoreboard();
                    Objective objective = scoreboard.getObjective("deaths");
                    ReadOnlyScoreInfo info = objective != null ? scoreboard.getPlayerScoreInfo(target, objective) : null;
                    int deaths = info != null ? info.value() : target.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
                    Component message = deaths == 1 ? Component.translatable("commands.matamoros.deaths.player.single", target.getDisplayName()) : Component.translatable("commands.matamoros.deaths.player.multiple", target.getDisplayName(), deaths);
                    context.getSource().sendSuccess(() -> message, false);
                    return deaths;
                }))
            );
        });
    }

    private static int testSound(CommandSourceStack source, DeathSoundType soundType) {
        GlobalDeathSoundPayload payload = new GlobalDeathSoundPayload(soundType);
        ServerPlayer player = source.getPlayer();
        if (player != null) {
            ServerPlayNetworking.send(player, payload);
        } 
        else {
            for (ServerPlayer target : source.getServer().getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(target, payload);
            }
        }
        source.sendSuccess(() -> Component.translatable("commands.matamoros.deaths.test", soundType.name().toLowerCase()), false);
        return 1;
    }
}
