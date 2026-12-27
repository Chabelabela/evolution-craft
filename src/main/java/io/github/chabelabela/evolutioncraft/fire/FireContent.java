package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Everything the fire part registers. */
public final class FireContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EvolutionCraft.ID);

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

    static final Supplier<DataComponentType<EmberItem.Life>> EMBER_LIFE = COMPONENTS.registerComponentType("ember_life", builder -> builder
            .persistent(EmberItem.Life.CODEC)
            .networkSynchronized(EmberItem.Life.STREAM_CODEC)
            .ignoreSwapAnimation());
    public static final DeferredItem<EmberItem> EMBER = ITEMS.registerItem("ember", EmberItem::new, () -> new Item.Properties().stacksTo(1));

    private static final Codec<Integer> MINUTES = ExtraCodecs.POSITIVE_INT.fieldOf("minutes").codec();
    /** How long an item burns in a fire pit. */
    static final DataMapType<Item, Integer> FUEL = DataMapType.builder(EvolutionCraft.id("fuel"), Registries.ITEM, MINUTES).synced(MINUTES, false).build();

    private FireContent() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> event.register(FUEL));
    }
}
