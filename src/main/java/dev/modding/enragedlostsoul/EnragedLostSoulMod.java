package dev.modding.enragedlostsoul;

import dev.modding.enragedlostsoul.compat.LostCitiesPresetBridge;
import dev.modding.enragedlostsoul.config.EnragedLostSoulConfig;
import dev.modding.enragedlostsoul.registry.ModEntities;
import dev.modding.enragedlostsoul.registry.ModItems;
import dev.modding.enragedlostsoul.registry.ModLootModifiers;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Main entrypoint for The Lost Cities - Enraged Lost Soul.
 */
@Mod(EnragedLostSoulMod.MOD_ID)
public class EnragedLostSoulMod {
    public static final String MOD_ID = "enragedlostsoul";

    public EnragedLostSoulMod(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, EnragedLostSoulConfig.COMMON_SPEC);

        IEventBus modEventBus = context.getModEventBus();
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModLootModifiers.LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(this::onConfigLoading);
        modEventBus.addListener(this::onConfigReloading);
    }

    private void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == EnragedLostSoulConfig.COMMON_SPEC) {
            LostCitiesPresetBridge.applyConfiguredPreset();
        }
    }

    private void onConfigReloading(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == EnragedLostSoulConfig.COMMON_SPEC) {
            LostCitiesPresetBridge.applyConfiguredPreset();
        }
    }
}
