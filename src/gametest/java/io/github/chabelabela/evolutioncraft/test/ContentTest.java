package io.github.chabelabela.evolutioncraft.test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Things that are easy to forget when adding a block or an item. */
final class ContentTest {
    static void everythingHasAName(GameTestHelper helper) {
        JsonObject names = names();
        List<String> missing = Stream.concat(
                        ours(BuiltInRegistries.BLOCK.listElements()).map(block -> block.value().getDescriptionId()),
                        ours(BuiltInRegistries.ITEM.listElements()).map(item -> item.value().getDescriptionId()))
                .filter(key -> !names.has(key))
                .toList();
        helper.assertValueEqual(missing, List.of(), "names missing in en_us.json");
        helper.succeed();
    }

    static void everythingHasAModel(GameTestHelper helper) {
        List<String> missing = Stream.concat(
                        ours(BuiltInRegistries.BLOCK.listElements()).map(block -> "blockstates/" + block.key().identifier().getPath()),
                        ours(BuiltInRegistries.ITEM.listElements()).map(item -> "items/" + item.key().identifier().getPath()))
                .filter(file -> ContentTest.class.getResource("/assets/evolutioncraft/" + file + ".json") == null)
                .toList();
        helper.assertValueEqual(missing, List.of(), "missing model files");
        helper.succeed();
    }

    static void everyBlockDropsSomething(GameTestHelper helper) {
        List<Block> without = ours(BuiltInRegistries.BLOCK.listElements())
                .map(Holder.Reference::value)
                .filter(block -> block != FireContent.SMOULDERING_LOG.get()) // there's nothing left of it but coal dust
                .filter(block -> Block.getDrops(block.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null, null, ItemStack.EMPTY).isEmpty())
                .toList();
        helper.assertValueEqual(without, List.of(), "blocks that drop nothing");
        helper.succeed();
    }

    /** Otherwise it rains through a roof made of it. */
    static void minecraftKnowsWhichBlocksAreSolid(GameTestHelper helper) {
        List<Block> without = ours(BuiltInRegistries.BLOCK.listElements())
                .map(Holder.Reference::value)
                .filter(block -> !block.defaultBlockState().getCollisionShape(helper.getLevel(), helper.absolutePos(BlockPos.ZERO)).isEmpty())
                .filter(block -> !block.defaultBlockState().is(BlockTags.BLOCKS_MOTION_NO_LEAVES))
                .toList();
        helper.assertValueEqual(without, List.of(), "solid blocks missing in minecraft:blocks_motion_no_leaves");
        helper.succeed();
    }

    /** Everything in en_us.json. */
    static JsonObject names() {
        try (var file = ContentTest.class.getResourceAsStream("/assets/evolutioncraft/lang/en_us.json")) {
            return JsonParser.parseReader(new InputStreamReader(file, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static <T> Stream<Holder.Reference<T>> ours(Stream<Holder.Reference<T>> all) {
        return all.filter(entry -> entry.key().identifier().getNamespace().equals(EvolutionCraft.ID));
    }
}
