package io.github.chabelabela.evolutioncraft.test;

import static io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState.KNOWN;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;

/** Things that are easy to forget when adding a discovery. */
final class ChronicleTest {
    /** Also finds needs that are misspelled, or that go round in a circle. */
    static void everythingCanBeDiscovered(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        List<ResourceKey<Discovery>> possible;
        do {
            possible = all(helper).registryKeySet().stream().filter(discovery -> Knowledge.of(player).canHappen(discovery)).toList();
            possible.forEach(discovery -> Knowledge.learn(player, discovery));
        } while (!possible.isEmpty());
        List<ResourceKey<Discovery>> never = all(helper).registryKeySet().stream()
                .filter(discovery -> Knowledge.of(player).state(discovery) != KNOWN)
                .toList();
        helper.assertValueEqual(never, List.of(), "what nobody can ever discover");
        Players.leaveAndSucceed(helper, player);
    }

    static void everythingHasItsWords(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        all(helper).listElements().forEach(discovery -> {
            List<String> needed = switch (discovery.value().kind()) {
                case HANDS_ON -> List.of("title", "hint", "page");
                case IDEA -> List.of("title", "hint", "idea", "page");
                case FIND, PAGE -> List.of("title", "page");
            };
            for (String which : List.of("title", "hint", "idea", "page")) {
                String key = discovery.key().identifier().toLanguageKey("knowledge", which);
                if (ContentTest.names().has(key) != needed.contains(which)) {
                    missing.add(key);
                }
            }
        });
        helper.assertValueEqual(missing, List.of(), "texts in en_us.json that are missing or never shown");
        helper.succeed();
    }

    static void everythingHasAPicture(GameTestHelper helper) {
        List<String> missing = all(helper).registryKeySet().stream()
                .map(discovery -> discovery.identifier().getPath())
                .filter(name -> ChronicleTest.class.getResource("/assets/evolutioncraft/textures/gui/chronicle/" + name + ".png") == null)
                .toList();
        helper.assertValueEqual(missing, List.of(), "missing pictures");
        helper.succeed();
    }

    static void everythingHasItsOwnPlaceOnTheWall(GameTestHelper helper) {
        List<Integer> places = all(helper).stream().map(Discovery::place).sorted().toList();
        helper.assertValueEqual(places, places.stream().distinct().toList(), "places");
        helper.succeed();
    }

    static void everyHiddenAdvancementBelongsToADiscovery(GameTestHelper helper) {
        List<Identifier> wrong = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .map(advancement -> advancement.id())
                .filter(id -> id.getNamespace().equals(EvolutionCraft.ID))
                .filter(id -> !all(helper).containsKey(id.withPath(path -> path.replaceFirst("^knowledge/", ""))))
                .toList();
        helper.assertValueEqual(wrong, List.of(), "advancements without a discovery");
        helper.succeed();
    }

    static void everyShapeOfStoneBelongsToADiscovery(GameTestHelper helper) {
        List<Identifier> wrong = helper.getLevel().registryAccess().lookupOrThrow(KnappingShape.REGISTRY).stream()
                .flatMap(shape -> Stream.concat(Stream.of(shape.drawnAt()), shape.discovery().stream()))
                .filter(discovery -> !all(helper).containsKey(discovery))
                .map(ResourceKey::identifier).toList();
        helper.assertValueEqual(wrong, List.of(), "discoveries that a shape names but that don't exist");
        helper.succeed();
    }

    static void theStoneAgeHasTwelveDiscoveriesAndThreeFinds(GameTestHelper helper) {
        List<Kind> kinds = all(helper).stream().map(Discovery::kind).toList();
        helper.assertValueEqual(kinds.stream().filter(kind -> kind == Kind.HANDS_ON || kind == Kind.IDEA).count(), 12L, "discoveries");
        helper.assertValueEqual(kinds.stream().filter(kind -> kind == Kind.FIND).count(), 3L, "finds");
        helper.assertValueEqual(all(helper).stream().mapToInt(Discovery::thoughts).sum(), 34, "thoughts for all ideas");
        helper.succeed();
    }

    private static Registry<Discovery> all(GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Discovery.REGISTRY);
    }
}
