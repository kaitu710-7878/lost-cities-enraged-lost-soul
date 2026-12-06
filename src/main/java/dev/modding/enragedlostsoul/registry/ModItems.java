package dev.modding.enragedlostsoul.registry;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.compat.CuriosCompat;
import dev.modding.enragedlostsoul.item.LostRelicItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

/**
 * Registers mod items, conditionally registering Lost Relic only when Curios API is present.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, EnragedLostSoulMod.MOD_ID);

    public static final RegistryObject<Item> ENRAGED_LOST_SOUL_SPAWN_EGG = ITEMS.register(
            "enraged_lost_soul_spawn_egg",
            () -> new ForgeSpawnEggItem(
                    ModEntities.ENRAGED_LOST_SOUL,
                    0x2A1038,
                    0xC41E3A,
                    new Item.Properties()
            )
    );

    @Nullable
    public static final RegistryObject<Item> LOST_RELIC = CuriosCompat.isCuriosLoaded()
            ? ITEMS.register("lost_relic", () -> new LostRelicItem(new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)))
            : null;

    private ModItems() {
    }

    @SubscribeEvent
    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ENRAGED_LOST_SOUL_SPAWN_EGG);
        }
        if (LOST_RELIC != null && event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(LOST_RELIC);
        }
    }
}
