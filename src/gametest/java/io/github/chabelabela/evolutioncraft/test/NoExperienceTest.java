package io.github.chabelabela.evolutioncraft.test;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

final class NoExperienceTest {
    static void orbsNeverAppear(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        ExperienceOrb.award(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(pos)), 100);
        helper.runAfterDelay(2, () -> {
            helper.assertEntitiesPresent(EntityTypes.EXPERIENCE_ORB, pos, 0, 3);
            helper.succeed();
        });
    }
}
