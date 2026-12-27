package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Everything the fire part registers. */
public final class FireContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister<PoiType> PLACES_TO_FIND = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EvolutionCraft.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    public static final DeferredBlock<FirePitBlock> FIRE_PIT = BLOCKS.registerBlock("fire_pit", FirePitBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .sound(BlockSoundSets.STONE)
            .strength(1)
            .lightLevel(FirePitBlock::light)
            .noOcclusion()
            .pushReaction(PushReaction.POPPED));
    public static final DeferredItem<BlockItem> FIRE_PIT_ITEM = ITEMS.registerSimpleBlockItem(FIRE_PIT);
    static final Supplier<BlockEntityType<FirePit>> FIRE_PIT_ENTITY = BLOCK_ENTITIES.register("fire_pit",
            () -> new BlockEntityType<>(FirePit::new, FIRE_PIT.get()));
    static final DeferredHolder<PoiType, PoiType> BURNING = PLACES_TO_FIND.register("burning_fire_pit", () -> firePitsThatAre(Stage.BURNING));
    static final DeferredHolder<PoiType, PoiType> GLOWING = PLACES_TO_FIND.register("glowing_fire_pit", () -> firePitsThatAre(Stage.GLOWING));

    public static final DeferredBlock<SmoulderingLogBlock> SMOULDERING_LOG = BLOCKS.registerBlock("smouldering_log", SmoulderingLogBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLACK)
            .sound(BlockSoundSets.WOOD)
            .strength(2)
            .lightLevel(state -> state.getValue(SmoulderingLogBlock.LIT) ? 8 : 0)
            .noLootTable());
    static final Supplier<BlockEntityType<SmoulderingLog>> SMOULDERING_LOG_ENTITY = BLOCK_ENTITIES.register("smouldering_log",
            () -> new BlockEntityType<>(SmoulderingLog::new, SMOULDERING_LOG.get()));

    public static final Supplier<MenuType<FireMenu>> FIRE_MENU = MENUS.register("fire", () -> new MenuType<>(FireMenu::new, FeatureFlags.DEFAULT_FLAGS));

    static final Supplier<DataComponentType<EmberItem.Life>> EMBER_LIFE = COMPONENTS.registerComponentType("ember_life", builder -> builder
            .persistent(EmberItem.Life.CODEC)
            .networkSynchronized(EmberItem.Life.STREAM_CODEC)
            .ignoreSwapAnimation());
    public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem("ember", EmberItem::new, () -> new Item.Properties().stacksTo(1));

    public static final DeferredItem<FireDrillItem> FIRE_DRILL = ITEMS.registerItem("fire_drill", FireDrillItem::new, () -> new Item.Properties().durability(10));

    private static final Codec<Set<GlobalPos>> PLACES = GlobalPos.CODEC.listOf().xmap(Set::copyOf, List::copyOf);
    /** On a tribe: the fire pits that its players have lit. Some of them may be out by now. */
    static final Supplier<AttachmentType<Set<GlobalPos>>> FIRES = ATTACHMENTS.register("fires",
            () -> AttachmentType.<Set<GlobalPos>>builder(() -> Set.of()).serialize(PLACES.fieldOf("at")).build());
    /** On a tribe: when lightning struck for it, in passing time. */
    static final Supplier<AttachmentType<Long>> LAST_STRIKE = ATTACHMENTS.register("last_strike",
            () -> AttachmentType.<Long>builder(() -> {
                throw new IllegalStateException("Lightning hasn't struck for this tribe yet");
            }).serialize(Codec.LONG.fieldOf("at")).build());

    private static final Codec<Integer> MINUTES = ExtraCodecs.POSITIVE_INT.fieldOf("minutes").codec();
    /** How long an item burns in a fire pit. */
    static final DataMapType<Item, Integer> FUEL = DataMapType.builder(EvolutionCraft.id("fuel"), Registries.ITEM, MINUTES).synced(MINUTES, false).build();

    private FireContent() {
    }

    private static PoiType firePitsThatAre(Stage stage) {
        return new PoiType(FIRE_PIT.get().getStateDefinition().getPossibleStates().stream()
                .filter(state -> state.getValue(FirePitBlock.FIRE) == stage)
                .collect(Collectors.toUnmodifiableSet()), 0, 1);
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        PLACES_TO_FIND.register(modBus);
        MENUS.register(modBus);
        COMPONENTS.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(FUEL));
    }
}
