package dev.csilman.staminabar;


import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue DEFAULT_STAMINA = BUILDER
            .comment("Default starting stamina for players (doesn't change existing players)")
            .defineInRange("defaultStamina", 0.0d, 0, Double.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue DEFAULT_MAX_STAMINA = BUILDER
            .comment("Default starting max stamina for players (doesn't change existing players)")
            .defineInRange("defaultMaxStamina", 100.0d, 0, Double.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();
}
