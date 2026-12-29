package dev.csilman.staminabar.event;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.csilman.staminabar.ClientConfig;
import dev.csilman.staminabar.ServerConfig;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.attributes.ModAttributes;
import dev.csilman.staminabar.command.DebugPrintStaminaCommandClient;
import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.server.command.ConfigCommand;

import static dev.csilman.staminabar.util.StaminaDataHandler.mapValueToNewRange;

@EventBusSubscriber(modid = StaminaBarMod.MOD_ID, value = Dist.CLIENT)
public class ModClientEvents {

    static final ResourceLocation staminaBarBackgroundDelaySprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_background_delay");
    static final ResourceLocation staminaBarBackgroundSprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_background");
    static final ResourceLocation staminaBarProgressRedSprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_progress_red");
    static final ResourceLocation staminaBarProgressBoostSprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_progress_boost");
    static final ResourceLocation staminaBarProgressSprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_progress");
    static final ResourceLocation staminaBarBoostMarkerSprite = ResourceLocation.fromNamespaceAndPath(StaminaBarMod.MOD_ID, "stamina_bar_marker");

    @SubscribeEvent
    public static void registerCommands(RegisterClientCommandsEvent event) {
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

                    int xPos = guiGraphics.guiWidth() / 2 - (ClientConfig.X_COORD.getAsInt());
                    int yPos = guiGraphics.guiHeight() - ClientConfig.Y_COORD.getAsInt();
                    int textureWidth = 101;
                    int textureHeight = 5;

                    //Component staminaStatusText = Component.literal(staminaData.playerStaminaStatus().getSerializedName());
                    //guiGraphics.drawString(Minecraft.getInstance().font, staminaStatusText, xPos, yPos-7, 0xFFFFFF);

                    // Copied from Minecraft's Gui.class for its experience bar rendering
                    int i = (int)maxStamina;
                    if (i > 0) {
                        int k = (int) mapValueToNewRange(staminaData.stamina(), 0, maxStamina, 0, textureWidth);
                        int markerXPos = (int) mapValueToNewRange(staminaData.staminaLevelToAchieveBoosted(), 0, maxStamina, 0, textureWidth);

                        RenderSystem.enableBlend();

                        // Background
                        switch(staminaData.playerStaminaStatus()) {
                            case Exhausted:
                                guiGraphics.blitSprite(staminaBarBackgroundDelaySprite, xPos, yPos, textureWidth, textureHeight);
                                break;
                            case Boosting:
                            case Normal:
                                guiGraphics.blitSprite(staminaBarBackgroundSprite, xPos, yPos, textureWidth, textureHeight);
                                break;
                        }

                        // Foreground
                        if (k > 0) {
                            switch(staminaData.playerStaminaStatus()) {
                                case Exhausted:
                                    guiGraphics.blitSprite(staminaBarProgressRedSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);
                                    break;
                                case Boosting:
                                    if (ServerConfig.ENABLED_BOOSTED.get()) {
                                        guiGraphics.blitSprite(staminaBarProgressBoostSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);
                                    }
                                    break;
                                case Normal:
                                    guiGraphics.blitSprite(staminaBarProgressSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);

                                    if(player.isSprinting() && !(markerXPos <0) && (ServerConfig.ENABLED_BOOSTED.get()) &&
                                            !(player.isFallFlying() || player.isPassenger())) {
                                        guiGraphics.blitSprite(staminaBarBoostMarkerSprite, xPos+markerXPos-4, yPos-1, 5, 7);
                                    }
                                    break;

                            }
                        }

//                        if (staminaData.exhausted() && staminaData.regenDelay() > 0) {
//                            guiGraphics.blitSprite(staminaBarBackgroundDelaySprite, xPos, yPos, textureWidth, textureHeight);
//                        } else {
//                            guiGraphics.blitSprite(staminaBarBackgroundSprite, xPos, yPos, textureWidth, textureHeight);
//                        }
//
//                        if (k > 0) {
//                            if (staminaData.exhausted())
//                            {
//                                guiGraphics.blitSprite(staminaBarProgressRedSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);
//                            } else if(staminaData.boosted() && ServerConfig.ENABLED_BOOSTED.get()) {
//                                guiGraphics.blitSprite(staminaBarProgressBoostSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);
//                            }
//                            else {
//                                guiGraphics.blitSprite(staminaBarProgressSprite, textureWidth, textureHeight, 0, 0, xPos, yPos, k, 5);
//                            }

                            // Draw boosted icon
//                            if(player.isSprinting() &&
//                                    !(markerXPos <0) &&
//                                    !(staminaData.boosted()) &&
//                                    (ServerConfig.ENABLED_BOOSTED.get()) &&
//                                    !(player.isFallFlying() || player.isPassenger())
//                            ) {
//                                // xPos is adjusted slight left (-4) to make it activate boosted when it hits the center of the sprite
//                                guiGraphics.blitSprite(staminaBarBoostMarkerSprite, xPos+markerXPos-4, yPos-1, 5, 7);
//                            }
//
//                        }
                        RenderSystem.disableBlend();
                    }
                });
    }

}
