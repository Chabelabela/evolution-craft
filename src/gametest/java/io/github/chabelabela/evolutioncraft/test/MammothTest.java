package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.animals.Fur;
import io.github.chabelabela.evolutioncraft.animals.Mammoth;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Spec, section 6, "Mammoths". */
final class MammothTest {
    private @Nullable Mammoth first;
    private @Nullable Mammoth near;
    private @Nullable Mammoth far;
    private float health;

    private static Mammoth mammoth(GameTestHelper helper, BlockPos pos) {
        return AnimalsContent.MAMMOTH.get().spawn(helper.getLevel(), pos, EntitySpawnReason.COMMAND);
    }

    private static GameTestSequence whenLoaded(GameTestHelper helper, BlockPos place) {
        return helper.startSequence().thenWaitUntil(() -> helper.assertTrue(helper.getLevel().isPositionEntityTicking(place.north(28)), "The land isn't loaded yet"));
    }

    private static void hurt(GameTestHelper helper, Mammoth mammoth, ServerPlayer player) {
        mammoth.damageCooldownTime = 0; // or it wouldn't feel the second hit in the same moment
        mammoth.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1);
    }

    static void leavesYouAlone(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        MammothTest test = new MammothTest();
        whenLoaded(helper, place)
                .thenExecute(() -> test.first = mammoth(helper, place.north(5)))
                .thenExecuteFor(100, () -> helper.assertTrue(test.first.getTarget() == null && test.first.mood() == Mammoth.Mood.CALM, "It shouldn't be after anybody"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void everyMammothNearbyFightsBack(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        MammothTest test = new MammothTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    test.first = mammoth(helper, place.north(8));
                    test.near = mammoth(helper, place.north(8).east(14));
                    test.far = mammoth(helper, place.north(8).west(19));
                })
                .thenIdle(3) // an animal that has only just appeared doesn't notice who hurts it
                .thenExecute(() -> hurt(helper, test.first, player))
                .thenIdle(5)
                .thenExecute(() -> {
                    helper.assertTrue(test.first.getTarget() == player, "The one that's hurt should fight back");
                    helper.assertTrue(test.near.getTarget() == player, "One that's 14 blocks away should help");
                    helper.assertTrue(test.far.getTarget() == null, "One that's 19 blocks away shouldn't notice");
                    Players.leaveAndSucceed(helper, player);
                });
    }

    static void itWarnsAndThenHitsWhoeverStaysThere(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        MammothTest test = new MammothTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    test.health = player.getHealth();
                    test.first = mammoth(helper, place.north(8));
                })
                .thenIdle(3) // an animal that has only just appeared doesn't notice who hurts it
                .thenExecute(() -> hurt(helper, test.first, player))
                .thenIdle(3)
                .thenExecuteFor(25, () -> {
                    helper.assertValueEqual(test.first.mood(), Mammoth.Mood.WARNING, "what it does");
                    helper.assertValueEqual(player.getHealth(), test.health, "health while it warns");
                })
                .thenWaitUntil(() -> helper.assertTrue(player.getHealth() < test.health, "It hasn't hit yet"))
                .thenExecute(() -> {
                    helper.assertValueEqual(player.getHealth(), test.health - 10, "health after the charge");
                    test.health = player.getHealth();
                })
                .thenExecuteFor(20, () -> helper.assertTrue(player.getHealth() >= test.health, "It should only hit once"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void whoeverStepsAsideIsNotHit(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        MammothTest test = new MammothTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    test.first = mammoth(helper, place.north(10));
                })
                .thenIdle(3) // an animal that has only just appeared doesn't notice who hurts it
                .thenExecute(() -> hurt(helper, test.first, player))
                .thenWaitUntil(() -> helper.assertValueEqual(test.first.mood(), Mammoth.Mood.CHARGING, "what it does"))
                .thenExecute(() -> player.snapTo(player.position().add(4, 0, 0)))
                .thenWaitUntil(() -> helper.assertValueEqual(test.first.mood(), Mammoth.Mood.CALM, "what it does"))
                .thenExecute(() -> {
                    helper.assertValueEqual(player.getHealth(), player.getMaxHealth(), "health");
                    helper.assertTrue(test.first.getZ() > place.getZ(), "It should have run past the player, but it's at " + test.first.position().subtract(Vec3.atBottomCenterOf(place)));
                })
                .thenExecuteFor(30, () -> helper.assertValueEqual(test.first.mood(), Mammoth.Mood.CALM, "what it does while it rests"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }

    static void theirBodiesAreFull(GameTestHelper helper) {
        for (int i = 0; i < 5; i++) {
            AnimalBody body = Bodies.of(helper, AnimalsContent.MAMMOTH.get());
            between(helper, body, "meat", 10, 14, body.pieces().stream().filter(piece -> piece.is(AnimalsContent.RAW_MEAT)).count());
            between(helper, body, "hides", 4, 6, body.pieces().stream().filter(piece -> piece.is(AnimalsContent.RAW_HIDE) && Fur.of(piece) == Fur.MAMMOTH).count());
            between(helper, body, "hides of others", 0, 0, body.pieces().stream().filter(piece -> piece.is(AnimalsContent.RAW_HIDE) && Fur.of(piece) != Fur.MAMMOTH).count());
            between(helper, body, "bones", 4, 6, body.pieces().stream().filter(piece -> piece.is(Items.BONE)).count());
            between(helper, body, "tusks", 2, 2, body.pieces().stream().filter(piece -> piece.is(AnimalsContent.MAMMOTH_TUSK)).count());
            body.discard();
        }
        helper.succeed();
    }

    private static void between(GameTestHelper helper, AnimalBody body, String what, int least, int most, long count) {
        helper.assertTrue(count >= least && count <= most, count + " " + what + " in " + body.pieces());
    }

    static void tooHeavyToDrag(GameTestHelper helper) {
        AnimalBody body = Bodies.of(helper, AnimalsContent.MAMMOTH.get());
        ServerPlayer player = Bodies.joinInFrontOf(helper, body, CraftingContent.CORD.toStack());
        Bodies.click(player, body);
        helper.assertFalse(body.isLeashed(), "Nobody can drag a mammoth");
        helper.assertValueEqual(Players.linesAboveTheHotbar(player), List.of("message.evolutioncraft.too_heavy"), "what the player sees");
        Players.leaveAndSucceed(helper, player);
    }

    static void everybodyWhoHurtItHasHelped(GameTestHelper helper) {
        ServerPlayer hunter = Players.join(helper);
        ServerPlayer helped = Players.join(helper);
        ServerPlayer watched = Players.join(helper);
        ServerPlayer dead = Players.join(helper);
        for (ServerPlayer player : List.of(hunter, helped, watched, dead)) {
            Players.learn(player, "others_like_us", "bound_stone");
        }
        Mammoth mammoth = helper.spawn(AnimalsContent.MAMMOTH.get(), Bodies.PLACE);
        mammoth.setNoAi(true);
        hurt(helper, mammoth, helped);
        hurt(helper, mammoth, dead);
        dead.kill(helper.getLevel());
        // It's still the same mammoth when the world was closed in between
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        mammoth.save(saved);
        mammoth.discard();
        Mammoth again = (Mammoth) EntityType.loadEntityRecursive(saved.buildResult(), helper.getLevel(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), EntityProcessor.NOP);
        helper.getLevel().addFreshEntity(again);
        again.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(hunter), 1000);
        Players.assertState(helper, hunter, "great_beast", DiscoveryState.YOURS);
        Players.assertState(helper, helped, "great_beast", DiscoveryState.YOURS);
        helper.assertFalse(Knowledge.untold(watched).contains(Players.discovery("great_beast")), "Watching isn't helping");
        helper.assertFalse(Knowledge.untold(dead).contains(Players.discovery("great_beast")), "Whoever didn't live to see it can't tell it");
        Players.leaveAndSucceed(helper, hunter, helped, watched, dead);
    }

    static void herdsLiveInTheCold(GameTestHelper helper) {
        for (ResourceKey<Biome> place : List.of(Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.TAIGA, Biomes.GROVE, Biomes.WINDSWEPT_HILLS)) {
            var herds = Wild.herds(helper, place, AnimalsContent.MAMMOTH.get());
            helper.assertValueEqual(herds.size(), 1, "kinds of herds in " + place.identifier());
            helper.assertTrue(herds.getFirst().count().minInclusive() == 2 && herds.getFirst().count().maxInclusive() == 4, "They're " + herds + " in " + place.identifier());
        }
        for (ResourceKey<Biome> place : List.of(Biomes.PLAINS, Biomes.FOREST, Biomes.DESERT, Biomes.SAVANNA)) {
            helper.assertValueEqual(Wild.herds(helper, place, AnimalsContent.MAMMOTH.get()).size(), 0, "kinds of herds in " + place.identifier());
        }
        helper.succeed();
    }

    static void theyCanStandOnGrassAndSnow(GameTestHelper helper) {
        BlockPos ground = new BlockPos(2, 1, 2);
        for (var block : List.of(Blocks.GRASS_BLOCK, Blocks.SNOW_BLOCK, Blocks.STONE)) {
            helper.setBlock(ground, block);
            boolean can = SpawnPlacements.checkSpawnRules(AnimalsContent.MAMMOTH.get(), helper.getLevel(), EntitySpawnReason.CHUNK_GENERATION, helper.absolutePos(ground.above()), helper.getLevel().getRandom());
            helper.assertValueEqual(can, block != Blocks.STONE, "whether they appear on " + block);
        }
        helper.succeed();
    }

    static void theHerdStaysTogether(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        BlockPos place = FarAway.goThere(helper, player);
        MammothTest test = new MammothTest();
        whenLoaded(helper, place)
                .thenExecute(() -> {
                    test.first = mammoth(helper, place.north(26));
                    test.near = mammoth(helper, place.north(4));
                    test.near.setNoAi(true);
                })
                .thenWaitUntil(() -> helper.assertTrue(test.first.distanceTo(test.near) < 17, "It's still " + test.first.distanceTo(test.near) + " blocks away"))
                .thenExecute(() -> Players.leaveAndSucceed(helper, player));
    }
}
