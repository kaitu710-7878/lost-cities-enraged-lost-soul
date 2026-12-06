package dev.modding.enragedlostsoul.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Optional Curios API integration isolated behind mod-loaded checks.
 */
public final class CuriosCompat {
    public static final String CURIOS_MOD_ID = "curios";

    private CuriosCompat() {
    }

    public static boolean isCuriosLoaded() {
        return ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    public static boolean isCurioItem(Item item) {
        if (!isCuriosLoaded()) {
            return false;
        }
        return Inner.isCurioItem(item);
    }

    /**
     * Grants +1 permanent slot to a random Curios slot type on the player.
     *
     * @return the slot identifier that was expanded, or null if Curios is unavailable or has no slots.
     */
    public static String expandRandomSlot(Player player) {
        if (!isCuriosLoaded() || !(player instanceof ServerPlayer serverPlayer)) {
            return null;
        }
        return Inner.expandRandomSlot(serverPlayer);
    }

    private static final class Inner {
        private static boolean isCurioItem(Item item) {
            ItemStack stack = new ItemStack(item);
            return !CuriosApi.getItemStackSlots(stack, false).isEmpty();
        }

        private static String expandRandomSlot(ServerPlayer player) {
            List<String> slotIds = new ArrayList<>();
            CuriosApi.getCuriosInventory(player).ifPresent(handler ->
                    slotIds.addAll(handler.getCurios().keySet())
            );
            if (slotIds.isEmpty()) {
                return null;
            }
            String chosenSlot = slotIds.get(player.getRandom().nextInt(slotIds.size()));
            CuriosApi.getCuriosInventory(player).ifPresent(handler ->
                    handler.addPermanentSlotModifier(
                            chosenSlot,
                            UUID.randomUUID(),
                            "enragedlostsoul:lost_relic",
                            1.0D,
                            AttributeModifier.Operation.ADDITION
                    )
            );
            return chosenSlot;
        }
    }
}
