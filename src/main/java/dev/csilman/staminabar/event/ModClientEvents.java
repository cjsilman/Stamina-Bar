package dev.csilman.staminabar.event;

import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

@EventBusSubscriber(modid = StaminaBarMod.MOD_ID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        new DebugPrintStaminaCommandClient(event.getDispatcher());

        ConfigCommand.register(event.getDispatcher());
    }

}
