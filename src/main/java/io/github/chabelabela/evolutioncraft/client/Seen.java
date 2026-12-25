package io.github.chabelabela.evolutioncraft.client;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/** What the player has already looked at in the Chronicle of this world. Kept on their own computer, the server doesn't need it. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class Seen {
    private static final Codec<DiscoveryState> STATE = ExtraCodecs.legacyEnum(DiscoveryState::valueOf);
    private static final Codec<Map<ResourceKey<Discovery>, DiscoveryState>> STATES =
            Codec.unboundedMap(ResourceKey.codec(Discovery.REGISTRY), STATE).xmap(HashMap::new, states -> states);
    private static final AttachmentType<Map<ResourceKey<Discovery>, DiscoveryState>> TYPE =
            AttachmentType.<Map<ResourceKey<Discovery>, DiscoveryState>>builder(() -> new HashMap<>())
                    .serialize(STATES.fieldOf("states"))
                    .build();

    private Seen() {
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.id("seen"), () -> TYPE);
    }

    static boolean nothing() {
        return states().isEmpty();
    }

    static boolean isNew(ResourceKey<Discovery> discovery, DiscoveryState state) {
        return states().get(discovery) != state;
    }

    static void look(ResourceKey<Discovery> discovery, DiscoveryState state) {
        states().put(discovery, state);
    }

    private static Map<ResourceKey<Discovery>, DiscoveryState> states() {
        return Minecraft.getInstance().getConnection().getSessionData().getData(TYPE);
    }
}
