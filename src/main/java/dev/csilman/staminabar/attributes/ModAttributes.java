package dev.csilman.staminabar.attributes;

import dev.csilman.staminabar.StaminaBarMod;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModAttributes {

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(
            BuiltInRegistries.ATTRIBUTE, StaminaBarMod.MOD_ID
    );

    public static final Holder<Attribute> MAX_STAMINA = ATTRIBUTES.register(
            "max_stamina",
            () -> new RangedAttribute(
                    "attributes.staminabar.max_stamina",
                    10.0d,
                    1.0d,
                    1024.0d
            ));

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }

}
