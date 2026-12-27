package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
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

    /** The best fire within this distance, or COLD if there's none. */
    public static Stage best(ServerLevel level, BlockPos pos, int radius) {
        if (nearestBurning(level, pos, radius).isPresent()) {
            return Stage.BURNING;
        }
        return level.getPoiManager().getInRange(FireContent.GLOWING::is, pos, radius, PoiManager.Occupancy.ANY).findAny().isPresent()
                ? Stage.GLOWING : Stage.COLD;
    }
}
