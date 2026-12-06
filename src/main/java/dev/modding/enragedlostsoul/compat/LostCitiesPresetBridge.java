package dev.modding.enragedlostsoul.compat;

import com.mojang.logging.LogUtils;
import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.config.EnragedLostSoulConfig;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import mcjty.lostcities.setup.Config;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Applies the configured Lost Cities preset to the lostcities:lostcity dimension.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCitiesPresetBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    private LostCitiesPresetBridge() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        applyConfiguredPreset();
    }

    @SuppressWarnings("unchecked")
    public static void applyConfiguredPreset() {
        if (EnragedLostSoulConfig.DIMENSION_GENERATION_MODE.get()
                == EnragedLostSoulConfig.DimensionGenerationMode.LEGACY_VANILLA_LOST_CITIES) {
            Config.resetProfileCache();
            LOGGER.info("[EnragedLostSoul] Using legacy Lost Cities dimension profile configuration.");
            return;
        }

        String preset = EnragedLostSoulConfig.DIMENSION_PRESET.get();
        if (preset == null || preset.isBlank()) {
            preset = "default";
        }

        try {
            Config.resetProfileCache();
            // Trigger cache initialization from Lost Cities' config before overriding.
            Config.getProfileForDimension(LostCityDimensionHelper.LOST_CITY_DIM_KEY);

            Field cacheField = Config.class.getDeclaredField("dimensionProfileCache");
            cacheField.setAccessible(true);
            Object cacheObj = cacheField.get(null);
            if (cacheObj instanceof Map<?, ?> rawMap) {
                Map<ResourceKey<Level>, String> cache = (Map<ResourceKey<Level>, String>) rawMap;
                cache.put(LostCityDimensionHelper.LOST_CITY_DIM_KEY, preset);
                LOGGER.info("[EnragedLostSoul] Set lostcities:lostcity dimension preset to '{}'.", preset);
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.error("[EnragedLostSoul] Failed to override Lost Cities dimension preset to '{}'.", preset, e);
        }
    }
}
