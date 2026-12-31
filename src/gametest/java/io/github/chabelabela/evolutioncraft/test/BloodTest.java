package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;

/** Spec, section 6: cutting up an animal leaves blood on the ground. */
final class BloodTest {
    private static final BlockPos GROUND = new BlockPos(2, 0, 2);
    private static final BlockPos ON_IT = GROUND.above();

    /** Everybody stands on a floor of grass here, one block higher than usual. */
    private static AnimalBody bodyOnGrass(GameTestHelper helper) {
        BlockPos.betweenClosed(GROUND.offset(-2, 0, -2), GROUND.offset(2, 0, 2)).forEach(pos -> helper.setBlock(pos, Blocks.GRASS_BLOCK));
        return Bodies.of(helper, helper.spawn(EntityTypes.COW, ON_IT));
    }

    private static long blood(GameTestHelper helper) {
        return BlockPos.betweenClosedStream(GROUND.offset(-2, 0, -2), GROUND.offset(2, 2, 2)).filter(pos -> helper.getBlockState(pos).is(AnimalsContent.BLOOD)).count();
    }

    private static void look(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(ON_IT);
        helper.getBlockState(ON_IT).tick(helper.getLevel(), pos, helper.getLevel().getRandom());
    }

    static void everyCutLeavesSome(GameTestHelper helper) {
        AnimalBody body = bodyOnGrass(helper);
        helper.assertValueEqual(blood(helper), 0L, "blood before the first cut");
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.FLINT_KNIFE.toStack());
        Bodies.hold(player, body, 20);
        helper.assertBlockPresent(AnimalsContent.BLOOD.get(), ON_IT);
        Bodies.hold(player, body, 200);
        helper.assertTrue(blood(helper) >= 1 && blood(helper) <= 9, blood(helper) + " blocks of blood");
        Players.leaveAndSucceed(helper, player);
    }

    static void noneInTheAirInWaterOrInAWall(GameTestHelper helper) {
        AnimalBody body = bodyOnGrass(helper);
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.FLINT_KNIFE.toStack());
        for (var place : List.of(Blocks.WATER, Blocks.OAK_FENCE)) {
            BlockPos.betweenClosed(ON_IT.offset(-2, 0, -2), ON_IT.offset(2, 0, 2)).forEach(pos -> helper.setBlock(pos, place));
            body.cutOff(helper.getLevel());
            helper.assertValueEqual(blood(helper), 0L, "blood in " + place);
        }
        BlockPos.betweenClosed(ON_IT.offset(-2, 0, -2), ON_IT.offset(2, 0, 2)).forEach(pos -> helper.setBlock(pos, Blocks.AIR));
        BlockPos.betweenClosed(GROUND.offset(-2, 0, -2), GROUND.offset(2, 0, 2)).forEach(pos -> helper.setBlock(pos, Blocks.AIR));
        body.cutOff(helper.getLevel());
        helper.assertValueEqual(blood(helper), 0L, "blood in the air");
        Players.leaveAndSucceed(helper, player);
    }

    static void goneAfterADay(GameTestHelper helper) {
        bodyOnGrass(helper).cutOff(helper.getLevel());
        look(helper);
        Sky.pass(helper, DayTime.DAY - 100);
        look(helper);
        helper.assertBlockPresent(AnimalsContent.BLOOD.get(), ON_IT);
        Sky.pass(helper, 100);
        look(helper);
        helper.assertBlockPresent(Blocks.AIR, ON_IT);
        helper.succeed();
    }

    static void rainWashesItOff(GameTestHelper helper) {
        Sky.setBiome(helper, Biomes.PLAINS);
        bodyOnGrass(helper).cutOff(helper.getLevel());
        look(helper);
        helper.assertBlockPresent(AnimalsContent.BLOOD.get(), ON_IT);
        helper.assertTrue(helper.getLevel().getBlockTicks().hasScheduledTick(helper.absolutePos(ON_IT), AnimalsContent.BLOOD.get()), "It has to look again by itself");
        Sky.rain(helper, true);
        look(helper);
        Sky.rain(helper, false);
        helper.assertBlockPresent(Blocks.AIR, ON_IT);
        helper.succeed();
    }

    static void aRoofKeepsTheRainAway(GameTestHelper helper) {
        Sky.setBiome(helper, Biomes.PLAINS);
        bodyOnGrass(helper).cutOff(helper.getLevel());
        helper.setBlock(ON_IT.above(3), Blocks.OAK_PLANKS);
        Sky.rain(helper, true);
        look(helper);
        Sky.rain(helper, false);
        helper.assertBlockPresent(AnimalsContent.BLOOD.get(), ON_IT);
        helper.succeed();
    }
}
