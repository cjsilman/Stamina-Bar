package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record AccessoryStaminaData(double baseMaxStamina, double baseStaminaRegen, double baseStaminaDrain, int baseRegenDelay, double baseRecoverPercent, int baseBoostedFalloffTicks) {

    public static final Codec<AccessoryStaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("base_max_stamina", 0.0d).forGetter(AccessoryStaminaData::baseMaxStamina),
                    Codec.DOUBLE.optionalFieldOf("base_stamina_regen", 0.0d).forGetter(AccessoryStaminaData::baseStaminaRegen),
                    Codec.DOUBLE.optionalFieldOf("base_stamina_drain", 0.0d).forGetter(AccessoryStaminaData::baseStaminaDrain),
                    Codec.INT.optionalFieldOf("base_regen_delay", 0).forGetter(AccessoryStaminaData::baseRegenDelay),
                    Codec.DOUBLE.optionalFieldOf("base_recover_percent", 0.0d).forGetter(AccessoryStaminaData::baseRecoverPercent),
                    Codec.INT.optionalFieldOf("base_boosted_falloff_ticks", 0).forGetter(AccessoryStaminaData::baseBoostedFalloffTicks)
            ).apply(instance, AccessoryStaminaData::new)
    );

    public static final StreamCodec<ByteBuf, AccessoryStaminaData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, AccessoryStaminaData::baseMaxStamina,
                    ByteBufCodecs.DOUBLE, AccessoryStaminaData::baseStaminaRegen,
                    ByteBufCodecs.DOUBLE, AccessoryStaminaData::baseStaminaDrain,
                    ByteBufCodecs.INT, AccessoryStaminaData::baseRegenDelay,
                    ByteBufCodecs.DOUBLE, AccessoryStaminaData::baseRecoverPercent,
                    ByteBufCodecs.INT, AccessoryStaminaData::baseBoostedFalloffTicks,
                    AccessoryStaminaData::new
            );

}
