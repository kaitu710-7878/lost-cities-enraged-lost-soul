package dev.modding.enragedlostsoul.world;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.entity.EnragedLostSoulEntity;
import dev.modding.enragedlostsoul.registry.ModEntities;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.level.ChunkEvent;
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
    private static final int MAX_SPAWNER_NEARBY_SOULS = 8;
    private static final double SPAWNER_CHECK_RADIUS = 16.0D;

    private LostCityWorldEvents() {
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
            event.addSpawnerData(new MobSpawnSettings.SpawnerData(ModEntities.ENRAGED_LOST_SOUL.get(), 100, 1, 2));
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

        // Cap dense spawner clusters to prevent excessive spawns from noclipping souls.
        if (mob instanceof EnragedLostSoulEntity) {
            if (spawnType == MobSpawnType.SPAWNER && isSpawnerCrowded(serverLevel, mob.getX(), mob.getY(), mob.getZ())) {
                event.setSpawnCancelled(true);
                event.setCanceled(true);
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

    private static boolean isSpawnerCrowded(ServerLevel level, double x, double y, double z) {
        AABB box = new AABB(
                x - SPAWNER_CHECK_RADIUS, y - SPAWNER_CHECK_RADIUS, z - SPAWNER_CHECK_RADIUS,
                x + SPAWNER_CHECK_RADIUS, y + SPAWNER_CHECK_RADIUS, z + SPAWNER_CHECK_RADIUS
        );
        return level.getEntitiesOfClass(EnragedLostSoulEntity.class, box).size() >= MAX_SPAWNER_NEARBY_SOULS;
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
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        if (!(event.getChunk() instanceof LevelChunk levelChunk)) {
            return;
        }
        replaceSpawnersInChunk(levelChunk, serverLevel);
    }

    @SubscribeEvent
    public static void onPlayerSyncSpawners(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel) || !LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        ChunkPos center = player.chunkPosition();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (serverLevel.hasChunk(center.x + dx, center.z + dz)) {
                    LevelChunk chunk = serverLevel.getChunk(center.x + dx, center.z + dz);
                    replaceSpawnersInChunk(chunk, serverLevel);
                }
            }
        }
    }

    private static void replaceSpawnersInChunk(LevelChunk levelChunk, ServerLevel serverLevel) {
        EntityType<EnragedLostSoulEntity> soulType = ModEntities.ENRAGED_LOST_SOUL.get();
        for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
            if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                replaceSpawnerIfNeeded(spawnerBlockEntity, soulType, serverLevel);
            }
        }
    }

    private static void replaceSpawnerIfNeeded(
            SpawnerBlockEntity spawnerBlockEntity,
            EntityType<EnragedLostSoulEntity> soulType,
            ServerLevel serverLevel
    ) {
        BlockPos pos = spawnerBlockEntity.getBlockPos();
        BaseSpawner spawner = spawnerBlockEntity.getSpawner();
        CompoundTag currentTag = spawner.save(new CompoundTag());
        String currentId = currentTag.getCompound("SpawnData").getCompound("entity").getString("id");
        if (SOUL_ENTITY_ID.equals(currentId) && currentTag.getList("SpawnPotentials", 10).isEmpty()) {
            return;
        }

        spawner.setEntityId(soulType, serverLevel, serverLevel.random, pos);
        CompoundTag updatedTag = spawner.save(new CompoundTag());
        updatedTag.put("SpawnPotentials", new ListTag());
        spawner.load(serverLevel, pos, updatedTag);
        spawnerBlockEntity.setChanged();

        BlockState state = serverLevel.getBlockState(pos);
        serverLevel.sendBlockUpdated(pos, state, state, 3);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!LostCityDimensionHelper.isLostCity(serverLevel)) {
            return;
        }
        // Keep eternal midnight and thunderstorm in The Lost Cities dimension.
        if (serverLevel.getDayTime() % 24000L != 18000L) {
            serverLevel.setDayTime(18000L);
        }
        if (!serverLevel.isRaining() || !serverLevel.isThundering()) {
            serverLevel.setWeatherParameters(0, 6000, true, true);
        }
    }
}
