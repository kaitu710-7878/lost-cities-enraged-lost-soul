package dev.modding.enragedlostsoul.registry;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.entity.EnragedLostSoulEntity;
import dev.shadowsoffire.attributeslib.api.ALObjects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registers custom entities and their base attributes.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, EnragedLostSoulMod.MOD_ID);

    public static final RegistryObject<EntityType<EnragedLostSoulEntity>> ENRAGED_LOST_SOUL =
            ENTITY_TYPES.register("enraged_lost_soul", () ->
                    EntityType.Builder.of(EnragedLostSoulEntity::new, MobCategory.MONSTER)
                            .sized(0.4F, 0.8F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .build("enraged_lost_soul")
            );

    private ModEntities() {
    }

    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(ENRAGED_LOST_SOUL.get(), EnragedLostSoulEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacementRegister(SpawnPlacementRegisterEvent event) {
        event.register(
                ENRAGED_LOST_SOUL.get(),
                SpawnPlacements.Type.NO_RESTRICTIONS,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                EnragedLostSoulEntity::checkEnragedLostSoulSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }
}
