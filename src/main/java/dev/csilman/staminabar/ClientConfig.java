package dev.csilman.staminabar;


import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class ClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue X_COORD = BUILDER
            .comment("----------------------------------------------")
            .comment("GUI CONFIG")
            .comment("----------------------------------------------")
            .comment("")
            .defineInRange("staminaBarXCoordinate", 50, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue Y_COORD = BUILDER
            .comment("")
            .defineInRange("staminaBarYCoordinate", 58, 0, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();
}
