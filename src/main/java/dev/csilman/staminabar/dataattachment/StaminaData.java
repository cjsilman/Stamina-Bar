package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StaminaData(double stamina, double baseMaxStamina) {

    public static final Codec<StaminaData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.DOUBLE.optionalFieldOf("stamina", 0.0d).forGetter(StaminaData::stamina),
                    Codec.DOUBLE.optionalFieldOf("base_max_stamina", 0.0d).forGetter(StaminaData::baseMaxStamina)
            ).apply(instance, StaminaData::new)
    );

    public static final StreamCodec<ByteBuf, StaminaData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, StaminaData::stamina,
                    ByteBufCodecs.DOUBLE, StaminaData::baseMaxStamina,
                    StaminaData::new
            );
}
