package dev.modding.enragedlostsoul.entity;

import dev.modding.enragedlostsoul.registry.ModEntities;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import dev.shadowsoffire.attributeslib.api.ALObjects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

/**
 * Enraged Lost Soul: Vex-based endgame entity exclusive to The Lost Cities dimension.
 */
public class EnragedLostSoulEntity extends Vex {
    public static final double BASE_MAX_HEALTH = 800.0D;
    public static final double BASE_ARMOR = 48.0D;
    public static final double BASE_ARMOR_TOUGHNESS = 12.0D;
    public static final double BASE_ATTACK_DAMAGE = 24.0D;
    public static final double BASE_ARMOR_PIERCE = 8.0D;
    public static final int MAX_CONCURRENT_HOSTILE_SOULS = 12;
    private static final int CHEST_ALERT_DURATION_TICKS = 200;

    private static final String NBT_SCALED = "EnragedLostSoulScaled";
    private boolean scaled = false;
    private int chestAlertTicks = 0;

    public EnragedLostSoulEntity(EntityType<? extends Vex> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 50;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                .add(Attributes.ARMOR, BASE_ARMOR)
                .add(Attributes.ARMOR_TOUGHNESS, BASE_ARMOR_TOUGHNESS)
                .add(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE)
                .add(Attributes.FLYING_SPEED, 0.4D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(ALObjects.Attributes.ARMOR_PIERCE.get(), BASE_ARMOR_PIERCE);
    }

    public static boolean checkEnragedLostSoulSpawnRules(
            EntityType<EnragedLostSoulEntity> entityType,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        // Spawns only in The Lost Cities dimension, ignoring light levels.
        return LostCityDimensionHelper.isLostCityAccessor(level);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason) {
        if (level instanceof ServerLevelAccessor serverLevelAccessor) {
            return LostCityDimensionHelper.isLostCityAccessor(serverLevelAccessor);
        }
        return LostCityDimensionHelper.isLostCity(this.level());
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return 0.0F;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Match vanilla Vex nearby player detection (follow range & line-of-sight), capped at 12 concurrent hostile souls.
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new SoulNearestAttackablePlayerGoal(this));
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target instanceof Player player && !this.level().isClientSide && this.getTarget() != player) {
            if (!this.canAcceptPlayerTarget(player)) {
                super.setTarget(null);
                return;
            }
        }
        super.setTarget(target);
    }

    /**
     * Alerts this soul to a player opening or closing a chest within 24 blocks, respecting the concurrent hostility cap.
     */
    public void alertToChestActivity(ServerPlayer player) {
        if (!this.isAlive() || !player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }
        if (this.getTarget() == player) {
            this.chestAlertTicks = CHEST_ALERT_DURATION_TICKS;
            return;
        }
        if (this.canAcceptPlayerTarget(player)) {
            this.chestAlertTicks = CHEST_ALERT_DURATION_TICKS;
            super.setTarget(player);
        }
    }

    private boolean canAcceptPlayerTarget(Player player) {
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) {
            return false;
        }
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return true;
        }
        int activeHostileCount = serverLevel.getEntities(
                ModEntities.ENRAGED_LOST_SOUL.get(),
                soul -> soul != this && soul.isAlive() && soul.getTarget() == player
        ).size();
        return activeHostileCount < MAX_CONCURRENT_HOSTILE_SOULS;
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide && !LostCityDimensionHelper.isLostCity(this.level())) {
            this.discard();
            return;
        }

        if (!this.level().isClientSide && !this.scaled) {
            this.applyPlayerBasedScaling();
        }

        if (!this.level().isClientSide && this.chestAlertTicks > 0) {
            this.chestAlertTicks--;
        }

        super.tick();

        if (!this.level().isClientSide && this.isAlive()) {
            this.ensureRegenerationEffect();

            // 2x AI processing speed (matching Incomparably Mobs AI tick-doubling behavior).
            if (!this.isNoAi()) {
                this.serverAiStep();
                this.getMoveControl().tick();
            }
        }
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType reason,
            @Nullable SpawnGroupData spawnData,
            @Nullable CompoundTag dataTag
    ) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (!this.level().isClientSide && !this.scaled) {
            this.applyPlayerBasedScaling();
        }
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean(NBT_SCALED, this.scaled);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.scaled = compound.getBoolean(NBT_SCALED);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return true;
    }

    private void ensureRegenerationEffect() {
        MobEffectInstance current = this.getEffect(MobEffects.REGENERATION);
        if (current == null || current.getDuration() <= 40) {
            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, true, true, true));
        }
    }

    private void applyPlayerBasedScaling() {
        this.scaled = true;
        Player targetPlayer = this.findNearestTargetablePlayer();
        if (targetPlayer == null) {
            this.setHealth(this.getMaxHealth());
            return;
        }

        double maxHp = targetPlayer.getMaxHealth();
        double attackDamage = targetPlayer.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double armor = targetPlayer.getAttributeValue(Attributes.ARMOR);

        Set<MobEffect> beneficialEffects = new HashSet<>();
        for (MobEffectInstance effectInstance : targetPlayer.getActiveEffects()) {
            if (effectInstance.getEffect().isBeneficial()) {
                beneficialEffects.add(effectInstance.getEffect());
            }
        }

        double multiplier = ceilLog10(maxHp)
                + ceilLog10(attackDamage)
                + ceilLog10(armor)
                + beneficialEffects.size();
        multiplier = Math.max(1.0D, multiplier);

        this.scaleAttribute(Attributes.MAX_HEALTH, BASE_MAX_HEALTH, multiplier);
        this.scaleAttribute(Attributes.ATTACK_DAMAGE, BASE_ATTACK_DAMAGE, multiplier);
        this.scaleAttribute(Attributes.ARMOR, BASE_ARMOR, multiplier);
        this.scaleAttribute(Attributes.ARMOR_TOUGHNESS, BASE_ARMOR_TOUGHNESS, multiplier);
        this.scaleAttribute(ALObjects.Attributes.ARMOR_PIERCE.get(), BASE_ARMOR_PIERCE, multiplier);

        // Ensure current HP matches the scaled max HP.
        this.setHealth(this.getMaxHealth());
    }

    private void scaleAttribute(Attribute attribute, double baseValue, double multiplier) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(baseValue * multiplier);
        }
    }

    /**
     * Computes ceil(log10(value)): 1 -> 0, (1, 10] -> 1, (10, 100] -> 2, etc.
     */
    private static double ceilLog10(double value) {
        if (value <= 1.0D) {
            return 0.0D;
        }
        return Math.ceil(Math.log10(value));
    }

    @Nullable
    private Player findNearestTargetablePlayer() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.players().stream()
                .filter(p -> p.isAlive() && !p.isSpectator() && !p.isCreative())
                .min(Comparator.comparingDouble(p -> p.distanceToSqr(this)))
                .orElse(null);
    }

    /**
     * Standard Vex-style player targeting with concurrent hostility cap and brief wall-piercing persistence after chest alerts.
     */
    private static class SoulNearestAttackablePlayerGoal extends NearestAttackableTargetGoal<Player> {
        private final EnragedLostSoulEntity soul;

        public SoulNearestAttackablePlayerGoal(EnragedLostSoulEntity soul) {
            super(soul, Player.class, 10, true, false,
                    target -> target instanceof Player player && soul.canAcceptPlayerTarget(player));
            this.soul = soul;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity current = this.soul.getTarget();
            if (this.soul.chestAlertTicks > 0 && current instanceof Player player
                    && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
                return true;
            }
            return super.canContinueToUse();
        }
    }
}
