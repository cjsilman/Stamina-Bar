package dev.csilman.staminabar.dataattachment;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;

public enum PlayerStaminaStatusEnum implements StringRepresentable {
    Boosting("boosting"),
    Exhausted("exhausted"),
    Normal("normal");

    // Neoforge Id Mapper from https://docs.neoforged.net/docs/networking/streamcodecs/
    public static final IntFunction<PlayerStaminaStatusEnum> BY_ID =
            ByIdMap.continuous(
                    PlayerStaminaStatusEnum::ordinal, // Represents ordinal of enumeration constant (i.e. position in enum declaration)
                    PlayerStaminaStatusEnum.values(),
                    ByIdMap.OutOfBoundsStrategy.ZERO
            );

    public final String serializedName;

    PlayerStaminaStatusEnum(String serializedName) {
        this.serializedName = serializedName;
    }

    public static final Codec<PlayerStaminaStatusEnum> CODEC = StringRepresentable.fromEnum(PlayerStaminaStatusEnum::values);

    public static final StreamCodec<ByteBuf, PlayerStaminaStatusEnum> STREAM_CODEC =
            ByteBufCodecs.idMapper(PlayerStaminaStatusEnum.BY_ID, PlayerStaminaStatusEnum::ordinal);

    @Override
    public @NotNull String getSerializedName() {
        return serializedName;
    }
}
