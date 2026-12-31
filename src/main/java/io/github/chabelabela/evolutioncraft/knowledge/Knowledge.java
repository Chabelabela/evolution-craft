package io.github.chabelabela.evolutioncraft.knowledge;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.tribe.JoinedTribeEvent;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** What players and their tribes know, and how it grows. Asking works on both sides, on the client only about its own player. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class Knowledge {
    private Knowledge() {
    }

    public static PlayerKnowledge<ResourceKey<Discovery>> of(Player player) {
        return new PlayerKnowledge<>(discoveries(player)::getValue, player.getData(KnowledgeContent.UNTOLD), tribeView(player).knowledge());
    }

    public static TribeKnowledge<ResourceKey<Discovery>> of(Tribe tribe) {
        return tribe.getData(KnowledgeContent.TRIBE);
    }

    /** What the player's tribe still needs to end the age. */
    public static StillNeeded stillNeeded(Player player) {
        TribeView tribe = tribeView(player);
        int discoveries = (int) discoveries(player).listElements()
                .filter(discovery -> discovery.value().kind() == Kind.HANDS_ON || discovery.value().kind() == Kind.IDEA)
                .filter(discovery -> tribe.knowledge().known().contains(discovery.key()))
                .count();
        // Nobody can paint a hand print yet, that comes in a later step
        return StillNeeded.with(discoveries, tribe.knowledge().known().contains(Discovery.HANDS_ON_THE_WALL), tribe.members(), false);
    }

    /** Something happened to this player. Whether it counts depends on what they know already. */
    public static boolean discover(ServerPlayer player, ResourceKey<Discovery> discovery) {
        if (!of(player).canHappen(discovery)) {
            return false;
        }
        SequencedSet<ResourceKey<Discovery>> untold = new LinkedHashSet<>(player.getData(KnowledgeContent.UNTOLD));
        untold.add(discovery);
        player.setData(KnowledgeContent.UNTOLD, untold);
        player.sendOverlayMessage(Component.translatable("message.evolutioncraft.discovered",
                Discovery.text(discovery, "title"), Component.keybind("key.evolutioncraft.chronicle")));
        NeoForge.EVENT_BUS.post(new KnowledgeChangedEvent(player));
        return true;
    }

    /** What only this player knows, in the order in which it happened to them. */
    public static List<ResourceKey<Discovery>> untold(Player player) {
        PlayerKnowledge<ResourceKey<Discovery>> knowledge = of(player);
        return knowledge.untold().stream().filter(discovery -> knowledge.state(discovery) == DiscoveryState.YOURS).toList();
    }

    /** The player tells the tribe everything it hasn't heard yet. Returns what that was. */
    public static List<ResourceKey<Discovery>> tell(ServerPlayer player) {
        List<ResourceKey<Discovery>> told = untold(player);
        change(player, of(player).tell());
        player.removeData(KnowledgeContent.UNTOLD);
        if (!told.isEmpty()) {
            Component chronicle = Component.keybind("key.evolutioncraft.chronicle");
            Component news = told.size() == 1
                    ? Component.translatable("message.evolutioncraft.told", player.getDisplayName(), Discovery.text(told.getFirst(), "title"), chronicle)
                    : Component.translatable("message.evolutioncraft.told.several", player.getDisplayName(), told.size(), chronicle);
            Tribes.of(player).playersOnline(player.level().getServer()).filter(other -> other != player).forEach(other -> other.sendOverlayMessage(news));
        }
        return told;
    }

    /** The player's tribe thinks about an idea that it has heard. */
    public static void think(ServerPlayer player, ResourceKey<Discovery> idea, int thoughts) {
        change(player, of(player).tribe().think(idea, thoughts, discoveries(player).getValueOrThrow(idea).thoughts()));
    }

    /** The player's tribe knows this from now on, whatever it needs. */
    public static void learn(ServerPlayer player, ResourceKey<Discovery> discovery) {
        change(player, of(player).tribe().learn(discovery));
    }

    private static void change(ServerPlayer player, TribeKnowledge<ResourceKey<Discovery>> knowledge) {
        Tribe tribe = Tribes.of(player);
        tribe.setData(KnowledgeContent.TRIBE, knowledge);
        show(player.level().getServer(), tribe);
        meetTheOthers(player.level().getServer(), tribe);
    }

    /** Whoever isn't alone in their tribe finds that out as soon as they can: when somebody joins, or when they've understood fire. */
    private static void meetTheOthers(MinecraftServer server, Tribe tribe) {
        if (tribe.players().size() > 1) {
            tribe.playersOnline(server).forEach(player -> discover(player, Discovery.OTHERS_LIKE_US));
        }
    }

    private static Registry<Discovery> discoveries(Player player) {
        return player.registryAccess().lookupOrThrow(Discovery.REGISTRY);
    }

    private static TribeView tribeView(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            Tribe tribe = Tribes.of(serverPlayer);
            return new TribeView(of(tribe), tribe.players().size());
        }
        return player.getData(KnowledgeContent.TRIBE_VIEW);
    }

    private static void show(MinecraftServer server, Tribe tribe) {
        tribe.playersOnline(server).forEach(Knowledge::show);
    }

    private static void show(ServerPlayer player) {
        player.setData(KnowledgeContent.TRIBE_VIEW, tribeView(player));
        NeoForge.EVENT_BUS.post(new KnowledgeChangedEvent(player));
    }

    @SubscribeEvent
    static void showAfterLogin(PlayerEvent.PlayerLoggedInEvent event) {
        show(event.getEntity());
    }

    @SubscribeEvent
    static void showAfterDying(PlayerEvent.PlayerRespawnEvent event) {
        show(event.getEntity());
    }

    /** Whoever joins a tribe brings everything their old one knows. */
    @SubscribeEvent
    static void poolWhatBothTribesKnow(JoinedTribeEvent event) {
        MinecraftServer server = event.player().level().getServer();
        event.tribe().setData(KnowledgeContent.TRIBE, of(event.tribe()).pool(of(event.before())));
        show(server, event.tribe());
        show(server, event.before());
        meetTheOthers(server, event.tribe());
    }
}
