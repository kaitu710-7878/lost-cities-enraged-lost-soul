package dev.modding.enragedlostsoul.world;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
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
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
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
 * Reworks The Lost Cities dimension: replaces all spawns/spawners and enforces eternal night & thunderstorm.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCityWorldEvents {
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
            event.addSpawnerData(new MobSpawnSettings.SpawnerData(ModEntities.ENRAGED_LOST_SOUL.get(), 100, 1, 3));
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
        if (mob instanceof EnragedLostSoulEntity) {
            return;
        }
        MobSpawnType spawnType = event.getSpawnType();
        if (spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWN_EGG) {
            return;
        }

        event.setSpawnCancelled(true);
        event.setCanceled(true);
        spawnReplacementSoul(serverLevel, mob.getX(), mob.getY(), mob.getZ(), mob.getYRot(), mob.getXRot(), spawnType);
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

        event.setCanceled(true);
        if (!event.loadedFromDisk()) {
            spawnReplacementSoul(
                    serverLevel,
                    mob.getX(),
                    mob.getY(),
                    mob.getZ(),
                    mob.getYRot(),
                    mob.getXRot(),
                    spawnType != null ? spawnType : MobSpawnType.CHUNK_GENERATION
            );
        }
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
        EntityType<EnragedLostSoulEntity> soulType = ModEntities.ENRAGED_LOST_SOUL.get();
        for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
            if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                replaceSpawner(spawnerBlockEntity, soulType, serverLevel);
            }
        }
    }

    private static void replaceSpawner(
            SpawnerBlockEntity spawnerBlockEntity,
            EntityType<EnragedLostSoulEntity> soulType,
            ServerLevel serverLevel
    ) {
        BlockPos pos = spawnerBlockEntity.getBlockPos();
        BaseSpawner spawner = spawnerBlockEntity.getSpawner();
        spawner.setEntityId(soulType, serverLevel, serverLevel.random, pos);
        // Clear SpawnPotentials so existing dungeon spawners do not revert to vanilla mobs.
        CompoundTag spawnerTag = spawner.save(new CompoundTag());
        spawnerTag.put("SpawnPotentials", new ListTag());
        spawner.load(serverLevel, pos, spawnerTag);
        spawnerBlockEntity.setChanged();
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
