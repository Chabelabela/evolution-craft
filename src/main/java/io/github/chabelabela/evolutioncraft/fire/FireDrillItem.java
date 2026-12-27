package io.github.chabelabela.evolutioncraft.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Turned fast enough and long enough, wood on wood begins to glow. Hold the button on a cold fire pit. */
public final class FireDrillItem extends Item {
    static final int TICKS = 100;
    private static final int TURN = 8;

    FireDrillItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || coldPit(context.getLevel(), context.getClickedPos()) == null) {
            return InteractionResult.PASS;
        }
        if (FirePit.isTooWet(context.getLevel(), context.getClickedPos())) {
            player.sendOverlayMessage(Component.translatable("message.evolutioncraft.too_wet"));
            return InteractionResult.FAIL;
        }
        player.startUsingItem(context.getHand());
        return InteractionResult.CONSUME;
    }

    private static @Nullable FirePit coldPit(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FirePit pit && pit.isCold() ? pit : null;
    }

    private static @Nullable FirePit coldPitInFrontOf(LivingEntity user) {
        return user instanceof Player player
                && ProjectileUtil.getHitResultOnViewVector(player, EntitySelector.CAN_BE_PICKED, player.blockInteractionRange()) instanceof BlockHitResult hit
                ? coldPit(player.level(), hit.getBlockPos()) : null;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return TICKS;
    }

    /** Whoever looks away has to start again. */
    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        FirePit pit = coldPitInFrontOf(user);
        if (pit == null) {
            user.releaseUsingItem();
            return;
        }
        int ticks = TICKS - ticksRemaining;
        BlockPos pos = pit.getBlockPos();
        if (ticks % TURN == 0) {
            level.playSound(user, pos, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.6F, 0.7F + 0.6F * ticks / TICKS);
        }
        if (level.isClientSide() && level.getRandom().nextInt(TICKS) < ticks) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5, 0, 0.02, 0);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        FirePit pit = coldPitInFrontOf(user);
        if (pit != null && user instanceof ServerPlayer player && pit.light(player)) {
            stack.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
        }
        return stack;
    }
}
