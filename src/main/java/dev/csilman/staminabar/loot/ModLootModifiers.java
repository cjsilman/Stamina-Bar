package dev.csilman.staminabar.loot;

import com.mojang.serialization.MapCodec;
import dev.csilman.staminabar.StaminaBarMod;
import dev.csilman.staminabar.loot.modifiers.ArmorAttributeLootModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, StaminaBarMod.MOD_ID);

    public static final Supplier<MapCodec<ArmorAttributeLootModifier>> ARMOR_ATTRIBUTE_LOOT_MODIFIER =
            GLOBAL_LOOT_MODIFIER_SERIALIZERS.register("armor_attribute_loot_modifier", () -> ArmorAttributeLootModifier.CODEC);

    public static void register(IEventBus eventBus) {
        GLOBAL_LOOT_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
