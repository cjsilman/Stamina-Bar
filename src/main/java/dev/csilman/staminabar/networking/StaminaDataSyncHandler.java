package dev.csilman.staminabar.networking;

import dev.csilman.staminabar.dataattachment.StaminaData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StaminaDataSyncHandler implements AttachmentSyncHandler<StaminaData> {

    @Override
    public void write(@NotNull RegistryFriendlyByteBuf registryFriendlyByteBuf, @NotNull StaminaData staminaDataAttachment, boolean initialSync) {
        // Write entire attachment
        StaminaData.STREAM_CODEC.encode(registryFriendlyByteBuf, staminaDataAttachment);
    }

    @Override
    public @Nullable StaminaData read(@NotNull IAttachmentHolder iAttachmentHolder, @NotNull RegistryFriendlyByteBuf registryFriendlyByteBuf, @Nullable StaminaData previousStaminaData) {
        // Read entire attachment
        return StaminaData.STREAM_CODEC.decode(registryFriendlyByteBuf);
    }

    @Override
    public boolean sendToPlayer(@NotNull IAttachmentHolder holder, @NotNull ServerPlayer to) {
        return holder == to;
    }
}
