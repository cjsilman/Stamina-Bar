package dev.csilman.staminabar.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.dataattachment.AccessoryStaminaData;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class DebugPrintStaminaCommandClient {

    public DebugPrintStaminaCommandClient(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(StaminaBarMod.MOD_ID)
                        .requires(commandSourceStack -> commandSourceStack.hasPermission(Commands.LEVEL_ALL))
                        .then(Commands.literal("debug")
                                .then(Commands.literal("client")
                                        .executes(this::execute))));
    }

    private int execute(CommandContext<CommandSourceStack> commandSourceStackCommandContext) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) return 0;

        StaminaData stats = player.getData(ModData.STAMINA_DATA);
        AccessoryStaminaData accessoryStats = player.getData(ModData.ACCESSORY_STAMINA_DATA);

        commandSourceStackCommandContext.getSource().sendSuccess(
                () -> Component.literal("[CLIENT] Stamina Data = " + stats + " Accessory " + accessoryStats),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

}
