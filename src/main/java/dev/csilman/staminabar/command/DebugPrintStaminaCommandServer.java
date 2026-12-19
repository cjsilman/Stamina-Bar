package dev.csilman.staminabar.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;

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
        double maxStamina = Objects.requireNonNull(player.getAttribute(ModAttributes.MAX_STAMINA)).getValue();
        double staminaRegen = Objects.requireNonNull(player.getAttribute(ModAttributes.STAMINA_REGEN)).getValue();
        double staminaDrain = Objects.requireNonNull(player.getAttribute(ModAttributes.STAMINA_DRAIN)).getValue();
        double staminaRegenDelay = Objects.requireNonNull(player.getAttribute(ModAttributes.STAMINA_REGEN_DELAY)).getValue();
        double staminaRecoverPercent = Objects.requireNonNull(player.getAttribute(ModAttributes.STAMINA_RECOVER_PERCENT)).getValue();
        double boostedFalloffDelay = Objects.requireNonNull(player.getAttribute(ModAttributes.STAMINA_BOOST_FALLOFF_DELAY)).getValue();

        commandSourceStackCommandContext.getSource().sendSuccess(
                () -> Component.literal("[SERVER] Stamina Data = " + stats + " \nAccessory " +
                        "\n Max Stamina: " + maxStamina + "(stamina)" +
                        "\n Stamina Regen: " + staminaRegen + "(stamina)" +
                        "\n Stamina Drain: " + staminaDrain + "(stamina)" +
                        "\n Stamina Regen Delay: " + staminaRegenDelay + "(ticks)" +
                        "\n Stamina Recover Percent: " + staminaRecoverPercent + "(%)" +
                        "\n Boosted Falloff Delay: " + boostedFalloffDelay + "(ticks)"),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

}
