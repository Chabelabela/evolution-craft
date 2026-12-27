package io.github.chabelabela.evolutioncraft.animals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

/** Recipes like Minecraft's, only that what they make still looks like the animal. */
final class FurRecipes {
    private FurRecipes() {
    }

    /** The fur that most of these have. If two are even, it's the one that comes first. */
    static Fur mostOf(Stream<ItemStack> stacks) {
        Map<Fur, Integer> counts = new LinkedHashMap<>();
        stacks.filter(stack -> stack.has(AnimalsContent.FUR.get())).forEach(stack -> counts.merge(Fur.of(stack), 1, Integer::sum));
        Fur most = Fur.PLAIN;
        for (Map.Entry<Fur, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > counts.getOrDefault(most, 0)) {
                most = entry.getKey();
            }
        }
        return most;
    }

    /** For the crafting grid. */
    record Crafting(ShapelessRecipe recipe) implements CraftingRecipe {
        static final RecipeSerializer<Crafting> SERIALIZER = new RecipeSerializer<>(
                ShapelessRecipe.MAP_CODEC.xmap(Crafting::new, Crafting::recipe),
                ShapelessRecipe.STREAM_CODEC.map(Crafting::new, Crafting::recipe));

        @Override
        public ItemStack assemble(CraftingInput input) {
            return mostOf(input.items().stream()).on(this.recipe.assemble(input));
        }

        @Override
        public boolean matches(CraftingInput input, Level level) {
            return this.recipe.matches(input, level);
        }

        @Override
        public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
            return this.recipe.getRemainingItems(input);
        }

        @Override
        public RecipeSerializer<Crafting> getSerializer() {
            return SERIALIZER;
        }

        @Override
        public CraftingBookCategory category() {
            return this.recipe.category();
        }

        @Override
        public String group() {
            return this.recipe.group();
        }

        @Override
        public boolean showNotification() {
            return this.recipe.showNotification();
        }

        @Override
        public PlacementInfo placementInfo() {
            return this.recipe.placementInfo();
        }

        @Override
        public List<RecipeDisplay> display() {
            return this.recipe.display();
        }
    }

    /** For the stones of a fire pit. */
    static final class Smoking extends CampfireCookingRecipe {
        static final RecipeSerializer<CampfireCookingRecipe> SERIALIZER = new RecipeSerializer<>(
                cookingMapCodec(Smoking::new), cookingStreamCodec(Smoking::new));

        private Smoking(CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
            super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
        }

        @Override
        public ItemStack assemble(SingleRecipeInput input) {
            return Fur.of(input.item()).on(super.assemble(input));
        }

        @Override
        public RecipeSerializer<CampfireCookingRecipe> getSerializer() {
            return SERIALIZER;
        }
    }
}
