package io.github.chabelabela.evolutioncraft.crafting;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** A loose stone, for striking a flint on the ground. */
final class LooseStoneItem extends Item {
    private static final int TICKS_TO_FINISH = 40;
    private static final int TICKS_PER_KNOCK = 6;

    LooseStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FlintCore core)) {
            return InteractionResult.PASS;
        }
        // The stone stays in use until the button is let go. Otherwise Minecraft would click again every 4 ticks.
        // The server only joins in when that can finish a tool, because its late answer can swallow the player's next click
        if (context.getLevel().isClientSide() || core.canBeFinishedBy(player)) {
            player.startUsingItem(context.getHand());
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

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000; // as long as anyone wants to hold it, like a bow
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BUNDLE; // the only one that shows the arm swinging while the button is held
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksLeft) {
        int ticks = this.getUseDuration(stack, user) - ticksLeft;
        if (user instanceof ServerPlayer player && ticks > 0 && ticks <= TICKS_TO_FINISH
                && player.pick(player.blockInteractionRange(), 1, false) instanceof BlockHitResult hit
                && level.getBlockEntity(hit.getBlockPos()) instanceof FlintCore core && core.canBeFinishedBy(player)) {
            if (ticks == TICKS_TO_FINISH) {
                core.finish(player);
            } else if (ticks % TICKS_PER_KNOCK == 0) {
                core.knock(Cells.NONE);
                player.swing(player.getUsedItemHand(), stack.getInteractAnimation(), true);
            }
        }
    }
}
