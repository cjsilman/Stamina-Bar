package dev.csilman.staminabar.loot.modifiers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.csilman.staminabar.StaminaBarMod;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class ArmorAttributeLootModifier extends LootModifier {

    public record AttributeRoll(ResourceLocation id, Holder<Attribute> attribute, AttributeModifier.Operation operation, double value, EquipmentSlotGroup slot) {
        public static final Codec<AttributeRoll> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ResourceLocation.CODEC.fieldOf("modifier_id").forGetter(AttributeRoll::id),
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec().fieldOf("attribute").forGetter(AttributeRoll::attribute),
                AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeRoll::operation),
                Codec.DOUBLE.fieldOf("value").forGetter(AttributeRoll::value),
                EquipmentSlotGroup.CODEC.fieldOf("slot").forGetter(AttributeRoll::slot)
        ).apply(inst, AttributeRoll::new));
    }

    public record ArmorCondition(Item item, String itemSuffix, Rarity itemRarity, List<AttributeRoll> attributes) {
        public static final Codec<ArmorCondition> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(ArmorCondition::item),
                Codec.STRING.optionalFieldOf("item_suffix", "").forGetter(ArmorCondition::itemSuffix),
                Rarity.CODEC.optionalFieldOf("item_rarity", null).forGetter(ArmorCondition::itemRarity),
                AttributeRoll.CODEC.listOf().fieldOf("attributes").forGetter(ArmorCondition::attributes)
        ).apply(inst, ArmorCondition::new));
    }

    public static final MapCodec<ArmorAttributeLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            LootModifier.codecStart(inst).and(
                ArmorCondition.CODEC.fieldOf("armor_item_parameters").forGetter(e -> e.armorParameters)
    ).apply(inst, ArmorAttributeLootModifier::new));

    private final ArmorCondition armorParameters;

    protected ArmorAttributeLootModifier(LootItemCondition[] conditionsIn, ArmorCondition armorCondition) {
        super(conditionsIn);
        this.armorParameters = armorCondition;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(@NotNull ObjectArrayList<ItemStack> generatedLoot, @NotNull LootContext lootContext) {


        ItemStack itemStack = new ItemStack(armorParameters.item, 1);

        ItemAttributeModifiers modifiers = itemStack.getAttributeModifiers();

        for (AttributeRoll attribute : armorParameters.attributes) {
            AttributeModifier attributeModifier = new AttributeModifier(attribute.id, attribute.value, attribute.operation);
            modifiers = modifiers.withModifierAdded(attribute.attribute, attributeModifier, attribute.slot);
        }
        itemStack.set(DataComponents.ATTRIBUTE_MODIFIERS, modifiers);

        // Add suffix if exists
        if (!Objects.equals(armorParameters.itemSuffix, "")) {
            itemStack.set(DataComponents.ITEM_NAME, Component.literal(String.format("%s %s", itemStack.getHoverName().getString(), armorParameters.itemSuffix)));
        }

        // Add rarity if it is not the default
        if (armorParameters.itemRarity != null) {
            itemStack.set(DataComponents.RARITY, armorParameters.itemRarity);
        }

        generatedLoot.add(itemStack);

        for (ItemStack item :  generatedLoot) {
            StaminaBarMod.LOGGER.info("Got: " + item.toString());
        }

        StaminaBarMod.LOGGER.info("Apply: " + armorParameters);

        return generatedLoot;
    }

    @Override
    public @NotNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
