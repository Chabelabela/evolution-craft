package io.github.chabelabela.evolutioncraft.fire;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;

/** Finds the fires around a place. Minecraft notes where they are, as it does with beds, so nobody has to search every block. */
public final class FirePits {
    private FirePits() {
    }

    public static Optional<BlockPos> nearestBurning(ServerLevel level, BlockPos pos, int radius) {
        return level.getPoiManager().findClosest(FireContent.BURNING::is, pos, radius, PoiManager.Occupancy.ANY);
    }
}
