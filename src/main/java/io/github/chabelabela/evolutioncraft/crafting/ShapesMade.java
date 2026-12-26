package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.KnowledgeChangedEvent;
import io.github.chabelabela.evolutioncraft.tribe.JoinedTribeEvent;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** How often each tribe has finished a shape by hand. Asking works on both sides, on the client only about its own player. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class ShapesMade {
    /** After so many times, the tribe's players can finish it by holding the button. */
    public static final int MASTERED = 3;

    private ShapesMade() {
    }

    private static Map<ResourceKey<KnappingShape>, Integer> all(Player player) {
        // The server never reads the copy on the player, that's only for their own screen
        return player instanceof ServerPlayer serverPlayer
                ? Tribes.of(serverPlayer).getData(CraftingContent.SHAPES_MADE)
                : player.getData(CraftingContent.SHAPES_MADE);
    }

    public static int count(Player player, Holder<KnappingShape> shape) {
        return all(player).getOrDefault(shape.unwrapKey().orElseThrow(), 0);
    }

    /** All shapes together. */
    public static int total(Player player) {
        return all(player).values().stream().mapToInt(count -> count).sum();
    }

    public static boolean isMastered(Player player, Holder<KnappingShape> shape) {
        return count(player, shape) >= MASTERED;
    }

    static void add(ServerPlayer player, Holder<KnappingShape> shape) {
        pool(Tribes.of(player), Map.of(shape.unwrapKey().orElseThrow(), count(player, shape) + 1));
        show(player);
    }

    /** For a shape that both tribes have made, the higher number counts. */
    private static void pool(Tribe tribe, Map<ResourceKey<KnappingShape>, Integer> other) {
        Map<ResourceKey<KnappingShape>, Integer> made = new HashMap<>(tribe.getData(CraftingContent.SHAPES_MADE));
        other.forEach((shape, count) -> made.merge(shape, count, Math::max));
        tribe.setData(CraftingContent.SHAPES_MADE, made);
    }

    private static void show(ServerPlayer player) {
        Tribe tribe = Tribes.of(player);
        tribe.playersOnline(player.level().getServer())
                .forEach(member -> member.setData(CraftingContent.SHAPES_MADE, tribe.getData(CraftingContent.SHAPES_MADE)));
    }

    @SubscribeEvent
    static void poolWhatBothTribesHaveMade(JoinedTribeEvent event) {
        pool(event.tribe(), event.before().getData(CraftingContent.SHAPES_MADE));
        show(event.player());
    }

    @SubscribeEvent
    static void showAfterComingIn(KnowledgeChangedEvent event) {
        show(event.player());
    }
}
