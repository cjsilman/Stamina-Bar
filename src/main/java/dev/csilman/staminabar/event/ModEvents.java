package dev.csilman.staminabar.event;

import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandServer;
import dev.csilman.staminabar.command.ResetPlayerStaminaStatsCommand;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import dev.csilman.staminabar.util.StaminaDataHandler;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

import java.util.ArrayList;

@EventBusSubscriber(modid = StaminaBarMod.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        new DebugPrintStaminaCommandServer(event.getDispatcher());
        new ResetPlayerStaminaStatsCommand(event.getDispatcher());

        ConfigCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void modifyDefaultAttributes(EntityAttributeModificationEvent event) {
        ArrayList<Holder<Attribute>> attributes = new ArrayList<>();
        attributes.add(ModAttributes.MAX_STAMINA);
        attributes.add(ModAttributes.STAMINA_REGEN);
        attributes.add(ModAttributes.STAMINA_DRAIN);
        attributes.add(ModAttributes.STAMINA_REGEN_DELAY);
        attributes.add(ModAttributes.STAMINA_RECOVER_PERCENT);

        for (Holder<Attribute> attribute : attributes)
        {
            if (!event.has(EntityType.PLAYER, attribute))
            {
                event.add(
                        EntityType.PLAYER,
                        attribute
                );
            }
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnSpawn(PlayerEvent.PlayerLoggedInEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA) || !player.hasData(ModData.ACCESSORY_STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnDimensionChange(final PlayerEvent.PlayerChangedDimensionEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA) || !player.hasData(ModData.ACCESSORY_STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnClone(final PlayerEvent.Clone event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA) || !player.hasData(ModData.ACCESSORY_STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA) || !player.hasData(ModData.ACCESSORY_STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        // TODO Currently no regen delay when stopping sprinting, but there is for exhaust
        // TODO Feels a bit clunky, need to add regen delay to all sprinting instances
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        StaminaData staminaData = player.getData(ModData.STAMINA_DATA);
        double newStamina = staminaData.stamina();
        boolean newExhausted = staminaData.exhausted();
        int newStaminaRegenDelayCounter = staminaData.regenDelay();

        double maxStamina = player.getAttributeValue(ModAttributes.MAX_STAMINA);
        double staminaRegen = player.getAttributeValue(ModAttributes.STAMINA_REGEN);
        double staminaRegenDelay = player.getAttributeValue(ModAttributes.STAMINA_REGEN_DELAY);
        double staminaRecoverPercent = player.getAttributeValue(ModAttributes.STAMINA_RECOVER_PERCENT);

        // STAMINA REGENERATION AND DRAIN
        if (player.isSprinting()) {
            newStamina -= player.getAttributeValue(ModAttributes.STAMINA_DRAIN);
        } else if (newStaminaRegenDelayCounter > 0) {
            newStaminaRegenDelayCounter--;
        }
        else {
            newStamina += staminaRegen;
        }
        newStamina = Mth.clamp(newStamina, 0, maxStamina);


        // EXHAUSTION DETERMINATION
        if (newStamina <= 0.0d) {
            newExhausted = true;
            if (newExhausted != staminaData.exhausted()) {
                // Newly exhausted, start counter
                newStaminaRegenDelayCounter = (int) staminaRegenDelay;
            }
        } else if (newExhausted && newStamina >= maxStamina * staminaRecoverPercent) {
            newExhausted = false;
        }

        // SPRINT PREVENTION
        if (newExhausted && player.isSprinting())
        {
            // Stops current player sprinting
            player.setSprinting(false);
            // Stopping from starting sprinting again is handled by LocalPlayerMixin
        }

        // UPDATE PLAYER DATA DETERMINATION
        if (newStamina != staminaData.stamina() || newExhausted != staminaData.exhausted() || newStaminaRegenDelayCounter != staminaData.regenDelay()) {
            StaminaDataHandler.updateStaminaData(player, newStamina, newStaminaRegenDelayCounter, newExhausted);
        } // else maintain same stat
    }

}
