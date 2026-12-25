package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.world.StartingLand;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

final class StartingLandTest {
    static void aNewWorldStartsInLivableLand(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        ServerLevelData data = wild.getServer().getWorldData().overworldData();
        var event = NeoForge.EVENT_BUS.post(new LevelEvent.CreateSpawnPosition(wild, data));
        helper.assertTrue(event.isCanceled(), "Minecraft still chooses the spawn itself");

        assertClearing(helper, wild, data.getRespawnData().pos());
        helper.assertValueEqual(wild.getGameRules().get(GameRules.RESPAWN_RADIUS), 0, "spread of the players around the spawn");
        helper.succeed();
    }

    /** Most ground in a forest is under trees, so here it really has to search. */
    static void inAForestItFindsAClearing(GameTestHelper helper) {
        ServerLevel wild = Wild.level(helper);
        BlockPos forest = Wild.nearest(wild, biome -> biome.is(Biomes.BIRCH_FOREST));
        for (int spot = 0; spot < 9; spot++) {
            BlockPos center = forest.offset((spot % 3 - 1) * 24, 0, (spot / 3 - 1) * 24);
            assertClearing(helper, wild, StartingLand.findClearing(wild, center).orElseThrow());
        }
        helper.succeed();
    }

    static void withoutStartingLandMinecraftChooses(GameTestHelper helper) {
        helper.assertValueEqual(StartingLand.find(helper.getLevel()), Optional.empty(), "start in a world that is all desert");
        helper.succeed();
    }

    private static void assertClearing(GameTestHelper helper, ServerLevel wild, BlockPos start) {
        helper.assertTrue(wild.getBiome(start).is(StartingLand.TAG), "The start is in " + wild.getBiome(start).getRegisteredName());
        for (BlockPos column : BlockPos.betweenClosed(start.offset(-2, 0, -2), start.offset(2, 0, 2))) {
            wild.getChunk(column);
            BlockPos top = wild.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
            helper.assertTrue(Math.abs(top.getY() - start.getY()) <= 1, "Something high at " + top.toShortString());
            helper.assertTrue(wild.getBlockState(top.below()).is(BlockTags.SUBSTRATE_OVERWORLD), "No earth at " + top.toShortString());
        }
    }
}
