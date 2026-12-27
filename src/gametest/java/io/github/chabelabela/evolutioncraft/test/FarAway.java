package io.github.chabelabela.evolutioncraft.test;

import java.util.Comparator;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;

/** For tests that need more room than their own few blocks. */
final class FarAway {
    private static int places;

    private FarAway() {
    }

    /** To a place in the flat world that's far away from all other tests. */
    static BlockPos goThere(GameTestHelper helper, ServerPlayer player) {
        return go(player, helper.getLevel(), helper.absolutePos(BlockPos.ZERO).east(2000 * ++places));
    }

    /** Puts the player on the ground near this place. The land around them loads and comes to life. Returns the block their feet are in. */
    static BlockPos go(ServerPlayer player, ServerLevel level, BlockPos to) {
        BlockPos ground = Wild.ground(level, to, 4).min(Comparator.comparingDouble(pos -> pos.atY(0).distSqr(to.atY(0)))).orElseThrow();
        player.teleportTo(level, ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, Set.of(), 0, 0, true);
        level.getChunkSource().move(player); // a real player's client would say that they've moved
        // In the world of the tests, creatures only move where a ticket says so. This one is good for 300 ticks
        level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(ground), 5);
        return ground;
    }
}
