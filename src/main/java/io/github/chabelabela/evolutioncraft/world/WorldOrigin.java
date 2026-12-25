package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** A note in every world made with the mod: the version that made it. Whoever enters a world without it gets a warning. */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class WorldOrigin extends SavedData {
    private static final Codec<WorldOrigin> CODEC = Codec.STRING.fieldOf("made_with").xmap(WorldOrigin::new, WorldOrigin::madeWith).codec();
    private static final SavedDataType<WorldOrigin> TYPE = new SavedDataType<>(EvolutionCraft.id("origin"), WorldOrigin::now, CODEC);

    private final String madeWith;

    private WorldOrigin(String madeWith) {
        this.madeWith = madeWith;
    }

    private static WorldOrigin now() {
        return new WorldOrigin(ModList.get().getModContainerById(EvolutionCraft.ID).orElseThrow().getModInfo().getVersion().toString());
    }

    public String madeWith() {
        return this.madeWith;
    }

    public static boolean isMadeForUs(MinecraftServer server) {
        return server.getDataStorage().get(TYPE) != null;
    }

    @SubscribeEvent
    static void signNewWorld(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD
                && level.getLevelData() instanceof ServerLevelData data && !data.isInitialized()) {
            level.getServer().getDataStorage().computeIfAbsent(TYPE);
        }
    }

    @SubscribeEvent
    static void warnAboutOtherWorlds(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !isMadeForUs(player.level().getServer())) {
            player.sendSystemMessage(Component.translatable("message.evolutioncraft.other_world").withStyle(ChatFormatting.GOLD));
        }
    }
}
