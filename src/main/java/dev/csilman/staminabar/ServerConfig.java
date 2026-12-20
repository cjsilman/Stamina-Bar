package dev.csilman.staminabar;


import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class ServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA = BUILDER
            .comment("----------------------------------------------")
            .comment("STAMINA PARAMETERS")
            .comment("----------------------------------------------")
            .comment("-======================-\nDefault starting stamina for players (doesn't change existing players)")
            .defineInRange("defaultStamina", 150.0d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_MAX_STAMINA = BUILDER
            .comment("-======================-\nDefault starting max stamina for players (doesn't change existing players)")
            .defineInRange("defaultMaxStamina", 125.0d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA_REGEN = BUILDER
            .comment("-======================-\nDefault starting stamina regen for players (doesn't change existing players)")
            .comment("This determines how fast your stamina regenerates per tick while not sprinting")
            .defineInRange("defaultStaminaRegen", 2.4d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA_DRAIN = BUILDER
            .comment("-======================-\nDefault starting stamina regen for players (doesn't change existing players)")
            .comment("This determines how fast your stamina stains per tick while sprinting")
            .defineInRange("defaultStaminaDrain", 0.5d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.IntValue DEFAULT_REGEN_DELAY = BUILDER
            .comment("-======================-\nRepresents the X amount of ticks required before regen starts after stopping sprinting (doesn't change existing players)")
            .defineInRange("defaultStaminaRegenDelay", 20, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue EXHAUSTED_REGEN_DELAY_SCALE = BUILDER
            .comment("-======================-\ndefaultStaminaRegenDelay * exhaustedRegenDelayScale calculates how long it will take for your stamina to regen when exhausted")
            .defineInRange("exhaustedRegenDelayScale", 3, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA_RECOVER_PERCENT = BUILDER
            .comment("-======================-\nRepresents the % amount of stamina that needs to be recovered inorder to sprint again once totally drained")
            .comment("e.g. If stamina reaches 0 and the value is 0.2, you need to recover 20% stamina to begin sprinting again")
            .comment("Setting this to 0 disables any sort of sprinting delay, allowing you to sprint as soon as you gain more stamina")
            .defineInRange("defaultStaminaRecoverPercent", 0.2d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.BooleanValue ENABLED_BOOSTED = BUILDER
            .comment("-======================-\nEnable 'Boosted' feature which, after a certain period of time running, you gain 'Boosted' status which increases running speed")
            .define("enableBoosted", true);

    public static final ModConfigSpec.DoubleValue DEFAULT_BOOSTED_SPEED_INCREASE = BUILDER
            .comment("-======================-\nDetermines how much your speed is boosted as a percent increase of TOTAL move speed:")
            .comment("e.g. if 0.2 -> TotalMoveSpeed * (1+0.2)")
            .defineInRange("defaultBoostedSpeedIncrease", 0.1d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_BOOSTED_CALCULATION_PERCENT = BUILDER
            .comment("-======================-\nDetermining where the boosted marker lies is calculated as:")
            .comment("currentStamina-(maxStamina*boostedCalculationPercent)")
            .defineInRange("boostedCalculationPercent", 0.2d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.IntValue DEFAULT_BOOSTED_FALLOFF_TICKS = BUILDER
            .comment("-======================-\nAfter boosting end, represents X amount of ticks that boosted stays on before being removed")
            .defineInRange("defaultBoostedFalloffTicks", 10, 0, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();
}
