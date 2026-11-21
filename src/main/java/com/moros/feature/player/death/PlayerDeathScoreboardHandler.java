package com.moros.feature.player.death;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public final class PlayerDeathScoreboardHandler {
    private static final String OBJECTIVE_NAME = "deaths";

    private PlayerDeathScoreboardHandler() {}

    public static void initialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(PlayerDeathScoreboardHandler::onServerStarted);
    }

    private static void onServerStarted(MinecraftServer server) {
        ServerScoreboard scoreboard = server.getScoreboard();
        Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
        if (objective == null) {
            objective = scoreboard.addObjective(
                OBJECTIVE_NAME,
                ObjectiveCriteria.DEATH_COUNT,
                Component.translatable("scoreboard.matamoros.deaths"),
                ObjectiveCriteria.RenderType.INTEGER,
                true,
                null
            );
        }
        if (scoreboard.getDisplayObjective(DisplaySlot.LIST) != objective) {
            scoreboard.setDisplayObjective(DisplaySlot.LIST, objective);
        }
    }

    public static void onPlayerJoin(ServerPlayer player) {
        ServerScoreboard scoreboard = player.server.getScoreboard();
        Objective objective = scoreboard.getObjective(OBJECTIVE_NAME);
        if (objective == null) {
            return;
        }
        if (scoreboard.getDisplayObjective(DisplaySlot.LIST) != objective) {
            scoreboard.setDisplayObjective(DisplaySlot.LIST, objective);
        }
        if (scoreboard.getPlayerScoreInfo(player, objective) == null) {
            int deaths = player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
            scoreboard.getOrCreatePlayerScore(player, objective).set(deaths);
        }
    }
}
