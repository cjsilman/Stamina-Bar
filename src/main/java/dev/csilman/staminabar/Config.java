package dev.csilman.staminabar;


import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA = BUILDER
            .comment("----------------------------------------------")
            .comment("STAMINA PARAMETERS")
            .comment("----------------------------------------------")
            .comment("Default starting stamina for players (doesn't change existing players)")
            .defineInRange("defaultStamina", 0.0d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_MAX_STAMINA = BUILDER
            .comment("Default starting max stamina for players (doesn't change existing players)")
            .defineInRange("defaultMaxStamina", 100.0d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA_REGEN = BUILDER
            .comment("Default starting stamina regen for players (doesn't change existing players)")
            .comment("This determines how fast your stamina regenerates per tick while not sprinting")
            .defineInRange("defaultStaminaRegen", 0.4d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA_DRAIN = BUILDER
            .comment("Default starting stamina regen for players (doesn't change existing players)")
            .comment("This determines how fast your stamina stains per tick while sprinting")
            .defineInRange("defaultStaminaDrain", 0.5d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.IntValue DEFAULT_REGEN_DELAY = BUILDER
            .comment("Represents the X amount of ticks required before regen starts after stopping sprinting (doesn't change existing players)")
            .defineInRange("defaultStaminaRegenDelay", 200, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue EXHAUSTED_REGEN_DELAY_SCALE = BUILDER
            .comment("defaultStaminaRegenDelay * this calculates how long it will take for your stamina to regen when exhausted")
            .defineInRange("exhaustedRegenDelayScale", 5, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_RECOVER_PERCENT = BUILDER
            .comment("Represents the % amount of stamina that needs to be recovered inorder to sprint again once totally drained")
            .comment("e.g. If stamina reaches 0 and the value is 0.2, you need to recover 20% stamina to begin sprinting again")
            .comment("Setting this to 0 disables any sort of sprinting delay, allowing you to sprint as soon as you gain more stamina")
            .defineInRange("defaultStaminaRecoverPercent", 0.2d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.IntValue X_COORD = BUILDER
            .comment("----------------------------------------------")
            .comment("GUI CONFIG")
            .comment("----------------------------------------------")
            .comment("")
            .defineInRange("staminaBarXCoordinate", 64, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue Y_COORD = BUILDER
            .comment("")
            .defineInRange("staminaBarYCoordinate", 48, 0, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();
}
