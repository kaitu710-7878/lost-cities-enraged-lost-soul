package dev.modding.enragedlostsoul.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common configuration for The Lost Cities - Enraged Lost Soul.
 */
public final class EnragedLostSoulConfig {
    public static final ForgeConfigSpec COMMON_SPEC;

    public static final ForgeConfigSpec.EnumValue<DimensionGenerationMode> DIMENSION_GENERATION_MODE;
    public static final ForgeConfigSpec.ConfigValue<String> DIMENSION_PRESET;
    public static final ForgeConfigSpec.EnumValue<DifficultyMode> DIFFICULTY_MODE;

    public enum DimensionGenerationMode {
        /**
         * Override lostcities:lostcity to use the configured preset (default: "default").
         */
        PRESET,
        /**
         * Leave Lost Cities' own dimension profile configuration untouched (legacy behavior).
         */
        LEGACY_VANILLA_LOST_CITIES
    }

    public enum DifficultyMode {
        /**
         * Balanced mode: 32-block detection (2x Vex range), persistent hostility once aggroed,
         * 32-block chest open/close detection, 12 concurrent hostile souls cap, and 60% population cap.
         */
        NORMAL,
        /**
         * Legacy extreme mode: unconditional dimension-wide targeting and original spawn population limits.
         */
        HARD
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("dimension");
        DIMENSION_GENERATION_MODE = builder
                .comment(
                        "How lostcities:lostcity dimension city generation is configured.",
                        "PRESET: Uses 'dimensionPreset' (default: 'default' standard cities with connected subways).",
                        "LEGACY_VANILLA_LOST_CITIES: Keeps Lost Cities' original dimension profile behavior untouched."
                )
                .defineEnum("dimensionGenerationMode", DimensionGenerationMode.PRESET);

        DIMENSION_PRESET = builder
                .comment(
                        "Lost Cities profile/preset name applied to lostcities:lostcity when dimensionGenerationMode = PRESET.",
                        "Supports built-in presets (e.g., 'default', 'chisel', 'rarecities', 'ancient', 'wasteland', 'biosphere')",
                        "as well as custom presets added by Lost Cities addons or datapacks."
                )
                .define("dimensionPreset", "default");
        builder.pop();

        builder.push("gameplay");
        DIFFICULTY_MODE = builder
                .comment(
                        "Difficulty/behavior mode for Enraged Lost Souls.",
                        "NORMAL: 32-block detection (2x Vex normal & through-wall range), persistent hostility once aggroed,",
                        "        32-block chest open/close detection, 12 concurrent hostile souls cap, and 60% spawn cap.",
                        "HARD: Legacy extreme behavior with unconditional dimension-wide targeting and original higher spawn caps."
                )
                .defineEnum("difficultyMode", DifficultyMode.NORMAL);
        builder.pop();

        COMMON_SPEC = builder.build();
    }

    public static boolean isHardMode() {
        return COMMON_SPEC.isLoaded() && DIFFICULTY_MODE.get() == DifficultyMode.HARD;
    }

    private EnragedLostSoulConfig() {
    }
}
