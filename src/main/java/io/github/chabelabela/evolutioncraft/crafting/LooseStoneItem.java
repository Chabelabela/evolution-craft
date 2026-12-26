package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** A loose stone, for striking a flint on the ground. */
final class LooseStoneItem extends Item {
    LooseStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FlintCore core)) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Cells broken = core.aim(player, context.getClickLocation(), context.getClickedFace());
            if (broken.count() > 0) {
                core.strike(serverPlayer, broken);
            } else {
                core.knock(broken);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
