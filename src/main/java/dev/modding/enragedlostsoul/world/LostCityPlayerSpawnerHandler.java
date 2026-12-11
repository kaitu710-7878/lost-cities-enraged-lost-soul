package dev.modding.enragedlostsoul.world;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.config.EnragedLostSoulConfig;
import dev.modding.enragedlostsoul.entity.EnragedLostSoulEntity;
import dev.modding.enragedlostsoul.registry.ModEntities;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Makes players inside The Lost Cities dimension act as Enraged Lost Soul spawners
 * using vanilla spawner frequency and counts, ignoring light levels.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCityPlayerSpawnerHandler {
    private static final String NBT_SPAWN_DELAY = "EnragedLostSoulPlayerSpawnerDelay";
    private static final int MIN_SPAWN_DELAY = 200;
    private static final int MAX_SPAWN_DELAY = 800;
    private static final int SPAWN_COUNT_NORMAL = 2;
    private static final int SPAWN_COUNT_HARD = 4;
    private static final int MAX_NEARBY_ENTITIES_NORMAL = 4;
    private static final int MAX_NEARBY_ENTITIES_HARD = 6;
    private static final double SPAWN_RANGE = 4.0D;

    private LostCityPlayerSpawnerHandler() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel) || !LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        RandomSource random = serverLevel.getRandom();
        int delay = data.contains(NBT_SPAWN_DELAY)
                ? data.getInt(NBT_SPAWN_DELAY)
                : MIN_SPAWN_DELAY + random.nextInt(MAX_SPAWN_DELAY - MIN_SPAWN_DELAY);

        if (delay > 0) {
            data.putInt(NBT_SPAWN_DELAY, delay - 1);
            return;
        }

        data.putInt(NBT_SPAWN_DELAY, MIN_SPAWN_DELAY + random.nextInt(MAX_SPAWN_DELAY - MIN_SPAWN_DELAY));

        boolean hardMode = EnragedLostSoulConfig.isHardMode();
        if (!hardMode && LostCityWorldEvents.isDimensionSoulCapReached(serverLevel)) {
            return;
        }

        int maxNearby = hardMode ? MAX_NEARBY_ENTITIES_HARD : MAX_NEARBY_ENTITIES_NORMAL;
        int spawnCount = hardMode ? SPAWN_COUNT_HARD : SPAWN_COUNT_NORMAL;

        AABB checkBox = player.getBoundingBox().inflate(SPAWN_RANGE * 2.0D, 4.0D, SPAWN_RANGE * 2.0D);
        int nearbyCount = serverLevel.getEntitiesOfClass(EnragedLostSoulEntity.class, checkBox).size();
        if (nearbyCount >= maxNearby) {
            return;
        }

        int toSpawn = Math.min(spawnCount, maxNearby - nearbyCount);
        for (int i = 0; i < toSpawn; i++) {
            double spawnX = player.getX() + (random.nextDouble() - random.nextDouble()) * SPAWN_RANGE + 0.5D;
            double spawnY = player.getY() + random.nextInt(3) - 1;
            double spawnZ = player.getZ() + (random.nextDouble() - random.nextDouble()) * SPAWN_RANGE + 0.5D;

            EnragedLostSoulEntity soul = ModEntities.ENRAGED_LOST_SOUL.get().create(serverLevel);
            if (soul != null) {
                soul.moveTo(spawnX, spawnY, spawnZ, random.nextFloat() * 360.0F, 0.0F);
                soul.finalizeSpawn(
                        serverLevel,
                        serverLevel.getCurrentDifficultyAt(soul.blockPosition()),
                        MobSpawnType.SPAWNER,
                        null,
                        null
                );
                serverLevel.addFreshEntity(soul);
            }
        }
    }
}
