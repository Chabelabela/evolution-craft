package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** What players do at a fire pit. */
final class Pits {
    static final BlockPos PIT = new BlockPos(2, 0, 2);

    private Pits() {
    }

    /** A cold fire pit, and a new player next to it. */
    static ServerPlayer joinAtColdPit(GameTestHelper helper) {
        helper.setBlock(PIT, FireContent.FIRE_PIT.get());
        ServerPlayer player = Players.join(helper);
        player.snapTo(helper.absoluteVec(new Vec3(2.5, 0, 0.5)));
        return player;
    }

    static void putIn(GameTestHelper helper, ServerPlayer player, Item item) {
        helper.assertValueEqual(click(helper, player, new ItemStack(item)), 0, item + " left in the hand");
    }

    static void light(GameTestHelper helper, ServerPlayer player) {
        helper.assertValueEqual(click(helper, player, FireContent.EMBER.toStack()), 0, "embers left in the hand");
    }

    /** Right-clicks the fire pit with this. Says how many of it are left. */
    static int click(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        Players.click(helper, player, PIT, new Vec3(0.5, 0.3, 0.5), Direction.UP);
        return player.getMainHandItem().getCount();
    }

    static void lookAt(GameTestHelper helper, ServerPlayer player) {
        player.lookAt(EntityAnchorArgument.Anchor.EYES, helper.absoluteVec(new Vec3(2.5, 0.1, 2.5)));
    }

    static void assertPit(GameTestHelper helper, Stage fire, int wood) {
        helper.assertBlockProperty(PIT, FirePitBlock.FIRE, fire);
        helper.assertBlockProperty(PIT, FirePitBlock.WOOD, wood);
    }
}
