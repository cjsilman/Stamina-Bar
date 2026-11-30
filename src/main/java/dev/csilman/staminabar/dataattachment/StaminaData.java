package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record StaminaData(double stamina, double maxStamina) {

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("stamina", 0.0d).forGetter(StaminaData::stamina),
                    Codec.DOUBLE.optionalFieldOf("staminaMax", 0.0d).forGetter(StaminaData::maxStamina)
            ).apply(instance, StaminaData::new)
    );
}
