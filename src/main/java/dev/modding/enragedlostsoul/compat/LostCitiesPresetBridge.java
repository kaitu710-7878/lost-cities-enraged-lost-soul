package dev.modding.enragedlostsoul.compat;

import com.mojang.logging.LogUtils;
import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.config.EnragedLostSoulConfig;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import mcjty.lostcities.setup.Config;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Applies the configured Lost Cities preset to the lostcities:lostcity dimension.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCitiesPresetBridge {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LOST_CITY_PREFIX = "lostcities:lostcity=";

    private LostCitiesPresetBridge() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        applyConfiguredPreset();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onServerStarting(ServerStartingEvent event) {
        applyConfiguredPreset();
    }

    @SuppressWarnings("unchecked")
    public static void applyConfiguredPreset() {
        if (!EnragedLostSoulConfig.COMMON_SPEC.isLoaded() || !Config.COMMON_CONFIG.isLoaded()) {
            return;
        }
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
            // Update Lost Cities' DIMENSION_PROFILES config list itself so resetProfileCache() never reverts to biosphere.
            Field dimProfilesField = Config.class.getDeclaredField("DIMENSION_PROFILES");
            dimProfilesField.setAccessible(true);
            Object configValObj = dimProfilesField.get(null);
            if (configValObj instanceof ForgeConfigSpec.ConfigValue<?> rawConfigVal) {
                ForgeConfigSpec.ConfigValue<List<String>> dimProfiles =
                        (ForgeConfigSpec.ConfigValue<List<String>>) rawConfigVal;
                List<String> updated = new ArrayList<>();
                List<String> current = dimProfiles.get();
                if (current != null) {
                    for (String entry : current) {
                        if (entry != null && !entry.startsWith(LOST_CITY_PREFIX)) {
                            updated.add(entry);
                        }
                    }
                }
                updated.add(LOST_CITY_PREFIX + preset);
                if (!updated.equals(current)) {
                    dimProfiles.set(updated);
                }
            }

            Config.resetProfileCache();
            if (Config.SERVER_CONFIG.isLoaded()) {
                // Config.getProfileForDimension mutates SERVER_CONFIG (SELECTED_PROFILE), so only invoke it when SERVER_CONFIG is loaded.
                Config.getProfileForDimension(LostCityDimensionHelper.LOST_CITY_DIM_KEY);

                Field cacheField = Config.class.getDeclaredField("dimensionProfileCache");
                cacheField.setAccessible(true);
                Object cacheObj = cacheField.get(null);
                if (cacheObj instanceof Map<?, ?> rawMap) {
                    Map<ResourceKey<Level>, String> cache = (Map<ResourceKey<Level>, String>) rawMap;
                    cache.put(LostCityDimensionHelper.LOST_CITY_DIM_KEY, preset);
                    LOGGER.info("[EnragedLostSoul] Applied lostcities:lostcity dimension preset '{}'.", preset);
                }
            }
        } catch (ReflectiveOperationException e) {
            LOGGER.error("[EnragedLostSoul] Failed to override Lost Cities dimension preset to '{}'.", preset, e);
        } catch (IllegalStateException | NullPointerException e) {
            LOGGER.debug("[EnragedLostSoul] Deferred Lost Cities preset '{}' until configs are fully bound: {}", preset, e.getMessage());
        }
    }
}
