package io.github.chabelabela.evolutioncraft.world;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * How much time has passed in this world, in ticks. Minecraft's game time doesn't count the hours that everyone sleeps through,
 * and its clock can stand still or go back. This does neither, so it's right for everything that burns, spoils or falls apart.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
public final class PassingTime extends SavedData {
    private static final Codec<PassingTime> CODEC = Codec.LONG.fieldOf("skipped").xmap(PassingTime::new, time -> time.skipped).codec();
    public static final SavedDataType<PassingTime> TYPE = new SavedDataType<>(EvolutionCraft.id("passing_time"), () -> new PassingTime(0), CODEC);

    /** The hours that the clock has jumped over. */
    private long skipped;
    /** How far the clock was ahead of the game time when we last looked. It grows when the clock jumps. Null before the first look. */
    private @Nullable Long ahead;

    private PassingTime(long skipped) {
        this.skipped = skipped;
    }

    public static long now(ServerLevel level) {
        ServerLevel overworld = level.getServer().overworld();
        return overworld.getServer().getDataStorage().computeIfAbsent(TYPE).look(overworld);
    }

    public long look(ServerLevel overworld) {
        this.look(overworld.getDefaultClockTime() - overworld.getGameTime());
        return overworld.getGameTime() + this.skipped;
    }

    private void look(long aheadNow) {
        long jump = this.ahead == null ? -1 : aheadNow - this.ahead;
        if (jump < 0) {
            this.ahead = aheadNow; // the clock was stopped or put back, or this is the first look
        } else if (jump > 1) { // in every tick, the clock is one ahead for a moment
            this.ahead = aheadNow;
            this.skipped += jump;
            this.setDirty();
        }
    }

    /** So that no jump goes unseen. */
    @SubscribeEvent
    static void look(ServerTickEvent.Post event) {
        now(event.getServer().overworld());
    }
}
