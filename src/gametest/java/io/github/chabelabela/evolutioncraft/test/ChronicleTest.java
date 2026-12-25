package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;

/** Things that are easy to forget when adding a discovery. */
final class ChronicleTest {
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

    static void everythingHasItsOwnPlaceOnTheWall(GameTestHelper helper) {
        List<Integer> places = all(helper).stream().map(Discovery::place).sorted().toList();
        helper.assertValueEqual(places, places.stream().distinct().toList(), "places");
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
