package dev.csilman.staminabar.mixin;

import dev.csilman.staminabar.dataattachment.ModData;
import dev.csilman.staminabar.dataattachment.PlayerStaminaStatusEnum;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @Inject(method = "hasEnoughFoodToStartSprinting", at=@At("HEAD"), cancellable = true)
    private void preventSprinting(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer) (Object) (this);
        // Copied original and removed food restriction
        cir.setReturnValue(player.isPassenger() || player.mayFly() || !(player.getData(ModData.STAMINA_DATA).playerStaminaStatus() == PlayerStaminaStatusEnum.Exhausted));
    }
}
