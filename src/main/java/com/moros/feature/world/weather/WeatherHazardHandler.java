package com.moros.feature.world.weather;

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
    private static final int STRIKE_RADIUS = 32;
    private static final int LIGHTNING_ROD_SEARCH_RADIUS = 96;
    private static final int UNDERGROUND_DEPTH = 32;
    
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
            if (player.isSpectator() || player.isCreative() || !isRainingAtSurface(level, player.blockPosition())) {
                continue;
            }
            int strikeChance = getStrikeChance(level, player);
            if (strikeChance <= 0 || level.random.nextInt(strikeChance) != 0) {
                continue;
            }
            strikeLightningNearPlayer(level, player);
        }
    }

    private static boolean isRainingAtSurface(ServerLevel level, BlockPos pos) {
        return level.isRainingAt(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos));
    }
    
    private static boolean isOutdoors(ServerLevel level, ServerPlayer player) {
        return level.canSeeSky(player.blockPosition());
    }

    private static boolean isUnderground(ServerLevel level, ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        return pos.getY() < surfaceY - UNDERGROUND_DEPTH;
    }
    
    private static int getStrikeChance(ServerLevel level, ServerPlayer player) {
        if (isOutdoors(level, player)) {
            return ModConfig.get().weather.outdoorsStrikeChance;
        }
        else if (!isUnderground(level, player)) {
            return ModConfig.get().weather.indoorsStrikeChance;
        }
        return 0;
    }

    private static void strikeLightningNearPlayer(ServerLevel level, ServerPlayer player) {
        BlockPos playerPos = player.blockPosition();
        Optional<BlockPos> rod = level.getPoiManager().findClosest(
            holder -> holder.is(PoiTypes.LIGHTNING_ROD),
            pos -> level.isRainingAt(pos.above()),
            playerPos,
            LIGHTNING_ROD_SEARCH_RADIUS,
            PoiManager.Occupancy.ANY
        );
        Vec3 target;
        
        if (rod.isPresent()) {
            target = Vec3.atBottomCenterOf(rod.get());
        }
        else if (level.random.nextFloat() < ModConfig.get().weather.playerDirectStrikeChance) {
            target = Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, playerPos));
        }
        else {
            int dx = level.random.nextIntBetweenInclusive(-STRIKE_RADIUS, STRIKE_RADIUS);
            int dz = level.random.nextIntBetweenInclusive(-STRIKE_RADIUS, STRIKE_RADIUS);
            BlockPos groundPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, playerPos.offset(dx, 0, dz));
            if (!level.isRainingAt(groundPos)) {
                return;
            }
            target = Vec3.atBottomCenterOf(groundPos);
        }

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning != null) {
            lightning.moveTo(target);
            level.addFreshEntity(lightning);
        }
    }
}
