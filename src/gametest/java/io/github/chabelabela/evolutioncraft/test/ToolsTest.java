package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;

final class ToolsTest {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    static void usesAndDamageAreThoseOfTheSpec(GameTestHelper helper) {
        assertTool(helper, CraftingContent.FLINT_FLAKE, 20, 2);
        assertTool(helper, CraftingContent.HAND_AXE, 60, 4);
        assertTool(helper, CraftingContent.SCRAPER, 30, 1);
        assertTool(helper, CraftingContent.FLINT_SPEAR, 80, 6);
        helper.succeed();
    }

    private static void assertTool(GameTestHelper helper, DeferredItem<Item> tool, int uses, double damage) {
        ItemStack stack = tool.toStack();
        helper.assertValueEqual(stack.getMaxDamage(), uses, "uses of " + tool.getId());
        helper.assertValueEqual(stack.getAttributeModifiers().compute(Attributes.ATTACK_DAMAGE, 1, EquipmentSlot.MAINHAND), damage, "damage of " + tool.getId());
    }

    static void hittingAnAnimalWearsThem(GameTestHelper helper) {
        ServerPlayer player = Players.join(helper);
        for (DeferredItem<Item> tool : List.of(CraftingContent.FLINT_FLAKE, CraftingContent.HAND_AXE, CraftingContent.SCRAPER)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, tool.toStack());
            player.attack(helper.spawn(EntityTypes.COW, POS));
            helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 1, "uses lost by " + tool.getId());
        }
        Players.leaveAndSucceed(helper, player);
    }
}
