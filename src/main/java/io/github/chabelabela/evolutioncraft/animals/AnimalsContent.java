package io.github.chabelabela.evolutioncraft.animals;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the animals part registers. */
public final class AnimalsContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister<PoiType> PLACES_TO_FIND = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(EvolutionCraft.ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, EvolutionCraft.ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, EvolutionCraft.ID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EvolutionCraft.ID);

    // Bodies
    public static final DeferredHolder<EntityType<?>, EntityType<AnimalBody>> ANIMAL_BODY = ENTITIES.registerEntityType("animal_body", AnimalBody::new, MobCategory.MISC,
            (factory, category) -> EntityType.Builder.of(factory, category).noLootTable().fireImmune().sized(0.9F, 0.7F).clientTrackingRange(10).updateInterval(2));
    static final Supplier<SoundEvent> CUTTING = sound("cutting");
    static final Supplier<SoundEvent> SKINNED = sound("skinned");
    static final Supplier<SoundEvent> CUT = sound("cut");
    static final Supplier<SoundEvent> BROKEN = sound("broken");

    // Blood
    public static final DeferredBlock<BloodBlock> BLOOD = BLOCKS.registerBlock("blood", BloodBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .sound(BlockSoundSets.HONEY_BLOCK)
            .replaceable()
            .noCollision()
            .instabreak()
            .noLootTable()
            .pushReaction(PushReaction.POPPED));
    static final Supplier<BlockEntityType<Blood>> BLOOD_ENTITY = BLOCK_ENTITIES.register("blood", () -> new BlockEntityType<>(Blood::new, BLOOD.get()));
    /** So that Minecraft notes where it is, and wolves can find it. */
    static final DeferredHolder<PoiType, PoiType> BLOODY_GROUND = PLACES_TO_FIND.register("blood",
            () -> new PoiType(Set.copyOf(BLOOD.get().getStateDefinition().getPossibleStates()), 0, 1));

    // Mammoths
    public static final DeferredHolder<EntityType<?>, EntityType<Mammoth>> MAMMOTH = ENTITIES.registerEntityType("mammoth", Mammoth::new, MobCategory.CREATURE,
            (factory, category) -> EntityType.Builder.of(factory, category).sized(2.6F, 3.4F).eyeHeight(2.9F).clientTrackingRange(10));
    public static final DeferredItem<SpawnEggItem> MAMMOTH_SPAWN_EGG = ITEMS.registerItem("mammoth_spawn_egg", SpawnEggItem::new,
            () -> new Item.Properties().spawns(MAMMOTH.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG));
    public static final DeferredItem<Item> MAMMOTH_TUSK = ITEMS.registerSimpleItem("mammoth_tusk");
    static final Supplier<SoundEvent> MAMMOTH_AMBIENT = sound("mammoth.ambient");
    static final Supplier<SoundEvent> MAMMOTH_WARNING = sound("mammoth.warning");
    static final Supplier<SoundEvent> MAMMOTH_HURT = sound("mammoth.hurt");
    static final Supplier<SoundEvent> MAMMOTH_DEATH = sound("mammoth.death");
    static final Supplier<SoundEvent> MAMMOTH_STEP = sound("mammoth.step");

    // Hides
    public static final Supplier<DataComponentType<Fur>> FUR = COMPONENTS.registerComponentType("fur", builder -> builder
            .persistent(Fur.CODEC)
            .networkSynchronized(Fur.STREAM_CODEC));
    public static final DeferredItem<Item> RAW_HIDE = ITEMS.registerSimpleItem("raw_hide");
    public static final DeferredItem<Item> SCRAPED_HIDE = ITEMS.registerSimpleItem("scraped_hide");
    public static final DeferredBlock<HideRug> HIDE_RUG = BLOCKS.registerBlock("hide_rug", HideRug::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BROWN)
            .sound(BlockSoundSets.WOOL)
            .noCollision()
            .instabreak()
            .noLootTable()
            .pushReaction(PushReaction.POPPED));
    public static final DeferredItem<BlockItem> SMOKED_HIDE = ITEMS.registerItem("smoked_hide", properties -> new BlockItem(HIDE_RUG.get(), properties.useItemDescriptionPrefix()));

    // What's inside. The meat is as good as beef
    public static final DeferredItem<Item> RAW_MEAT = ITEMS.registerSimpleItem("raw_meat", () -> new Item.Properties().food(food(3, 0.3F), illness(0.5F)));
    public static final DeferredItem<Item> COOKED_MEAT = ITEMS.registerSimpleItem("cooked_meat", () -> new Item.Properties().food(food(8, 0.8F)));
    public static final DeferredItem<Item> RAW_INNARDS = ITEMS.registerSimpleItem("raw_innards", () -> new Item.Properties().food(food(2, 0.3F), illness(1)));
    public static final DeferredItem<Item> COOKED_INNARDS = ITEMS.registerSimpleItem("cooked_innards", () -> new Item.Properties().food(food(6, 0.8F)));

    static {
        RECIPES.register("keeps_fur", () -> FurRecipes.Crafting.SERIALIZER);
        RECIPES.register("smoking_keeps_fur", () -> FurRecipes.Smoking.SERIALIZER);
        LOOT_MODIFIERS.register("leaves_a_body", () -> LeavesABody.CODEC);
    }

    private AnimalsContent() {
    }

    private static Supplier<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(EvolutionCraft.id(name)));
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    /** Food that makes you hungry for 30 seconds, this often. */
    public static Consumable illness(float probability) {
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.HUNGER, 600), probability))
                .build();
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        PLACES_TO_FIND.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        SOUNDS.register(modBus);
        COMPONENTS.register(modBus);
        RECIPES.register(modBus);
        LOOT_MODIFIERS.register(modBus);
        modBus.addListener(EntityAttributeCreationEvent.class, event -> event.put(MAMMOTH.get(), Mammoth.createAttributes().build()));
        modBus.addListener(RegisterSpawnPlacementsEvent.class, event -> event.register(MAMMOTH.get(), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mammoth::canLiveHere, RegisterSpawnPlacementsEvent.Operation.REPLACE));
    }
}
