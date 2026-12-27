package io.github.chabelabela.evolutioncraft.survival;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the survival part registers. */
public final class SurvivalContent {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EvolutionCraft.ID);

    public static final DeferredItem<Item> RAW_HIDE = ITEMS.registerSimpleItem("raw_hide");
    public static final DeferredItem<Item> SCRAPED_HIDE = ITEMS.registerSimpleItem("scraped_hide");
    public static final DeferredItem<Item> SMOKED_HIDE = ITEMS.registerSimpleItem("smoked_hide");

    /** They protect as well as Minecraft's leather, and wear out as fast. */
    private static final ArmorMaterial HIDE = new ArmorMaterial(5,
            Map.of(ArmorType.HELMET, 1, ArmorType.CHESTPLATE, 3, ArmorType.LEGGINGS, 2, ArmorType.BOOTS, 1),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, 0, 0, tag("repairs_hide_clothes"),
            ResourceKey.create(EquipmentAssets.ROOT_ID, EvolutionCraft.id("hide")));
    public static final DeferredItem<Item> HIDE_HOOD = clothes("hide_hood", ArmorType.HELMET);
    public static final DeferredItem<Item> HIDE_CLOAK = clothes("hide_cloak", ArmorType.CHESTPLATE);
    public static final DeferredItem<Item> HIDE_LEGGINGS = clothes("hide_leggings", ArmorType.LEGGINGS);
    public static final DeferredItem<Item> FOOT_WRAPS = clothes("foot_wraps", ArmorType.BOOTS);

    static {
        LOOT_MODIFIERS.register("hide_instead_of_leather", () -> HideInsteadOfLeather.CODEC);
    }

    private SurvivalContent() {
    }

    private static DeferredItem<Item> clothes(String name, ArmorType type) {
        return ITEMS.registerSimpleItem(name, () -> new Item.Properties().humanoidArmor(HIDE, type));
    }

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, EvolutionCraft.id(name));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        LOOT_MODIFIERS.register(modBus);
    }
}
