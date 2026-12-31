package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.registries.DeferredItem;

final class FoodTest {
    private static final int BITES = 200;
    private static final TagKey<Item> COOKED_MEAT = TagKey.create(Registries.ITEM, EvolutionCraft.id("cooked_meat"));

    static void rawMeatAndFishAreAGamble(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item raw : List.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT, Items.COD, Items.SALMON, Items.TROPICAL_FISH, AnimalsContent.RAW_MEAT.get())) {
            int hungry = hungryAfter(helper, player, raw);
            helper.assertTrue(hungry > BITES / 4 && hungry < BITES * 3 / 4, hungry + " of " + BITES + " made hungry: " + raw);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void cookedFoodIsSafe(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (Item cooked : List.of(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT, Items.COOKED_COD, Items.COOKED_SALMON,
                AnimalsContent.COOKED_MEAT.get(), AnimalsContent.COOKED_INNARDS.get())) {
            helper.assertValueEqual(hungryAfter(helper, player, cooked), 0, "times it made hungry: " + cooked);
        }
        Players.leaveAndSucceed(helper, player);
    }

    static void rawInnardsAlwaysMakeIll(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        helper.assertValueEqual(hungryAfter(helper, player, AnimalsContent.RAW_INNARDS.get()), BITES, "times they made hungry");
        Players.leaveAndSucceed(helper, player);
    }

    static void meatAndInnardsCanBeCooked(GameTestHelper helper) {
        assertCooks(helper, AnimalsContent.RAW_MEAT.get(), AnimalsContent.COOKED_MEAT.get());
        assertCooks(helper, AnimalsContent.RAW_INNARDS.get(), AnimalsContent.COOKED_INNARDS.get());
        helper.succeed();
    }

    static void tameWolvesEatThemToo(GameTestHelper helper) {
        for (DeferredItem<Item> food : List.of(AnimalsContent.RAW_MEAT, AnimalsContent.COOKED_MEAT, AnimalsContent.RAW_INNARDS, AnimalsContent.COOKED_INNARDS)) {
            helper.assertTrue(food.toStack().is(ItemTags.WOLF_FOOD), "Wolves should eat " + food.getRegisteredName());
        }
        helper.succeed();
    }

    private static void assertCooks(GameTestHelper helper, Item raw, Item cooked) {
        SingleRecipeInput input = new SingleRecipeInput(new ItemStack(raw));
        ItemStack result = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, helper.getLevel()).orElseThrow().value().assemble(input);
        helper.assertTrue(result.is(cooked) && result.is(COOKED_MEAT), raw + " becomes " + result + ", which should count as cooked meat");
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
