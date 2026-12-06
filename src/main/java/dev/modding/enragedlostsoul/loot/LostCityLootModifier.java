package dev.modding.enragedlostsoul.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.modding.enragedlostsoul.compat.CuriosCompat;
import dev.modding.enragedlostsoul.registry.ModItems;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds exploration rewards to chest/structure loot tables inside The Lost Cities dimension:
 * - 4% chance for a random armor or Curios-equippable item from the current modpack environment.
 * - 1% independent chance for a Lost Relic (only when Curios API is loaded).
 */
public class LostCityLootModifier extends LootModifier {
    public static final Codec<LostCityLootModifier> CODEC = RecordCodecBuilder.create(inst ->
            codecStart(inst).apply(inst, LostCityLootModifier::new)
    );

    private static final float EQUIPPABLE_DROP_CHANCE = 0.04F;
    private static final float LOST_RELIC_DROP_CHANCE = 0.01F;
    private static volatile List<Item> cachedEquippablePool;

    public LostCityLootModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!LostCityDimensionHelper.isLostCity(context.getLevel())) {
            return generatedLoot;
        }
        if (!isExplorationLootTable(context)) {
            return generatedLoot;
        }

        RandomSource random = context.getRandom();

        if (random.nextFloat() < EQUIPPABLE_DROP_CHANCE) {
            List<Item> pool = getEquippablePool();
            if (!pool.isEmpty()) {
                Item chosen = pool.get(random.nextInt(pool.size()));
                generatedLoot.add(new ItemStack(chosen));
            }
        }

        if (CuriosCompat.isCuriosLoaded() && ModItems.LOST_RELIC != null && random.nextFloat() < LOST_RELIC_DROP_CHANCE) {
            generatedLoot.add(new ItemStack(ModItems.LOST_RELIC.get()));
        }

        return generatedLoot;
    }

    private static boolean isExplorationLootTable(LootContext context) {
        if (context.hasParam(LootContextParams.DAMAGE_SOURCE) || context.hasParam(LootContextParams.BLOCK_STATE)) {
            return false;
        }
        ResourceLocation tableId = context.getQueriedLootTableId();
        String path = tableId.getPath();
        return !path.startsWith("entities/") && !path.startsWith("blocks/") && !path.startsWith("gameplay/fishing");
    }

    private static List<Item> getEquippablePool() {
        List<Item> pool = cachedEquippablePool;
        if (pool != null) {
            return pool;
        }
        List<Item> built = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (item == Items.AIR) {
                continue;
            }
            if (isEquippableArmorOrCurio(item)) {
                built.add(item);
            }
        }
        cachedEquippablePool = built;
        return built;
    }

    private static boolean isEquippableArmorOrCurio(Item item) {
        if (item instanceof ArmorItem || item instanceof ElytraItem) {
            return true;
        }
        if (item instanceof Equipable equipable && equipable.getEquipmentSlot().getType() == EquipmentSlot.Type.ARMOR) {
            return true;
        }
        return CuriosCompat.isCurioItem(item);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
