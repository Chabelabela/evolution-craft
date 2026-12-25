package io.github.chabelabela.evolutioncraft.knowledge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** Everything the knowledge part registers, and how it's saved and sent. */
public final class KnowledgeContent {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    private static final Codec<ResourceKey<Discovery>> KEY = ResourceKey.codec(Discovery.REGISTRY);
    private static final Codec<SequencedSet<ResourceKey<Discovery>>> KEYS = KEY.listOf().xmap(LinkedHashSet::new, List::copyOf);
    // A list, because a map would forget the order in which the tribe heard them
    private static final Codec<SequencedMap<ResourceKey<Discovery>, Integer>> IDEAS = RecordCodecBuilder.<Map.Entry<ResourceKey<Discovery>, Integer>>create(
            instance -> instance.group(
                            KEY.fieldOf("idea").forGetter(Map.Entry::getKey),
                            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("thoughts").forGetter(Map.Entry::getValue))
                    .apply(instance, Map::entry)).listOf().xmap(KnowledgeContent::inOrder, ideas -> List.copyOf(ideas.entrySet()));
    private static final Codec<TribeKnowledge<ResourceKey<Discovery>>> TRIBE_KNOWLEDGE = RecordCodecBuilder.create(instance -> instance.group(
                    KEYS.fieldOf("known").forGetter(knowledge -> new LinkedHashSet<>(knowledge.known())),
                    IDEAS.fieldOf("ideas").forGetter(TribeKnowledge::ideas))
            .apply(instance, TribeKnowledge::new));
    private static final Codec<TribeView> TRIBE_VIEW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    TRIBE_KNOWLEDGE.fieldOf("knowledge").forGetter(TribeView::knowledge),
                    Codec.INT.fieldOf("members").forGetter(TribeView::members))
            .apply(instance, TribeView::new));

    /** On a tribe: what it knows. */
    static final Supplier<AttachmentType<TribeKnowledge<ResourceKey<Discovery>>>> TRIBE = ATTACHMENTS.register("knowledge",
            () -> AttachmentType.builder(() -> TribeKnowledge.<ResourceKey<Discovery>>nothing())
                    .serialize(TRIBE_KNOWLEDGE.fieldOf("knowledge"))
                    .build());

    /** On a player: what happened to them that the tribe hasn't heard yet. It isn't copied when they die, so it's lost. */
    static final Supplier<AttachmentType<SequencedSet<ResourceKey<Discovery>>>> UNTOLD = ATTACHMENTS.register("untold",
            () -> AttachmentType.<SequencedSet<ResourceKey<Discovery>>>builder(() -> new LinkedHashSet<>())
                    .serialize(KEYS.fieldOf("discoveries"))
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(KEYS))
                    .build());

    /** On a player: what their own screen shows about their tribe. Never saved, the server fills it in. */
    static final Supplier<AttachmentType<TribeView>> TRIBE_VIEW = ATTACHMENTS.register("tribe_view",
            () -> AttachmentType.builder(() -> new TribeView(TribeKnowledge.nothing(), 1))
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(TRIBE_VIEW_CODEC))
                    .build());

    private KnowledgeContent() {
    }

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(Discovery.REGISTRY, Discovery.CODEC, Discovery.CODEC));
    }

    private static <K, V> SequencedMap<K, V> inOrder(List<Map.Entry<K, V>> entries) {
        SequencedMap<K, V> map = new LinkedHashMap<>();
        entries.forEach(entry -> map.put(entry.getKey(), entry.getValue()));
        return map;
    }
}
