package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

final class FoodTest {
    private static final int BITES = 200;

    static void rawMeatAndFishAreAGamble(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item raw : List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH)) {
            int hungry = hungryAfter(helper, player, raw);
            helper.assertTrue(hungry > BITES / 4 && hungry < BITES * 3 / 4, hungry + " of " + BITES + " made hungry: " + raw);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void cookedFoodIsSafe(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item cooked : List.of(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_COD, Items.COOKED_SALMON)) {
            helper.assertValueEqual(hungryAfter(helper, player, cooked), 0, "times it made hungry: " + cooked);
        }
        Players.leaveAndSucceed(helper, player);
    }

    private static int hungryAfter(GameTestHelper helper, ServerPlayer player, Item food) {
        int hungry = 0;
        for (int i = 0; i < BITES; i++) {
            new ItemStack(food).finishUsingItem(helper.getLevel(), player);
            if (player.hasEffect(MobEffects.HUNGER)) {
                helper.assertValueEqual(player.getEffect(MobEffects.HUNGER).getDuration(), 600, "ticks of hunger");
                hungry++;
            }
            player.removeAllEffects();
        }
        return hungry;
    }

    static void berriesGrowInPlainsAndForestsToo(GameTestHelper helper) {
        for (ResourceKey<Biome> biome : List.of(Biomes.PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST)) {
            helper.assertTrue(hasBerries(helper, biome), "No berries in " + biome.identifier());
        }
        helper.assertFalse(hasBerries(helper, Biomes.DESERT), "Berries don't grow in the desert");
        helper.succeed();
    }

    private static boolean hasBerries(GameTestHelper helper, ResourceKey<Biome> biome) {
        Holder<Biome> holder = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome);
        return holder.value().getGenerationSettings().features().stream().flatMap(step -> step.stream())
                .anyMatch(feature -> feature.is(EvolutionCraft.id("berries")));
    }
}
