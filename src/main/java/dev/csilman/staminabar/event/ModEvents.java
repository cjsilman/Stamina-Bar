package dev.csilman.staminabar.event;

import dev.csilman.staminabar.ServerConfig;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandServer;
import dev.csilman.staminabar.command.ResetPlayerStaminaStatsCommand;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.PlayerStaminaStatusEnum;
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

        // Stored player data
        StaminaData staminaData = player.getData(ModData.STAMINA_DATA);
        double prevStamina = staminaData.stamina();
        PlayerStaminaStatusEnum prevPlayerStaminaStatus = staminaData.playerStaminaStatus();
        double prevStaminaLevelToAchieveBoosted = staminaData.staminaLevelToAchieveBoosted();
        int staminaRegenDelayCounter = staminaData.regenDelay();
        int staminaBoostedFalloffCounter = staminaData.boostedFallOffCounter();

        // Calculated player data
        double currentStamina = prevStamina;
        PlayerStaminaStatusEnum currentPlayerStaminaStatus = prevPlayerStaminaStatus;
        double currentStaminaLevelToAchieveBoosted = prevStaminaLevelToAchieveBoosted;

        // Attribute data
        double maxStamina = player.getAttributeValue(ModAttributes.MAX_STAMINA);
        double staminaRegen = player.getAttributeValue(ModAttributes.STAMINA_REGEN);
        double staminaDrain = player.getAttributeValue(ModAttributes.STAMINA_DRAIN);
        double staminaRegenDelay = player.getAttributeValue(ModAttributes.STAMINA_REGEN_DELAY);
        double staminaRecoverPercent = player.getAttributeValue(ModAttributes.STAMINA_RECOVER_PERCENT);
        double staminaBoostCalculationPercent = player.getAttributeValue(ModAttributes.STAMINA_BOOST_CALCULATION_PERCENT);
        double staminaBoostedFalloffDelay = player.getAttributeValue(ModAttributes.STAMINA_BOOST_FALLOFF_DELAY);

        // STAMINA DRAIN, DELAY, REGENERATION
        if (player.isSprinting() && (!player.isPassenger()) && (!player.isFallFlying())) {
            // Remove stamina and set status
            currentStamina -= staminaDrain;
            currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Normal;

            // Reset regen delay counter to prepare for stopping sprint
            staminaRegenDelayCounter = (int) staminaRegenDelay;

            // Track if you reach boosted status
            if (currentStamina < currentStaminaLevelToAchieveBoosted){
                currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Boosting;
                staminaBoostedFalloffCounter = (int) staminaBoostedFalloffDelay;
            }

        } else if (staminaRegenDelayCounter > 0) {
            // Handles giving a "buffer" period of no stamina regen after you stop sprinting
            staminaRegenDelayCounter--;

            if (staminaBoostedFalloffCounter > 0)
            {
                // Want to maintain boosted stamina status
                currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Boosting;
                staminaBoostedFalloffCounter -= 1;
            } else {
                if (currentPlayerStaminaStatus != PlayerStaminaStatusEnum.Exhausted) {
                    // Moving out of exhausted should only happen in exhausted determination
                    currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Normal;
                    currentStaminaLevelToAchieveBoosted = currentStamina-(maxStamina*staminaBoostCalculationPercent);
                }
            }
        }
        else {
            // Regen stamina every tick
            currentStamina += staminaRegen;

            if (currentPlayerStaminaStatus != PlayerStaminaStatusEnum.Exhausted ) {
                if (staminaBoostedFalloffCounter > 0)
                {
                    staminaBoostedFalloffCounter -= 1;
                } else {
                    currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Normal;
                    currentStaminaLevelToAchieveBoosted = currentStamina-(maxStamina*staminaBoostCalculationPercent);
                }
            } else {
                // Skip determining regen and let exhausted determination below decide when "exhaustion" is over
                currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Exhausted;
            }
        }
        currentStamina = Mth.clamp(currentStamina, 0, maxStamina);


        // EXHAUSTION DETERMINATION
        if (currentStamina <= 0.0d) {
            currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Exhausted;
            if (currentPlayerStaminaStatus != staminaData.playerStaminaStatus()) {
                // Newly exhausted, start counter
                staminaRegenDelayCounter = (int) staminaRegenDelay * ServerConfig.EXHAUSTED_REGEN_DELAY_SCALE.getAsInt();
            }
        } else if (currentPlayerStaminaStatus == PlayerStaminaStatusEnum.Exhausted && currentStamina >= maxStamina * staminaRecoverPercent) {
            // Exit exhaustion
            currentPlayerStaminaStatus = PlayerStaminaStatusEnum.Normal;
        }

        // SPRINT PREVENTION
        if (currentPlayerStaminaStatus == PlayerStaminaStatusEnum.Exhausted && player.isSprinting())
        {
            // Stops current player sprinting
            player.setSprinting(false);
            // Stopping from starting sprinting again is handled by LocalPlayerMixin
        }

        // BOOSTED STATUS CHANGE DETERMINATION
        boolean boostedStatusChanged = ((currentPlayerStaminaStatus == PlayerStaminaStatusEnum.Boosting && staminaData.playerStaminaStatus() != PlayerStaminaStatusEnum.Boosting) // Newly boosted
                                    || (currentPlayerStaminaStatus != PlayerStaminaStatusEnum.Boosting && staminaData.playerStaminaStatus() == PlayerStaminaStatusEnum.Boosting)); // Moved off boosting

        boolean exhaustedStatusChanged = ((currentPlayerStaminaStatus == PlayerStaminaStatusEnum.Exhausted && staminaData.playerStaminaStatus() != PlayerStaminaStatusEnum.Exhausted) // Newly exhausted
                                        || (currentPlayerStaminaStatus != PlayerStaminaStatusEnum.Exhausted && staminaData.playerStaminaStatus() == PlayerStaminaStatusEnum.Exhausted)); // Moved off exhausted

        // APPLY/REMOVE BOOSTED BUFF
        if (ServerConfig.ENABLED_BOOSTED.get() && boostedStatusChanged) {
                if (currentPlayerStaminaStatus == PlayerStaminaStatusEnum.Boosting) {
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

        // UPDATE PLAYER DATA DETERMINATION
        if (currentStamina != staminaData.stamina() || exhaustedStatusChanged
                || staminaRegenDelayCounter != staminaData.regenDelay() || boostedStatusChanged
                || currentStaminaLevelToAchieveBoosted != staminaData.staminaLevelToAchieveBoosted()
                || staminaBoostedFalloffCounter != staminaData.boostedFallOffCounter()) {
            // This is the only thing that causes a network sync between server and client.
            StaminaDataHandler.updateStaminaData(player, currentStamina, staminaRegenDelayCounter, currentPlayerStaminaStatus, currentStaminaLevelToAchieveBoosted, staminaBoostedFalloffCounter);
        } // else maintain same stats
    }

}
