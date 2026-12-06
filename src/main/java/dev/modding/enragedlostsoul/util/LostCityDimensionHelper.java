package dev.modding.enragedlostsoul.util;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Helper for identifying The Lost Cities dimension.
 */
public final class LostCityDimensionHelper {
    public static final ResourceLocation LOST_CITY_DIM_ID = ResourceLocation.fromNamespaceAndPath("lostcities", "lostcity");
    public static final ResourceKey<Level> LOST_CITY_DIM_KEY = ResourceKey.create(Registries.DIMENSION, LOST_CITY_DIM_ID);

    private LostCityDimensionHelper() {
    }

    public static boolean isLostCity(Level level) {
        return level != null && level.dimension().equals(LOST_CITY_DIM_KEY);
    }

    public static boolean isLostCityAccessor(ServerLevelAccessor levelAccessor) {
        return levelAccessor != null && levelAccessor.getLevel().dimension().equals(LOST_CITY_DIM_KEY);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EnragedLostSoulMod.MOD_ID, path);
    }
}
