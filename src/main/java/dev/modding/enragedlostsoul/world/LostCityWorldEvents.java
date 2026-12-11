package dev.modding.enragedlostsoul.world;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.config.EnragedLostSoulConfig;
import dev.modding.enragedlostsoul.entity.EnragedLostSoulEntity;
import dev.modding.enragedlostsoul.registry.ModEntities;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Reworks The Lost Cities dimension: replaces spawns/spawners and enforces eternal night & thunderstorm.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCityWorldEvents {
    private static final String SOUL_ENTITY_ID = "enragedlostsoul:enraged_lost_soul";
    private static final int MAX_SPAWNER_NEARBY_SOULS_NORMAL = 5;
    private static final int MAX_SPAWNER_NEARBY_SOULS_HARD = 8;
    private static final int MAX_SOULS_PER_PLAYER_NORMAL = 42;
    private static final double SPAWNER_CHECK_RADIUS = 16.0D;
    private static MobSpawnSettings.SpawnerData soulSpawnerData;

    private LostCityWorldEvents() {
    }

    private static MobSpawnSettings.SpawnerData getSoulSpawnerData() {
        if (soulSpawnerData == null) {
            soulSpawnerData = new MobSpawnSettings.SpawnerData(ModEntities.ENRAGED_LOST_SOUL.get(), 100, 1, 2);
        }
        return soulSpawnerData;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        for (MobSpawnSettings.SpawnerData data : List.copyOf(event.getSpawnerDataList())) {
            event.removeSpawnerData(data);
        }
        if (event.getMobCategory() == MobCategory.MONSTER) {
            event.addSpawnerData(getSoulSpawnerData());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        Mob mob = event.getEntity();
        MobSpawnType spawnType = event.getSpawnType();

        // Cap dense spawner clusters and overall dimension population (60% of baseline).
        if (mob instanceof EnragedLostSoulEntity) {
            if (spawnType != MobSpawnType.COMMAND && spawnType != MobSpawnType.SPAWN_EGG) {
                if (isDimensionSoulCapReached(serverLevel)
                        || (spawnType == MobSpawnType.SPAWNER && isSpawnerCrowded(serverLevel, mob.getX(), mob.getY(), mob.getZ()))) {
                    event.setSpawnCancelled(true);
                    event.setCanceled(true);
                }
            }
            return;
        }

        if (spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWN_EGG) {
            return;
        }

        event.setSpawnCancelled(true);
        event.setCanceled(true);

        // Only replace MONSTER spawns; non-monster spawns (animals, fish, bats) are simply cancelled
        // to avoid infinite replacement loops when non-monster category caps remain at 0.
        if (mob.getType().getCategory() == MobCategory.MONSTER) {
            if (isDimensionSoulCapReached(serverLevel)) {
                return;
            }
            if (spawnType == MobSpawnType.SPAWNER && isSpawnerCrowded(serverLevel, mob.getX(), mob.getY(), mob.getZ())) {
                return;
            }
            spawnReplacementSoul(serverLevel, mob.getX(), mob.getY(), mob.getZ(), mob.getYRot(), mob.getXRot(), spawnType);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob) || mob instanceof EnragedLostSoulEntity) {
            return;
        }
        MobSpawnType spawnType = mob.getSpawnType();
        if (spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWN_EGG) {
            return;
        }
        // Cancel any remaining non-soul mobs (such as chunk-generation animals) without spawning extras.
        event.setCanceled(true);
    }

    public static boolean isDimensionSoulCapReached(ServerLevel level) {
        if (EnragedLostSoulConfig.isHardMode()) {
            return false;
        }
        int maxSouls = MAX_SOULS_PER_PLAYER_NORMAL * Math.max(1, level.players().size());
        return level.getEntities(ModEntities.ENRAGED_LOST_SOUL.get(), EnragedLostSoulEntity::isAlive).size() >= maxSouls;
    }

    private static boolean isSpawnerCrowded(ServerLevel level, double x, double y, double z) {
        int maxSpawnerSouls = EnragedLostSoulConfig.isHardMode()
                ? MAX_SPAWNER_NEARBY_SOULS_HARD
                : MAX_SPAWNER_NEARBY_SOULS_NORMAL;
        AABB box = new AABB(
                x - SPAWNER_CHECK_RADIUS, y - SPAWNER_CHECK_RADIUS, z - SPAWNER_CHECK_RADIUS,
                x + SPAWNER_CHECK_RADIUS, y + SPAWNER_CHECK_RADIUS, z + SPAWNER_CHECK_RADIUS
        );
        return level.getEntitiesOfClass(EnragedLostSoulEntity.class, box).size() >= maxSpawnerSouls;
    }

    private static void spawnReplacementSoul(
            ServerLevel serverLevel,
            double x,
            double y,
            double z,
            float yRot,
            float xRot,
            MobSpawnType spawnType
    ) {
        EnragedLostSoulEntity soul = ModEntities.ENRAGED_LOST_SOUL.get().create(serverLevel);
        if (soul != null) {
            soul.moveTo(x, y, z, yRot, xRot);
            soul.finalizeSpawn(
                    serverLevel,
                    serverLevel.getCurrentDifficultyAt(soul.blockPosition()),
                    spawnType,
                    null,
                    null
            );
            serverLevel.addFreshEntity(soul);
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof Level level) || !LostCityDimensionHelper.isLostCity(level)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk levelChunk)) {
            return;
        }
        replaceSpawnersInChunk(levelChunk, level);
    }

    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        ServerLevel serverLevel = event.getLevel();
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        replaceSpawnersInChunk(event.getChunk(), serverLevel);
    }

    private static void replaceSpawnersInChunk(LevelChunk levelChunk, Level level) {
        EntityType<EnragedLostSoulEntity> soulType = ModEntities.ENRAGED_LOST_SOUL.get();
        for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
            if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                replaceSpawnerIfNeeded(spawnerBlockEntity, soulType, level);
            }
        }
    }

    private static void replaceSpawnerIfNeeded(
            SpawnerBlockEntity spawnerBlockEntity,
            EntityType<EnragedLostSoulEntity> soulType,
            Level level
    ) {
        BlockPos pos = spawnerBlockEntity.getBlockPos();
        BaseSpawner spawner = spawnerBlockEntity.getSpawner();
        CompoundTag currentTag = spawner.save(new CompoundTag());
        String currentId = currentTag.getCompound("SpawnData").getCompound("entity").getString("id");
        if (SOUL_ENTITY_ID.equals(currentId) && currentTag.getList("SpawnPotentials", 10).isEmpty()) {
            return;
        }

        spawner.setEntityId(soulType, level, level.random, pos);
        CompoundTag updatedTag = spawner.save(new CompoundTag());
        updatedTag.put("SpawnPotentials", new ListTag());
        spawner.load(level, pos, updatedTag);
        spawnerBlockEntity.setChanged();

        if (!level.isClientSide) {
            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }
}
