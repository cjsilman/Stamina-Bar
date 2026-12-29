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
                    "attribute.staminabar.max_stamina",
                    10.0d,
                    1.0d,
                    1024.0d
            ).setSyncable(true));

    public static final Holder<Attribute> STAMINA_REGEN = ATTRIBUTES.register(
            "stamina_regen",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_regen",
                    0.4d,
                    0,
                    1024.0d
            ).setSyncable(true));

    public static final Holder<Attribute> STAMINA_DRAIN = ATTRIBUTES.register(
            "stamina_drain",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_drain",
                    0.5d,
                    0,
                    1024.0d
            ).setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static final Holder<Attribute> STAMINA_REGEN_DELAY = ATTRIBUTES.register(
            "stamina_regen_delay",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_regen_delay",
                    20,
                    0,
                    1024
            ).setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static final Holder<Attribute> STAMINA_RECOVER_PERCENT = ATTRIBUTES.register(
            "stamina_recover_percent",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_recover_percent",
                    20.0d,
                    0,
                    100.0d
            ).setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static final Holder<Attribute> STAMINA_BOOST_CALCULATION_PERCENT = ATTRIBUTES.register(
            "stamina_boost_calculation_percent",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_boost_calculation_percent",
                    0.20d,
                    0,
                    100.0d
            ).setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static final Holder<Attribute> STAMINA_BOOST_FALLOFF_DELAY = ATTRIBUTES.register(
            "stamina_boost_falloff_delay",
            () -> new RangedAttribute(
                    "attribute.staminabar.stamina_boost_falloff_delay",
                    10,
                    0,
                    100.0d
            ).setSentiment(Attribute.Sentiment.NEGATIVE).setSyncable(true));

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }

}
