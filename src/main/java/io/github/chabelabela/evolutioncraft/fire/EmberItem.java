package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.jspecify.annotations.Nullable;

/** A little fire in a handful of dry grass. It doesn't live long, and water kills it at once. */
public final class EmberItem extends Item {
    static final int LIVES = 3 * Fire.MINUTE;
    private static final int ORANGE = 0xE8772A;

    /**
     * How long an ember will live.
     *
     * @param until in passing time
     * @param seconds how many are left, for its bar
     */
    record Life(long until, int seconds) {
        static final Codec<Life> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                        Codec.LONG.fieldOf("until").forGetter(Life::until),
                        Codec.INT.fieldOf("seconds").forGetter(Life::seconds))
                .apply(instance, Life::new));
        static final StreamCodec<ByteBuf, Life> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Life::until, ByteBufCodecs.VAR_INT, Life::seconds, Life::new);
    }

    EmberItem(Properties properties) {
        super(properties);
    }

    /** Lights the fire pit. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof FirePit pit) || !pit.isCold()) {
            return InteractionResult.PASS;
        }
        if (context.getPlayer() instanceof ServerPlayer player && pit.light(player)) {
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack ember, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!stillGlows(ember, level, owner)) {
            ember.setCount(0);
            if (owner instanceof ServerPlayer player) {
                player.sendOverlayMessage(Component.translatable("message.evolutioncraft.ember_out"));
            }
        }
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack ember, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level && !stillGlows(ember, level, entity)) {
            entity.discard();
            return true;
        }
        return false;
    }

    /** Lets it get older. */
    private static boolean stillGlows(ItemStack ember, ServerLevel level, Entity bearer) {
        long now = PassingTime.now(level);
        Life life = ember.getOrDefault(FireContent.EMBER_LIFE, new Life(now + LIVES, 0));
        if (now >= life.until || bearer.isInWaterOrRain()) {
            level.playSound(null, bearer.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.3F, 1.8F + 0.4F * level.getRandom().nextFloat());
            return false;
        }
        Life older = new Life(life.until, Mth.positiveCeilDiv((int) (life.until - now), 20));
        if (!older.equals(life)) {
            ember.set(FireContent.EMBER_LIFE, older);
        }
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack ember) {
        return ember.has(FireContent.EMBER_LIFE);
    }

    @Override
    public int getBarWidth(ItemStack ember) {
        return Math.round(ember.get(FireContent.EMBER_LIFE).seconds * 20 * (float) MAX_BAR_WIDTH / LIVES);
    }

    @Override
    public int getBarColor(ItemStack ember) {
        return ORANGE;
    }
}
