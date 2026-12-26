package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeChangedEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** What a player can make with what they know. Each discovery lists the recipes that it opens. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Recipes {
    private Recipes() {
    }

    /** What an idea opens can't be made before the tribe has thought it through. Everything else can, because making it is how some discoveries happen. */
    public static boolean canMake(ServerPlayer player, ResourceKey<Recipe<?>> recipe) {
        List<ResourceKey<Discovery>> ideas = player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .filter(discovery -> discovery.value().kind() == Kind.IDEA && discovery.value().opens().contains(recipe))
                .map(discovery -> discovery.key())
                .toList();
        return ideas.isEmpty() || ideas.stream().anyMatch(Knowledge.of(player)::canUse);
    }

    /** The recipe book shows what the player's discoveries open, and nothing else. */
    @SubscribeEvent
    static void fillRecipeBook(KnowledgeChangedEvent event) {
        ServerPlayer player = event.player();
        Set<ResourceKey<Recipe<?>>> open = new HashSet<>();
        Set<ResourceKey<Recipe<?>>> closed = new HashSet<>();
        player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .forEach(discovery -> (Knowledge.of(player).canUse(discovery.key()) ? open : closed).addAll(discovery.value().opens()));
        closed.removeAll(open);
        player.awardRecipes(find(player, open));
        player.resetRecipes(find(player, closed));
    }

    private static List<RecipeHolder<?>> find(ServerPlayer player, Set<ResourceKey<Recipe<?>>> recipes) {
        return recipes.stream().map(player.level().getServer().getRecipeManager()::byKey).<RecipeHolder<?>>flatMap(Optional::stream).toList();
    }
}
