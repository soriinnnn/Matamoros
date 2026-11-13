package com.moros.world.weather;

import java.util.Optional;

import com.moros.config.ModConfig;
import com.moros.core.util.Timer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public final class WeatherHazardHandler {
    private static final int STRIKE_TICK_INTERVAL = 100;
    private static final int STRIKE_CHANCE = 3;
    private static final int STRIKE_RADIUS = 20;
    private static final int LIGHTNING_ROD_SEARCH_RADIUS = 48;
    
    private static final Timer TICK_TIMER = new Timer(STRIKE_TICK_INTERVAL);

    private WeatherHazardHandler() {}

    public static void initialize() {
        ServerTickEvents.END_WORLD_TICK.register(WeatherHazardHandler::tick);
    }

    private static void tick(ServerLevel level) {
        if (level.dimension() != Level.OVERWORLD || !level.isThundering()) {
            return;
        }
        if (!TICK_TIMER.updateTimer()) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || player.isCreative()) {
                continue;
            }
            if (!level.canSeeSky(player.blockPosition())) {
                continue;
            }
            if (level.random.nextInt(STRIKE_CHANCE) != 0) {
                continue;
            }
            strikeLightningNearPlayer(level, player);
        }
    }

    private static void strikeLightningNearPlayer(ServerLevel level, ServerPlayer player) {
        BlockPos playerPos = player.blockPosition();
        Optional<BlockPos> rod = level.getPoiManager().findClosest(
            holder -> holder.is(PoiTypes.LIGHTNING_ROD),
            playerPos, 
            LIGHTNING_ROD_SEARCH_RADIUS,
            PoiManager.Occupancy.ANY
        );

        Vec3 target;    
        if (rod.isPresent()) {
            target = Vec3.atBottomCenterOf(rod.get());
        } 
        else if (level.random.nextFloat() < ModConfig.get().weather.playerDirectStrikeChance) {
            target = player.position();
        }
        else {
            int dx = level.random.nextIntBetweenInclusive(-STRIKE_RADIUS, STRIKE_RADIUS);
            int dz = level.random.nextIntBetweenInclusive(-STRIKE_RADIUS, STRIKE_RADIUS);
            BlockPos groundPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, playerPos.offset(dx, 0, dz));
            target = Vec3.atBottomCenterOf(groundPos);
        }

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(target);
            level.addFreshEntity(lightning);
        }
    }
}
