package dev.modding.enragedlostsoul.registry;

import com.mojang.serialization.Codec;
import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.loot.LostCityLootModifier;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registers global loot modifiers.
 */
public final class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EnragedLostSoulMod.MOD_ID);

    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> LOST_CITY_LOOT =
            LOOT_MODIFIER_SERIALIZERS.register("lost_city_loot", () -> LostCityLootModifier.CODEC);

    private ModLootModifiers() {
    }
}
