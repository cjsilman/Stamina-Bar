package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StaminaData(double stamina, int regenDelay, boolean exhausted, double staminaLevelToAchieveBoosted, boolean boosted, int boostedFallOffCounter) {
    // This data is expected to update frequently. Better to keep it small?
    // This will hold state based data (current stamina level, current exhausted state, and current regen delay state
    // Accessory stamina data is going to hold base max values for certain parameters.

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("stamina", 0.0d).forGetter(StaminaData::stamina),
                    Codec.INT.optionalFieldOf("regen_delay", 0).forGetter(StaminaData::regenDelay),
                    Codec.BOOL.optionalFieldOf("exhausted", false).forGetter(StaminaData::exhausted),
                    Codec.DOUBLE.optionalFieldOf("stamina_level_to_achieve_boosted", 0.0d).forGetter(StaminaData::staminaLevelToAchieveBoosted),
                    Codec.BOOL.optionalFieldOf("boosted", false).forGetter(StaminaData::boosted),
                    Codec.INT.optionalFieldOf("boosted_fall_off_counter", 0).forGetter(StaminaData::boostedFallOffCounter)
            ).apply(instance, StaminaData::new)
    );

    public static final StreamCodec<ByteBuf, StaminaData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, StaminaData::stamina,
                    ByteBufCodecs.INT, StaminaData::regenDelay,
                    ByteBufCodecs.BOOL, StaminaData::exhausted,
                    ByteBufCodecs.DOUBLE, StaminaData::staminaLevelToAchieveBoosted,
                    ByteBufCodecs.BOOL, StaminaData::boosted,
                    ByteBufCodecs.INT, StaminaData::boostedFallOffCounter,
                    StaminaData::new
            );
}
