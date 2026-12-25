package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.MapCodec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Everything the world part registers. */
public final class WorldContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, EvolutionCraft.ID);

    // Not block items: later, right-clicking with them does other things than putting them back down
    public static final DeferredItem<Item> LOOSE_STONE_ITEM = ITEMS.registerSimpleItem("loose_stone");
    public static final DeferredItem<Item> RED_OCHRE_ITEM = ITEMS.registerSimpleItem("red_ochre");

    public static final DeferredBlock<LyingBlock> LOOSE_STONE = lying("loose_stone", MapColor.STONE, BlockSoundSets.STONE, Block.column(7, 0, 3));
    public static final DeferredBlock<LyingBlock> LOOSE_FLINT = lying("loose_flint", MapColor.COLOR_GRAY, BlockSoundSets.STONE, Block.column(6, 0, 2));
    public static final DeferredBlock<LyingBlock> FALLEN_BRANCH = lying("fallen_branch", MapColor.WOOD, BlockSoundSets.WOOD, Block.column(12, 0, 2));
    public static final DeferredBlock<LyingBlock> RED_OCHRE = lying("red_ochre", MapColor.COLOR_RED, BlockSoundSets.GRAVEL, Block.column(7, 0, 3));

    public static final DeferredBlock<Block> DARK_EARTH = BLOCKS.registerSimpleBlock("dark_earth",
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.5F).sound(BlockSoundSets.GRAVEL));
    public static final DeferredItem<BlockItem> DARK_EARTH_ITEM = ITEMS.registerSimpleBlockItem(DARK_EARTH);

    static {
        FEATURE_TYPES.register("dark_line", () -> DarkLineFeature.CODEC);
    }

    private WorldContent() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        FEATURE_TYPES.register(modBus);
    }

    private static DeferredBlock<LyingBlock> lying(String name, MapColor color, ResourceKey<BlockSoundSet> sounds, VoxelShape shape) {
        return BLOCKS.registerBlock(name, properties -> new LyingBlock(properties, shape), () -> BlockBehaviour.Properties.of()
                .mapColor(color)
                .sound(sounds)
                .noCollision()
                .instabreak()
                .offsetType(OffsetType.XZ)
                .pushReaction(PushReaction.POPPED));
    }
}
