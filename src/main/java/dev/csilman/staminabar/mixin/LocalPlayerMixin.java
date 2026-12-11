package dev.csilman.staminabar.mixin;

import dev.csilman.staminabar.dataattachment.ModData;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    //TODO Update mixin to base it off hunger rather than canStartSprinting method
    @Inject(method = "canStartSprinting", at=@At("HEAD"), cancellable = true)
    private void preventSprinting(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer) (Object) (this);
        if (player.getData(ModData.STAMINA_DATA).exhausted()) {
            cir.setReturnValue(false);
        }
    }
}
