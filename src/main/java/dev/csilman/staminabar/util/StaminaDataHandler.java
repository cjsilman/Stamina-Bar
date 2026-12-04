package dev.csilman.staminabar.util;

import dev.csilman.staminabar.Config;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.dataattachment.AccessoryStaminaData;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

public class StaminaDataHandler {
    public static void setDefaultStaminaForPlayer(Player player) {
        if (!player.hasData(ModData.STAMINA_DATA) || !player.hasData(ModData.ACCESSORY_STAMINA_DATA))
        {
            // Only set to default data when the player doesn't already have something locally stored.
            player.setData(
                    ModData.STAMINA_DATA,
                    new StaminaData(
                            Config.DEFAULT_STAMINA.get(),
                            Config.DEFAULT_MAX_STAMINA.get()
                    )
            );

            player.setData(
                    ModData.ACCESSORY_STAMINA_DATA,
                    new AccessoryStaminaData(
                            Config.DEFAULT_STAMINA_REGEN.get(),
                            Config.DEFAULT_STAMINA_DRAIN.get(),
                            Config.DEFAULT_REGEN_DELAY.get(),
                            Config.DEFAULT_RECOVER_PERCENT.get()
                    )
            );

            syncAttributes(player);
            applyStats(player);
        } else {
            syncAttributes(player);
            applyStats(player);
        }
    }

    public static void updateStaminaData(Player player, double newStaminaValue, double currentMaxStamina) {
        player.setData(ModData.STAMINA_DATA, new StaminaData(newStaminaValue, currentMaxStamina));
    }

    public static void syncAttributes(Player player) {
        // Syncs player Data Attachment to player Attributes
        StaminaData playerData = player.getData(ModData.STAMINA_DATA);
        AccessoryStaminaData accessoryPlayerData = player.getData(ModData.ACCESSORY_STAMINA_DATA);

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.MAX_STAMINA),
                String.format("[%s] Player attribute MAX_STAMINA is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(playerData.baseMaxStamina());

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
    }

    public static void applyStats(Player player) {
        // Handles any sort of attribute modifiers

    }
}
