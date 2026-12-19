package dev.csilman.staminabar.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.util.StaminaDataHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

public class ResetPlayerStaminaStatsCommand {

    public ResetPlayerStaminaStatsCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal(StaminaBarMod.MOD_ID)
                        .requires(commandSourceStack -> commandSourceStack.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(this::execute))));
    }

    private int execute(CommandContext<CommandSourceStack> commandSourceStackCommandContext) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(commandSourceStackCommandContext, "target");
        StaminaDataHandler.setDefaultStaminaForPlayer(player);

        return Command.SINGLE_SUCCESS;
    }

}
