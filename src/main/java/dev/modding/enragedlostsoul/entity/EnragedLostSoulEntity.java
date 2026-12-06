package dev.modding.enragedlostsoul.entity;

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
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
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

    private static final String NBT_SCALED = "EnragedLostSoulScaled";
    private boolean scaled = false;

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
                .add(Attributes.FOLLOW_RANGE, 256.0D)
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
        if (!LostCityDimensionHelper.isLostCityAccessor(level)) {
            return false;
        }
        if (spawnType == MobSpawnType.SPAWNER || spawnType == MobSpawnType.COMMAND || spawnType == MobSpawnType.SPAWN_EGG) {
            return true;
        }
        // Prevent deep underground caves from saturating the monster mob cap so surface plains/mountains/cities spawn reliably.
        int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
        if (pos.getY() >= surfaceY - 12) {
            return true;
        }
        Player nearest = level.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 64.0D, false);
        return nearest != null && Math.abs(nearest.getY() - pos.getY()) <= 24.0D;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Replace default targeting with unconditional player targeting regardless of range or line-of-sight.
        this.targetSelector.removeAllGoals(goal -> true);
        this.targetSelector.addGoal(1, new AlwaysTargetPlayerGoal(this));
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
     * Unconditionally targets the nearest valid player in the dimension, ignoring follow range and line of sight.
     */
    private static class AlwaysTargetPlayerGoal extends TargetGoal {
        private final EnragedLostSoulEntity soul;
        @Nullable
        private ServerPlayer targetPlayer;

        public AlwaysTargetPlayerGoal(EnragedLostSoulEntity soul) {
            super(soul, false, false);
            this.soul = soul;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            this.targetPlayer = this.findTarget();
            return this.targetPlayer != null;
        }

        @Override
        public boolean canContinueToUse() {
            ServerPlayer current = this.findTarget();
            if (current == null) {
                return false;
            }
            if (current != this.targetPlayer) {
                this.targetPlayer = current;
                this.soul.setTarget(this.targetPlayer);
            }
            return true;
        }

        @Override
        public void start() {
            this.soul.setTarget(this.targetPlayer);
            super.start();
        }

        @Override
        public void tick() {
            if (this.soul.getTarget() == null || !this.soul.getTarget().isAlive()) {
                this.targetPlayer = this.findTarget();
                this.soul.setTarget(this.targetPlayer);
            }
        }

        @Nullable
        private ServerPlayer findTarget() {
            if (!(this.soul.level() instanceof ServerLevel serverLevel)) {
                return null;
            }
            return serverLevel.players().stream()
                    .filter(p -> p.isAlive() && !p.isCreative() && !p.isSpectator())
                    .min(Comparator.comparingDouble(p -> p.distanceToSqr(this.soul)))
                    .orElse(null);
        }
    }
}
