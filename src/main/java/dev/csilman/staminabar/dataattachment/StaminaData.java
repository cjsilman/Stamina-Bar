package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StaminaData(double stamina, double baseMaxStamina, double baseStaminaRegen, double baseStaminaDrain, int baseRegenDelay, double baseRecoverPercent) {

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("stamina", 0.0d).forGetter(StaminaData::stamina),
                    Codec.DOUBLE.optionalFieldOf("base_max_stamina", 0.0d).forGetter(StaminaData::baseMaxStamina),
                    Codec.DOUBLE.optionalFieldOf("base_stamina_regen", 0.0d).forGetter(StaminaData::baseStaminaRegen),
                    Codec.DOUBLE.optionalFieldOf("base_stamina_drain", 0.0d).forGetter(StaminaData::baseStaminaDrain),
                    Codec.INT.optionalFieldOf("regen_delay", 0).forGetter(StaminaData::baseRegenDelay),
                    Codec.DOUBLE.optionalFieldOf("base_recover_percent", 0.0d).forGetter(StaminaData::baseRecoverPercent)
            ).apply(instance, StaminaData::new)
    );
}
