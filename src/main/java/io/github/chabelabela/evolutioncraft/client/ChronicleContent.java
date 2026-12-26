package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.crafting.KnappingShape;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Kind;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.PlayerKnowledge;
import io.github.chabelabela.evolutioncraft.knowledge.StillNeeded;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** What the Chronicle tells a player right now. The entries are in the order of their places on the wall. */
record ChronicleContent(List<Entry> entries, StillNeeded stillNeeded) {
    static ChronicleContent of(Player player) {
        PlayerKnowledge<ResourceKey<Discovery>> knowledge = Knowledge.of(player);
        List<Entry> entries = player.registryAccess().lookupOrThrow(Discovery.REGISTRY).listElements()
                .map(discovery -> new Entry(discovery.key(), discovery.value(), knowledge.state(discovery.key()),
                        knowledge.tribe().ideas().getOrDefault(discovery.key(), 0), shapes(player, discovery.key())))
                .filter(entry -> entry.state != DiscoveryState.HIDDEN)
                .sorted(Comparator.comparingInt(entry -> entry.discovery.place()))
                .toList();
        return new ChronicleContent(entries, Knowledge.stillNeeded(player));
    }

    private static List<Cells> shapes(Player player, ResourceKey<Discovery> discovery) {
        return player.registryAccess().lookupOrThrow(KnappingShape.REGISTRY).stream()
                .filter(shape -> shape.drawnAt().equals(discovery))
                .map(KnappingShape::cells)
                .toList();
    }

    /** The line at the bottom: what the tribe still needs to end the age. */
    Component needed() {
        List<Component> parts = new ArrayList<>();
        if (this.stillNeeded.discoveries() > 0) {
            parts.add(count("discovery", "discoveries", this.stillNeeded.discoveries()));
        }
        if (this.stillNeeded.handsOnTheWall()) {
            parts.add(Discovery.text(Discovery.HANDS_ON_THE_WALL, "title"));
        }
        if (this.stillNeeded.members() > 0) {
            parts.add(count("member", "members", this.stillNeeded.members()));
        }
        if (this.stillNeeded.handPrint()) {
            parts.add(line("needed.hand_print"));
        }
        return parts.isEmpty() ? Component.empty() : line("needed", ComponentUtils.formatList(parts, Component.literal(", ")));
    }

    private static Component count(String one, String many, int number) {
        return line("needed." + (number == 1 ? one : many), number);
    }

    private static Component line(String name, Object... details) {
        return Component.translatable("screen.evolutioncraft.chronicle." + name, details);
    }

    /** A discovery as it looks to this player, and the shapes of stone that are drawn next to its words. */
    record Entry(ResourceKey<Discovery> key, Discovery discovery, DiscoveryState state, int thoughts, List<Cells> shapes) {
        /** Nothing for a hint, because the name comes with the discovery, and nothing for the first and the last page. */
        @Nullable Component title() {
            return this.state == DiscoveryState.HINTED || this.discovery.kind() == Kind.PAGE ? null : Discovery.text(this.key, "title");
        }

        List<Component> words() {
            List<Component> words = new ArrayList<>();
            switch (this.state) {
                case HIDDEN -> {
                }
                case HINTED -> words.add(Discovery.text(this.key, "hint"));
                case YOURS, TOLD -> {
                    if (this.discovery.kind() == Kind.IDEA) {
                        words.add(Discovery.text(this.key, "idea"));
                    }
                    words.add(line(this.state == DiscoveryState.YOURS ? "yours" : "told"));
                }
                case KNOWN -> words.add(Discovery.text(this.key, "page"));
            }
            return words;
        }

        /** What the narrator reads out. */
        Component spoken() {
            List<Component> all = this.words();
            if (this.title() != null) {
                all.addFirst(this.title());
            }
            return CommonComponents.joinForNarration(all.toArray(Component[]::new));
        }
    }
}
