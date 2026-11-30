package dev.csilman.staminabar.util;

import dev.csilman.staminabar.Config;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

public class StaminaDataHandler {
    public static void setDefaultStaminaForPlayer(Player player) {
        if (!player.hasData(ModData.STAMINA_DATA))
        {
            // Only set to default data when the player doesn't already have something locally stored.
            player.setData(ModData.STAMINA_DATA, new StaminaData(Config.DEFAULT_STAMINA.get(), Config.DEFAULT_MAX_STAMINA.get()));
            syncAttributes(player);
            applyStats(player);
        }
    }

    public static void syncAttributes(Player player) {
        // Syncs player Data Attachment to player Attributes
        StaminaData playerData = player.getData(ModData.STAMINA_DATA);

        Objects.requireNonNull(
                player.getAttribute(ModAttributes.MAX_STAMINA),
                String.format("[%s] Player attribute MAX_STAMINA is null", StaminaBarMod.MOD_ID)
        ).setBaseValue(playerData.baseMaxStamina());
    }

    public static void applyStats(Player player) {
        // Handles any sort of attribute modifiers

    }
}
