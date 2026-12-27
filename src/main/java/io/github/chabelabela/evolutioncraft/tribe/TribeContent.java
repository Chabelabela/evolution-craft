package io.github.chabelabela.evolutioncraft.tribe;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Everything the tribe part registers. */
public final class TribeContent {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    /** On a tribe: where its home is. */
    static final Supplier<AttachmentType<GlobalPos>> HOME = ATTACHMENTS.register("home", () -> AttachmentType.<GlobalPos>builder(() -> {
        throw new IllegalStateException("A tribe without a home has nothing here");
    }).serialize(GlobalPos.CODEC.fieldOf("at")).build());

    private TribeContent() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
