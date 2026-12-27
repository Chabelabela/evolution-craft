package io.github.chabelabela.evolutioncraft.animals;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/** What a hide looks like. Each kind is named after its animal, and has its own pictures. PLAIN is for animals that we don't know. */
public enum Fur implements StringRepresentable {
    PLAIN, CAMEL, COW, DONKEY, FOX, GOAT, HORSE, LLAMA, MAMMOTH, MOOSHROOM, MULE, PIG, POLAR_BEAR, SHEEP, WOLF;

    static final Codec<Fur> CODEC = StringRepresentable.fromEnum(Fur::values);
    static final StreamCodec<ByteBuf, Fur> STREAM_CODEC = ByteBufCodecs.idMapper(id -> values()[id], Fur::ordinal);

    public static Fur of(EntityType<?> animal) {
        if (animal == EntityTypes.TRADER_LLAMA) {
            return LLAMA;
        }
        String name = BuiltInRegistries.ENTITY_TYPE.getKey(animal).getPath();
        return Stream.of(values()).filter(fur -> fur.getSerializedName().equals(name)).findAny().orElse(PLAIN);
    }

    public static Fur of(ItemInstance hide) {
        return hide.getOrDefault(AnimalsContent.FUR.get(), PLAIN);
    }

    /** Gives a hide or a piece of clothing this fur. */
    public ItemStack on(ItemStack stack) {
        if (this == PLAIN) {
            return stack;
        }
        stack.set(AnimalsContent.FUR.get(), this);
        Equippable worn = stack.get(DataComponents.EQUIPPABLE);
        if (worn != null) {
            stack.set(DataComponents.EQUIPPABLE, new Equippable(worn.slot(), worn.equipSound(),
                    Optional.of(ResourceKey.create(EquipmentAssets.ROOT_ID, EvolutionCraft.id("hide/" + this.getSerializedName()))),
                    worn.cameraOverlay(), worn.allowedEntities(), worn.dispensable(), worn.swappable(), worn.damageOnHurt(),
                    worn.equipOnInteract(), worn.canBeSheared(), worn.shearingSound()));
        }
        return stack;
    }

    public MutableComponent text() {
        return Component.translatable("fur.evolutioncraft." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
