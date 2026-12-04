package dev.csilman.staminabar.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.dataattachment.AccessoryStaminaData;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class DebugPrintStaminaCommandServer {

    public DebugPrintStaminaCommandServer(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(StaminaBarMod.MOD_ID)
                        .requires(commandSourceStack -> commandSourceStack.hasPermission(Commands.LEVEL_ALL))
                        .then(Commands.literal("debug")
                                .then(Commands.literal("server")
                                        .executes(this::execute))));
    }

    private int execute(CommandContext<CommandSourceStack> commandSourceStackCommandContext) throws CommandSyntaxException {
        ServerPlayer player = commandSourceStackCommandContext.getSource().getPlayerOrException();

        StaminaData stats = player.getData(ModData.STAMINA_DATA);
        AccessoryStaminaData accessoryStats = player.getData(ModData.ACCESSORY_STAMINA_DATA);

        commandSourceStackCommandContext.getSource().sendSuccess(
                () -> Component.literal("[SERVER] Stamina Data = " + stats + " Accessory " + accessoryStats),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

}
