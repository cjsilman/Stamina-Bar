package dev.csilman.staminabar.util;

import dev.csilman.staminabar.Config;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.world.entity.player.Player;

public class StaminaDataHandler {
    public static void setDefaultStaminaForPlayer(Player player) {
        player.setData(ModData.STAMINA_DATA, new StaminaData(Config.DEFAULT_STAMINA.get(), Config.DEFAULT_MAX_STAMINA.get()));
    }
}
