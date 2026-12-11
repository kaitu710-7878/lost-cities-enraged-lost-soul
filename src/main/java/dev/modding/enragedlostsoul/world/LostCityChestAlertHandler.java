package dev.modding.enragedlostsoul.world;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.entity.EnragedLostSoulEntity;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.List;

/**
 * Alerts nearby Enraged Lost Souls within 32 blocks when a player opens or closes a chest
 * inside The Lost Cities dimension.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LostCityChestAlertHandler {
    private static final double CHEST_DETECTION_RADIUS = 32.0D;
    private static final String NBT_OPENED_CHEST = "EnragedLostSoulOpenedChest";

    private LostCityChestAlertHandler() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!isEligiblePlayer(player, serverLevel)) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!isChestLikeBlock(serverLevel, pos)) {
            return;
        }
        player.getPersistentData().putBoolean(NBT_OPENED_CHEST, true);
        alertNearbySouls(serverLevel, player, Vec3.atCenterOf(pos));
    }

    @SubscribeEvent
    public static void onContainerClose(PlayerContainerEvent.Close event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean openedChest = player.getPersistentData().getBoolean(NBT_OPENED_CHEST);
        if (openedChest) {
            player.getPersistentData().remove(NBT_OPENED_CHEST);
        }
        if (!openedChest && !(event.getContainer() instanceof ChestMenu)) {
            return;
        }
        if (!isEligiblePlayer(player, serverLevel)) {
            return;
        }
        alertNearbySouls(serverLevel, player, player.position());
    }

    private static boolean isEligiblePlayer(ServerPlayer player, ServerLevel serverLevel) {
        return LostCityDimensionHelper.isLostCity(serverLevel)
                && player.isAlive()
                && !player.isCreative()
                && !player.isSpectator();
    }

    private static boolean isChestLikeBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(Tags.Blocks.CHESTS)
                || state.getBlock() instanceof AbstractChestBlock<?>
                || state.getBlock() instanceof BarrelBlock
                || state.getBlock() instanceof ShulkerBoxBlock) {
            return true;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof RandomizableContainerBlockEntity
                || blockEntity instanceof EnderChestBlockEntity;
    }

    private static void alertNearbySouls(ServerLevel level, ServerPlayer player, Vec3 center) {
        double maxDistSqr = CHEST_DETECTION_RADIUS * CHEST_DETECTION_RADIUS;
        AABB searchBox = AABB.ofSize(
                center,
                CHEST_DETECTION_RADIUS * 2.0D,
                CHEST_DETECTION_RADIUS * 2.0D,
                CHEST_DETECTION_RADIUS * 2.0D
        );
        List<EnragedLostSoulEntity> nearbySouls = level.getEntitiesOfClass(
                EnragedLostSoulEntity.class,
                searchBox,
                soul -> soul.isAlive() && soul.distanceToSqr(center) <= maxDistSqr
        );
        nearbySouls.sort(Comparator.comparingDouble(soul -> soul.distanceToSqr(center)));
        for (EnragedLostSoulEntity soul : nearbySouls) {
            soul.alertToChestActivity(player);
        }
    }
}
