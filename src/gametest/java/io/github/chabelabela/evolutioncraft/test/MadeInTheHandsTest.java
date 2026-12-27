package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.BASKET_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.CORD;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_FLAKE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_KNIFE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.FLINT_SPEAR;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.HAND_AXE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.LOOSE_STONE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.PLANT_FIBRE;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SCRAPER;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.SPEAR_POINT;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_SLAB_ITEM;
import static io.github.chabelabela.evolutioncraft.crafting.CraftingContent.THATCH_STAIRS_ITEM;
import static io.github.chabelabela.evolutioncraft.fire.FireContent.FIRE_DRILL;
import static io.github.chabelabela.evolutioncraft.fire.FireContent.FIRE_PIT_ITEM;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HIDDEN;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.HINTED;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.TOLD;
import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.YOURS;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.FOOT_WRAPS;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_CLOAK;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_HOOD;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.HIDE_LEGGINGS;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.RAW_HIDE;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.SCRAPED_HIDE;
import static io.github.chabelabela.evolutioncraft.survival.SurvivalContent.SMOKED_HIDE;
import static io.github.chabelabela.evolutioncraft.test.Players.assertState;
import static io.github.chabelabela.evolutioncraft.test.Players.discovery;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

final class MadeInTheHandsTest {
    static void everythingInTheSpecCanBeMade(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "bound_stone", "kindling", "hides", "second_skin");
        assertMakes(helper, player, CORD, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
        assertMakes(helper, player, BASKET_ITEM, 1, CORD, CORD, CORD, CORD);
        assertMakes(helper, player, THATCH_ITEM, 1, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE, PLANT_FIBRE);
        assertMakes(helper, player, THATCH_SLAB_ITEM, 4, THATCH_ITEM, THATCH_ITEM);
        assertMakes(helper, player, THATCH_STAIRS_ITEM, 3, THATCH_ITEM, THATCH_ITEM, THATCH_ITEM);
        assertMakes(helper, player, Items.STRAW_BED, 2, THATCH_ITEM, THATCH_ITEM, CORD);
        assertMakes(helper, player, Items.STICK, 4, Items.OAK_LOG, HAND_AXE);
        assertMakes(helper, player, FLINT_KNIFE, 1, FLINT_FLAKE, CORD);
        assertMakes(helper, player, Items.WOODEN_SPEAR, 1, Items.STICK, FLINT_FLAKE);
        assertMakes(helper, player, Items.WOODEN_SPEAR, 1, Items.STICK, FLINT_KNIFE);
        assertMakes(helper, player, FLINT_SPEAR, 1, Items.STICK, SPEAR_POINT, CORD);
        assertMakes(helper, player, FIRE_PIT_ITEM, 1, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE, LOOSE_STONE);
        assertMakes(helper, player, FIRE_DRILL, 1, Items.STICK, Items.STICK, CORD);
        assertMakes(helper, player, SCRAPED_HIDE, 1, RAW_HIDE, SCRAPER);
        assertMakes(helper, player, HIDE_HOOD, 1, SMOKED_HIDE, CORD);
        assertMakes(helper, player, HIDE_CLOAK, 1, SMOKED_HIDE, SMOKED_HIDE, SMOKED_HIDE, CORD);
        assertMakes(helper, player, HIDE_LEGGINGS, 1, SMOKED_HIDE, SMOKED_HIDE, CORD);
        assertMakes(helper, player, FOOT_WRAPS, 1, SMOKED_HIDE, CORD, CORD);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertMakes(GameTestHelper helper, ServerPlayer player, ItemLike result, int count, ItemLike... from) {
        put(player, Stream.of(from).map(ItemStack::new).toArray(ItemStack[]::new));
        ItemStack made = player.inventoryMenu.getResultSlot().getItem();
        helper.assertValueEqual(made.getItem(), result.asItem(), "what " + List.of(from) + " make");
        helper.assertValueEqual(made.getCount(), count, "how many " + made + " they make");
    }

    static void toolsWearInTheGrid(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack axe = HAND_AXE.toStack();
        put(player, new ItemStack(Items.OAK_LOG), axe);
        take(player);
        helper.assertTrue(inGrid(player, 0).isEmpty(), "The log is still there");
        helper.assertValueEqual(inGrid(player, 1).getDamageValue(), 1, "uses lost");

        axe.setDamageValue(axe.getMaxDamage() - 1);
        put(player, new ItemStack(Items.OAK_LOG), axe);
        take(player);
        helper.assertTrue(inGrid(player, 1).isEmpty(), "The axe is still there after its last use");
        Players.leaveAndSucceed(helper, player);
    }

    static void theRecipeBookTakesWornToolsToo(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack axe = HAND_AXE.toStack();
        axe.setDamageValue(5);
        player.getInventory().add(axe);
        player.getInventory().add(new ItemStack(Items.OAK_LOG));
        RecipeHolder<?> sticks = helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, EvolutionCraft.id("sticks"))).orElseThrow();
        player.inventoryMenu.handlePlacement(false, false, sticks, helper.getLevel(), player.getInventory());
        helper.assertValueEqual(player.inventoryMenu.getResultSlot().getItem().getItem(), Items.STICK, "what's in the result slot");
        Players.leaveAndSucceed(helper, player);
    }

    static void twistingCordIsADiscovery(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        ItemStack fibre = PLANT_FIBRE.toStack();
        put(player, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", HIDDEN); // too early, without Sharp Edge

        Players.learn(player, "sharp_edge");
        put(player, fibre, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", HINTED); // that was thatch
        put(player, fibre, fibre, fibre);
        take(player);
        assertState(helper, player, "cord", YOURS);
        Players.leaveAndSucceed(helper, player);
    }

    static void aFlintSpearNeedsTheIdeaThoughtThrough(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        Players.learn(player, "sharp_edge", "hand_axe", "cord");
        assertSpear(helper, player, false);
        Knowledge.discover(player, discovery("bound_stone"));
        assertSpear(helper, player, false);
        Knowledge.tell(player);
        assertState(helper, player, "bound_stone", TOLD);
        assertSpear(helper, player, false);
        Players.learn(player, "bound_stone");
        assertSpear(helper, player, true);
        Players.leaveAndSucceed(helper, player);
    }

    private static void assertSpear(GameTestHelper helper, ServerPlayer player, boolean works) {
        put(player, new ItemStack(Items.STICK), SPEAR_POINT.toStack(), CORD.toStack());
        helper.assertValueEqual(player.inventoryMenu.getResultSlot().hasItem(), works, "whether a spear can be made");
    }

    static void theRecipeBookShowsWhatTheDiscoveriesOpen(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        assertBook(helper, player);
        Knowledge.discover(player, discovery("sharp_edge"));
        assertBook(helper, player, "fire_pit", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
        Knowledge.tell(player);
        Knowledge.discover(player, discovery("hand_axe"));
        assertBook(helper, player, "fire_pit", "sticks", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");

        // Whoever dies before telling has never known how to make sticks
        ServerPlayer after = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
        assertBook(helper, after, "fire_pit", "thatch", "thatch_slab", "thatch_stairs", "wooden_spear");
        Players.leaveAndSucceed(helper, after);
    }

    private static void assertBook(GameTestHelper helper, ServerPlayer player, String... names) {
        List<String> shown = recipes(helper).filter(recipe -> player.getRecipeBook().contains(recipe.id())).map(recipe -> recipe.id().identifier().getPath()).sorted().toList();
        helper.assertValueEqual(shown, List.of(names), "the recipe book");
    }

    static void everyRecipeIsOpenedByOneDiscovery(GameTestHelper helper) {
        List<Identifier> opened = helper.getLevel().registryAccess().lookupOrThrow(Discovery.REGISTRY).stream()
                .flatMap(discovery -> discovery.opens().stream()).map(ResourceKey::identifier).sorted().toList();
        List<Identifier> all = recipes(helper).map(recipe -> recipe.id().identifier()).sorted().toList();
        helper.assertValueEqual(opened, all, "recipes that a discovery opens");
        helper.succeed();
    }

    /** A new recipe says so with a sound otherwise, and a discovery makes no sound. */
    static void noRecipeAnnouncesItself(GameTestHelper helper) {
        List<Identifier> loud = recipes(helper).filter(recipe -> recipe.value().showNotification()).map(recipe -> recipe.id().identifier()).toList();
        helper.assertValueEqual(loud, List.of(), "recipes with a notification");
        helper.succeed();
    }

    private static Stream<RecipeHolder<?>> recipes(GameTestHelper helper) {
        return helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.id().identifier().getNamespace().equals(EvolutionCraft.ID));
    }

    /** Puts one of each into the 2 by 2 grid of the inventory, and takes out what was there before. */
    private static void put(ServerPlayer player, ItemStack... stacks) {
        for (int slot = 0; slot < InventoryMenu.CRAFT_SLOT_COUNT; slot++) {
            player.inventoryMenu.getInputGridSlots().get(slot).set(slot < stacks.length ? stacks[slot].copy() : ItemStack.EMPTY);
        }
    }

    private static ItemStack inGrid(ServerPlayer player, int slot) {
        return player.inventoryMenu.getInputGridSlots().get(slot).getItem();
    }

    /** Clicks on what the grid makes. */
    private static void take(ServerPlayer player) {
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        player.inventoryMenu.clicked(InventoryMenu.RESULT_SLOT, 0, ContainerInput.PICKUP, player);
    }
}
