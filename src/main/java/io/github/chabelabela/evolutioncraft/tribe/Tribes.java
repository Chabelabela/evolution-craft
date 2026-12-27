package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.common.NeoForge;

/** All tribes of a world. Every player belongs to exactly one, and founds it by coming into the world. */
public final class Tribes extends SavedData {
    private static final Codec<Tribes> CODEC = Tribe.CODEC.listOf().fieldOf("tribes").xmap(Tribes::new, tribes -> tribes.all).codec();
    public static final SavedDataType<Tribes> TYPE = new SavedDataType<>(EvolutionCraft.id("tribes"), () -> new Tribes(List.of()), CODEC);

    private final List<Tribe> all;

    private Tribes(List<Tribe> all) {
        this.all = new ArrayList<>(all);
    }

    private static Tribes in(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    public static Stream<Tribe> all(MinecraftServer server) {
        return in(server).all.stream();
    }

    public static Tribe of(ServerPlayer player) {
        return in(player.level().getServer()).of(player.getUUID());
    }

    public Tribe of(UUID player) {
        return this.all.stream().filter(tribe -> tribe.players.contains(player)).findFirst().orElseGet(() -> {
            Tribe founded = new Tribe(player);
            this.all.add(founded);
            return founded;
        });
    }

    /** Moves a player to another tribe. The one they leave is gone if nobody else belongs to it. */
    public static void join(ServerPlayer player, Tribe tribe) {
        Tribe before = of(player);
        if (before == tribe) {
            return;
        }
        before.players.remove(player.getUUID());
        tribe.players.add(player.getUUID());
        if (before.players.isEmpty()) {
            in(player.level().getServer()).all.remove(before);
        }
        NeoForge.EVENT_BUS.post(new JoinedTribeEvent(player, before, tribe));
    }

    /** Always saved, because other parts change their data on a tribe without telling us. */
    @Override
    public boolean isDirty() {
        return true;
    }
}
