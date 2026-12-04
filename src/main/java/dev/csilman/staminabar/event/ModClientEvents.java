package dev.csilman.staminabar.event;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandClient;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.server.command.ConfigCommand;

@EventBusSubscriber(modid = StaminaBarMod.MOD_ID, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        new DebugPrintStaminaCommandClient(event.getDispatcher());

        ConfigCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void registerHUD(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
                ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar"),
                (guiGraphics, deltaTracker) -> {
                    Player player = Minecraft.getInstance().player;
                    if (player == null || player.isCreative() || player.isSpectator()) {
                        return;
                    }

                    StaminaData staminaData = player.getData(ModData.STAMINA_DATA);
                    double maxStamina = player.getAttributeValue(ModAttributes.MAX_STAMINA);

                    if (staminaData.stamina() >= maxStamina) {
                        // Hide bar
                        return;
                    }

                    int x = guiGraphics.guiWidth() / 2 - (15);
                    // Copied from Minecraft's Gui.class for its experience bar rendering
                    int i = (int)maxStamina;
                    if (i > 0) {
                        int k = (int) staminaData.stamina();
                        int y = guiGraphics.guiHeight() - 64 + 3;
                        RenderSystem.enableBlend();
                        guiGraphics.blitSprite(ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "experience_bar_background"), x, y, 100, 5);
                        if (k > 0) {
                            guiGraphics.blitSprite(ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "experience_bar_progress"), 100, 5, 0, 0, x, y, k, 5);
                        }
                        RenderSystem.disableBlend();
                    }
                });
    }

}
