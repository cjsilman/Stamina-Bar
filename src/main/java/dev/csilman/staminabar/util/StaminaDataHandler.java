package dev.csilman.staminabar.util;

import dev.csilman.staminabar.Config;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.dataattachment.AccessoryStaminaData;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

public class StaminaDataHandler {

    public static final ResourceLocation BOOSTED_RUN_MOD_ID = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "boosted_run_mod_id");
    public static final ResourceLocation BOOSTED_SWIM_MOD_ID = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "boosted_swim_mod_id");

    public static void setDefaultStaminaForPlayer(Player player) {

        // Only set to default data when the player doesn't already have something locally stored.
        player.setData(
                ModData.STAMINA_DATA,
                new StaminaData(
                        Config.DEFAULT_STAMINA.get(),
                        Config.DEFAULT_REGEN_DELAY.get(),
                        false,
                        0.0d,
                        false,
                        Config.DEFAULT_BOOSTED_FALLOFF_TICKS.get()
                )
        );

        player.setData(
                ModData.ACCESSORY_STAMINA_DATA,
                new AccessoryStaminaData(
                        Config.DEFAULT_MAX_STAMINA.get(),
                        Config.DEFAULT_STAMINA_REGEN.get(),
                        Config.DEFAULT_STAMINA_DRAIN.get(),
                        Config.DEFAULT_REGEN_DELAY.get(),
                        Config.DEFAULT_RECOVER_PERCENT.get(),
                        Config.DEFAULT_BOOSTED_FALLOFF_TICKS.get()
                )
        );

        syncAttributes(player);
        applyStats(player);
    }

    public static double mapValueToNewRange(double value, double inMin, double inMax, double outMin, double outMax) {
        return (value - inMin) * (outMax - outMin) / (inMax - inMin) + outMin;
    }

    public static void updateStaminaData(Player player, double newStaminaValue, int regenDelay, boolean exhausted, double staminaLevelToAchieveBoosted, boolean boosted, int boostedFalloffCounter) {
        player.setData(ModData.STAMINA_DATA, new StaminaData(newStaminaValue, regenDelay, exhausted, staminaLevelToAchieveBoosted, boosted, boostedFalloffCounter));
    }

    public static void syncAttributes(Player player) {
        // Syncs player Data Attachment to player Attributes
        AccessoryStaminaData accessoryPlayerData = player.getData(ModData.ACCESSORY_STAMINA_DATA);

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.MAX_STAMINA),
                String.format("[%s] Player attribute MAX_STAMINA is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseMaxStamina());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_REGEN),
                String.format("[%s] Player attribute STAMINA_REGEN is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseStaminaRegen());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_DRAIN),
                String.format("[%s] Player attribute STAMINA_DRAIN is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseStaminaDrain());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_REGEN_DELAY),
                String.format("[%s] Player attribute STAMINA_REGEN_DELAY is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseRegenDelay());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_RECOVER_PERCENT),
                String.format("[%s] Player attribute STAMINA_RECOVER_PERCENT is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseRecoverPercent());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_BOOST_PERCENT),
                String.format("[%s] Player attribute STAMINA_BOOST_PERCENT is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(Config.DEFAULT_BOOSTED_CALCULATION_PERCENT.get());

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.STAMINA_BOOST_FALLOFF_DELAY),
                String.format("[%s] Player attribute STAMINA_BOOST_FALLOFF_DELAY is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(accessoryPlayerData.baseBoostedFalloffTicks());
    }

    public static void applyStats(Player player) {
        // Handles any sort of attribute modifiers

    }
}
