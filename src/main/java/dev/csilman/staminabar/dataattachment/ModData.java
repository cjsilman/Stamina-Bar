package dev.csilman.staminabar.dataattachment;

import dev.csilman.staminabar.StaminaBarMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModData {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(
            NeoForgeRegistries.ATTACHMENT_TYPES, StaminaBarMod.MOD_ID
    );

    public static final Supplier<AttachmentType<StaminaData>> STAMINA_DATA = ATTACHMENT_TYPES.register(
            "stamina_data",
            () -> AttachmentType.builder(() -> new StaminaData(0.0d, 0, false, 0.0d, false, 0))
                    .serialize(StaminaData.CODEC)
                    .sync(StaminaData.STREAM_CODEC)
                    .build()
    );

    public static final Supplier<AttachmentType<AccessoryStaminaData>> ACCESSORY_STAMINA_DATA = ATTACHMENT_TYPES.register(
            "accessory_stamina_data",
            () -> AttachmentType.builder(() -> new AccessoryStaminaData(0.0d, 0.0d, 0.0d, 0, 0.0d, 0))
                    .serialize(AccessoryStaminaData.CODEC)
                    .sync(AccessoryStaminaData.STREAM_CODEC)
                    .build()
    );

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }

}
