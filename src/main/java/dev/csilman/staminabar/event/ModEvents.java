package dev.csilman.staminabar.event;

import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandServer;
import dev.csilman.staminabar.util.StaminaDataHandler;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

import java.util.ArrayList;

@EventBusSubscriber(modid = StaminaBarMod.MOD_ID)
public class ModEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        new DebugPrintStaminaCommandServer(event.getDispatcher());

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
        StaminaDataHandler.setDefaultStaminaForPlayer(player);
    }

    @SubscribeEvent
    public static void setPlayerStatsOnDimensionChange(final PlayerEvent.PlayerChangedDimensionEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        StaminaDataHandler.setDefaultStaminaForPlayer(player);
    }

    @SubscribeEvent
    public static void setPlayerStatsOnClone(final PlayerEvent.Clone event) {
        // Only Server Side
        Player player = event.getEntity();
        StaminaDataHandler.setDefaultStaminaForPlayer(player);
    }

    @SubscribeEvent
    public static void setPlayerStatsOnRespawn(final PlayerEvent.PlayerRespawnEvent event) {
        // Only Server Side
        Player player = event.getEntity();
        StaminaDataHandler.setDefaultStaminaForPlayer(player);
    }

}
