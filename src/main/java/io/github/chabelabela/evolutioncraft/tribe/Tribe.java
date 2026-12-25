package io.github.chabelabela.evolutioncraft.tribe;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

/** Players who belong together and share what they know. Other parts of the mod keep what they need to know about a tribe on it, as attachments. */
public final class Tribe extends AttachmentHolder {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Codec<Tribe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    UUIDUtil.CODEC.listOf().fieldOf("players").forGetter(tribe -> List.copyOf(tribe.players)),
                    CompoundTag.CODEC.fieldOf("data").forGetter(Tribe::writeData))
            .apply(instance, Tribe::new));

    final Set<UUID> players = new LinkedHashSet<>();

    Tribe(UUID founder) {
        this.players.add(founder);
    }

    private Tribe(List<UUID> players, CompoundTag data) {
        this.players.addAll(players);
        try (var problems = new ProblemReporter.ScopedCollector(LOGGER)) {
            this.deserializeAttachments(TagValueInput.create(problems, registries(), data));
        }
    }

    private CompoundTag writeData() {
        try (var problems = new ProblemReporter.ScopedCollector(LOGGER)) {
            var data = TagValueOutput.createWithContext(problems, registries());
            this.serializeAttachments(data);
            return data.buildResult();
        }
    }

    private static RegistryAccess registries() {
        return ServerLifecycleHooks.getCurrentServer().registryAccess();
    }

    /** Everyone who belongs to it, whether they're in the game right now or not. */
    public Set<UUID> players() {
        return Collections.unmodifiableSet(this.players);
    }

    public Stream<ServerPlayer> playersOnline(MinecraftServer server) {
        return this.players.stream().map(server.getPlayerList()::getPlayer).filter(Objects::nonNull);
    }
}
