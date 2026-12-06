package dev.modding.enragedlostsoul.item;

import dev.modding.enragedlostsoul.compat.CuriosCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Consumable item that permanently adds +1 to a random Curios slot type when used.
 */
public class LostRelicItem extends Item {
    public LostRelicItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!CuriosCompat.isCuriosLoaded()) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            String expandedSlot = CuriosCompat.expandRandomSlot(player);
            if (expandedSlot == null) {
                player.displayClientMessage(
                        Component.translatable("message.enragedlostsoul.lost_relic.no_slots")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return InteractionResultHolder.fail(stack);
            }

            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.PLAYER_LEVELUP,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.25F
            );
            player.displayClientMessage(
                    Component.translatable(
                            "message.enragedlostsoul.lost_relic.expanded",
                            Component.translatable("curios.identifier." + expandedSlot)
                    ).withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(
                Component.translatable("tooltip.enragedlostsoul.lost_relic").withStyle(ChatFormatting.GRAY)
        );
    }
}
