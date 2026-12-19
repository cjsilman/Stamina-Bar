package dev.csilman.staminabar.event;

import dev.csilman.staminabar.ServerConfig;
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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

import java.util.ArrayList;
import java.util.Objects;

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
        attributes.add(ModAttributes.STAMINA_BOOST_CALCULATION_PERCENT);
        attributes.add(ModAttributes.STAMINA_BOOST_FALLOFF_DELAY);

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
        if (!player.hasData(ModData.STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnDimensionChange(final PlayerEvent.PlayerChangedDimensionEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnClone(final PlayerEvent.Clone event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void setPlayerStatsOnRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        if (!player.hasData(ModData.STAMINA_DATA)) {
            StaminaDataHandler.setDefaultStaminaForPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        StaminaData staminaData = player.getData(ModData.STAMINA_DATA);
        double newStamina = staminaData.stamina();
        boolean newExhaustedStatus = staminaData.exhausted();
        int newStaminaRegenDelayCounter = staminaData.regenDelay();
        int staminaBoostedFalloffCounter = staminaData.boostedFallOffCounter();
        double staminaLevelToAchieveBoosted = staminaData.staminaLevelToAchieveBoosted();
        boolean newBoostedStatus = staminaData.boosted();

        double maxStamina = player.getAttributeValue(ModAttributes.MAX_STAMINA);
        double staminaRegen = player.getAttributeValue(ModAttributes.STAMINA_REGEN);
        double staminaRegenDelay = player.getAttributeValue(ModAttributes.STAMINA_REGEN_DELAY);
        double staminaRecoverPercent = player.getAttributeValue(ModAttributes.STAMINA_RECOVER_PERCENT);
        double staminaBoostCalculationPercent = player.getAttributeValue(ModAttributes.STAMINA_BOOST_CALCULATION_PERCENT);
        double staminaBoostedFalloffDelay = player.getAttributeValue(ModAttributes.STAMINA_BOOST_FALLOFF_DELAY);

        // STAMINA REGENERATION AND DRAIN
        if (player.isSprinting() && (!player.isPassenger()) && (!player.isFallFlying())) {
            // Drain stamina every tick while sprinting
            newStamina -= player.getAttributeValue(ModAttributes.STAMINA_DRAIN);

            // Reset regen delay counter to prepare for stopping sprint
            newStaminaRegenDelayCounter = (int) staminaRegenDelay;

            // Track if you reach boosted status
            if (newStamina < staminaLevelToAchieveBoosted){
                newBoostedStatus = true;
                staminaBoostedFalloffCounter = (int) staminaBoostedFalloffDelay;
            }

        } else if (newStaminaRegenDelayCounter > 0) {
            // Handles giving a "buffer" period of no stamina regen after you stop sprinting
            newStaminaRegenDelayCounter--;

            if (staminaBoostedFalloffCounter > 0)
            {
                staminaBoostedFalloffCounter -= 1;
            } else {
                newBoostedStatus = false;
                staminaLevelToAchieveBoosted = newStamina-(maxStamina*staminaBoostCalculationPercent);
            }

        }
        else {
            // Regen stamina every tick
            newStamina += staminaRegen;

            if (staminaBoostedFalloffCounter > 0)
            {
                staminaBoostedFalloffCounter -= 1;
            } else {
                newBoostedStatus = false;
                staminaLevelToAchieveBoosted = newStamina-(maxStamina*staminaBoostCalculationPercent);
            }
        }
        newStamina = Mth.clamp(newStamina, 0, maxStamina);


        // EXHAUSTION DETERMINATION
        if (newStamina <= 0.0d) {
            newExhaustedStatus = true;
            if (newExhaustedStatus != staminaData.exhausted()) {
                // Newly exhausted, start counter
                newStaminaRegenDelayCounter = (int) staminaRegenDelay * ServerConfig.EXHAUSTED_REGEN_DELAY_SCALE.getAsInt();
            }
        } else if (newExhaustedStatus && newStamina >= maxStamina * staminaRecoverPercent) {
            newExhaustedStatus = false;
        }

        // SPRINT PREVENTION
        if (newExhaustedStatus && player.isSprinting())
        {
            // Stops current player sprinting
            player.setSprinting(false);
            // Stopping from starting sprinting again is handled by LocalPlayerMixin
        }

        // BOOSTED STATUS CHANGE DETERMINATION
        boolean boostedStatusChanged = newBoostedStatus != staminaData.boosted();

        // APPLY/REMOVE BOOSTED BUFF
        if (ServerConfig.ENABLED_BOOSTED.get()) {
            if (boostedStatusChanged) {
                if (newBoostedStatus) {
                    if (!Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).hasModifier(StaminaDataHandler.BOOSTED_RUN_MOD_ID)) {
                        AttributeModifier runModifier = new AttributeModifier(StaminaDataHandler.BOOSTED_RUN_MOD_ID, ServerConfig.DEFAULT_BOOSTED_SPEED_INCREASE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                        AttributeModifier swimModifier = new AttributeModifier(StaminaDataHandler.BOOSTED_SWIM_MOD_ID, ServerConfig.DEFAULT_BOOSTED_SPEED_INCREASE.get(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                        Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).addOrUpdateTransientModifier(runModifier);
                        Objects.requireNonNull(player.getAttributes().getInstance(NeoForgeMod.SWIM_SPEED)).addOrUpdateTransientModifier(swimModifier);
                    }
                } else {
                    if (Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).hasModifier(StaminaDataHandler.BOOSTED_RUN_MOD_ID) ||
                            Objects.requireNonNull(player.getAttributes().getInstance(NeoForgeMod.SWIM_SPEED)).hasModifier(StaminaDataHandler.BOOSTED_SWIM_MOD_ID)) {
                        // Remove existing modifiers
                        Objects.requireNonNull(player.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).removeModifier(StaminaDataHandler.BOOSTED_RUN_MOD_ID);
                        Objects.requireNonNull(player.getAttributes().getInstance(NeoForgeMod.SWIM_SPEED)).removeModifier(StaminaDataHandler.BOOSTED_SWIM_MOD_ID);
                    }
                }
            }
        }

        // UPDATE PLAYER DATA DETERMINATION
        if (newStamina != staminaData.stamina() || newExhaustedStatus != staminaData.exhausted()
                || newStaminaRegenDelayCounter != staminaData.regenDelay() || boostedStatusChanged
                || staminaLevelToAchieveBoosted != staminaData.staminaLevelToAchieveBoosted()
                || staminaBoostedFalloffCounter != staminaData.boostedFallOffCounter()) {
            // This is the only thing that causes a network sync between server and client.
            StaminaDataHandler.updateStaminaData(player, newStamina, newStaminaRegenDelayCounter, newExhaustedStatus, staminaLevelToAchieveBoosted, newBoostedStatus, staminaBoostedFalloffCounter);
        } // else maintain same stats
    }

}
