package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StaminaData(double stamina, int regenDelay, PlayerStaminaStatusEnum playerStaminaStatus, double staminaLevelToAchieveBoosted, int boostedFallOffCounter) {

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("stamina", 0.0d).forGetter(StaminaData::stamina),
                    Codec.INT.optionalFieldOf("regen_delay", 0).forGetter(StaminaData::regenDelay),
                    PlayerStaminaStatusEnum.CODEC.optionalFieldOf("player_stamina_status", PlayerStaminaStatusEnum.Normal).forGetter(StaminaData::playerStaminaStatus),
                    Codec.DOUBLE.optionalFieldOf("stamina_level_to_achieve_boosted", 0.0d).forGetter(StaminaData::staminaLevelToAchieveBoosted),
                    Codec.INT.optionalFieldOf("boosted_fall_off_counter", 0).forGetter(StaminaData::boostedFallOffCounter)
            ).apply(instance, StaminaData::new)
    );

    public static final StreamCodec<ByteBuf, StaminaData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, StaminaData::stamina,
                    ByteBufCodecs.INT, StaminaData::regenDelay,
                    PlayerStaminaStatusEnum.STREAM_CODEC, StaminaData::playerStaminaStatus,
                    ByteBufCodecs.DOUBLE, StaminaData::staminaLevelToAchieveBoosted,
                    ByteBufCodecs.INT, StaminaData::boostedFallOffCounter,
                    StaminaData::new
            );
}
