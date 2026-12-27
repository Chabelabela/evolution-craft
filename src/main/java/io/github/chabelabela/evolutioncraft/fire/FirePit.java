package io.github.chabelabela.evolutioncraft.fire;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.world.DayTime;
import io.github.chabelabela.evolutioncraft.world.PassingTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** What happens in a fire pit: how long it burns, and what cooks on its stones. */
public final class FirePit extends BlockEntity {
    /** How much food fits on the stones around the fire. */
    public static final int PLACES = 4;
    /** The food lies this far from the middle, and this high. */
    public static final double FOOD_OUT = 5.5 / 16;
    public static final double FOOD_UP = 4.5 / 16;
    private static final int WOOD_FOR_ONE_LOG = 5 * Fire.MINUTE;
    private static final Codec<Fire> FIRE = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.INT.fieldOf("wood").forGetter(Fire::wood),
                    Codec.INT.fieldOf("glow").forGetter(Fire::glow),
                    Codec.INT.fieldOf("rain").forGetter(Fire::rain))
            .apply(instance, Fire::new));

    private final NonNullList<ItemStack> food = NonNullList.withSize(PLACES, ItemStack.EMPTY);
    private final int[] cooked = new int[PLACES];
    private Fire fire = Fire.NONE;
    /** In passing time: up to when we know what happened here, and when it was lit. */
    private long knownUntil;
    private long litAt;

    public FirePit(BlockPos pos, BlockState state) {
        super(FireContent.FIRE_PIT_ENTITY.get(), pos, state);
    }

    /** Only the server keeps this up to date. The player's own computer has the block. */
    public Fire fire() {
        return this.fire;
    }

    /** Whether there's nothing left of its fire. The block says so, so this works on the player's own computer too. */
    boolean isCold() {
        return this.getBlockState().getValue(FirePitBlock.FIRE) == Stage.COLD;
    }

    /** What lies on its stones. The empty places are in the list too. */
    public NonNullList<ItemStack> food() {
        return this.food;
    }

    /** Whether this is something to put into a fire pit: wood, or food that isn't cooked yet. */
    static boolean takes(Level level, ItemStack stack) {
        return burnsFor(stack) > 0 || isRaw(level, stack);
    }

    private static int burnsFor(ItemStack stack) {
        Integer minutes = stack.typeHolder().getData(FireContent.FUEL);
        return minutes == null ? 0 : minutes * Fire.MINUTE;
    }

    /** Whether a fire would cook this. */
    public static boolean isRaw(Level level, ItemStack stack) {
        return level.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(stack);
    }

    /** Puts one of these in. Says whether there was room for it. */
    boolean add(ServerPlayer player, ItemStack stack) {
        ServerLevel level = player.level();
        this.passTime(level);
        OptionalInt place = IntStream.range(0, PLACES).filter(free -> this.food.get(free).isEmpty()).findFirst();
        if (isRaw(level, stack) && place.isPresent()) {
            this.food.set(place.getAsInt(), stack.consumeAndReturn(1, player));
            this.cooked[place.getAsInt()] = 0;
            this.foodChanged();
            return true;
        }
        int wood = burnsFor(stack);
        if (wood == 0 || !this.fire.hasRoomFor(wood)) {
            return false;
        }
        stack.consume(1, player);
        this.burn(this.fire.with(wood));
        this.setChanged();
        Blocks.OAK_LOG.defaultBlockState().getSounds(level, this.worldPosition, player).placeSound()
                .ifPresent(sound -> level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 0.7F, 0.9F + 0.2F * level.getRandom().nextFloat()));
        return true;
    }

    /** Lights it. Says whether that worked: not in the rain. */
    boolean light(ServerPlayer player) {
        ServerLevel level = player.level();
        this.passTime(level);
        if (isTooWet(level, this.worldPosition)) {
            player.sendOverlayMessage(Component.translatable("message.evolutioncraft.too_wet"));
            return false;
        }
        this.burn(this.fire.lit());
        this.litAt = this.knownUntil;
        this.setChanged();
        level.playSound(null, this.worldPosition, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4F, 0.8F + 0.4F * level.getRandom().nextFloat());
        TribeFires.lit(player, new GlobalPos(level.dimension(), this.worldPosition));
        return true;
    }

    static boolean isTooWet(Level level, BlockPos pit) {
        return level.isRainingAt(pit.above()); // the stones themselves count as a roof
    }

    /** Lets the time pass since we last looked: one tick, or the hours that everyone slept through, or as long as nobody was near. */
    void passTime(ServerLevel level) {
        long now = PassingTime.now(level);
        long before = this.knownUntil;
        this.knownUntil = now;
        if (now <= before || this.fire.isOut()) {
            return;
        }
        boolean raining = isTooWet(level, this.worldPosition);
        this.cook(level, this.fire.burns(now - before, raining));
        this.burn(this.fire.after(now - before, raining));
        if (raining && this.fire.isOut()) {
            level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.7F, 1.6F + 0.8F * level.getRandom().nextFloat());
        }
        long sunrise = now - DayTime.now(level);
        if (before < sunrise && this.litAt <= sunrise - (DayTime.DAY - DayTime.DARK) && !this.fire.isOut()) {
            TribeFires.livedThroughTheNight(level, new GlobalPos(level.dimension(), this.worldPosition));
        }
    }

    private void cook(ServerLevel level, int ticks) {
        for (int place = 0; place < PLACES; place++) {
            SingleRecipeInput raw = new SingleRecipeInput(this.food.get(place));
            if (raw.isEmpty() || ticks == 0) {
                continue;
            }
            this.cooked[place] += ticks;
            Optional<RecipeHolder<CampfireCookingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, raw, level);
            if (recipe.isEmpty() || this.cooked[place] >= recipe.get().value().cookingTime()) {
                ItemStack done = recipe.map(found -> found.value().assemble(raw)).orElse(raw.item());
                this.food.set(place, ItemStack.EMPTY);
                this.foodChanged();
                Containers.dropItemStack(level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), done);
            }
        }
    }

    /** This is what its fire is like now. Everyone sees it from the block. */
    private void burn(Fire now) {
        this.fire = now;
        Stage stage = now.isBurning() ? Stage.BURNING : now.isOut() ? Stage.COLD : Stage.GLOWING;
        BlockState before = this.getBlockState();
        BlockState after = before.setValue(FirePitBlock.FIRE, stage).setValue(FirePitBlock.WOOD, Mth.positiveCeilDiv(now.wood(), WOOD_FOR_ONE_LOG));
        if (after != before) {
            this.level.setBlock(this.worldPosition, after, Block.UPDATE_ALL);
        }
    }

    private void foodChanged() {
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** On the player's own computer. */
    static void smoke(Level level, BlockPos pos, BlockState state, FirePit pit) {
        RandomSource random = level.getRandom();
        if (random.nextInt(9) == 0) {
            CampfireBlock.makeParticles(level, pos, false, false);
        }
        for (int place = 0; place < PLACES; place++) {
            if (!pit.food.get(place).isEmpty() && random.nextInt(5) == 0) {
                level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + foodX(place), pos.getY() + FOOD_UP + 0.05, pos.getZ() + 0.5 + foodZ(place), 0, 0.0005, 0);
            }
        }
    }

    /** Where the food in this place lies, seen from the middle. */
    public static double foodX(int place) {
        return Direction.from2DDataValue(place).getStepX() * FOOD_OUT;
    }

    public static double foodZ(int place) {
        return Direction.from2DDataValue(place).getStepZ() * FOOD_OUT;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        Containers.dropContents(this.level, pos, this.food);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.food);
        output.putIntArray("cooked", this.cooked);
        output.store("fire", FIRE, this.fire);
        output.putLong("known_until", this.knownUntil);
        output.putLong("lit_at", this.litAt);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.food.clear();
        ContainerHelper.loadAllItems(input, this.food);
        System.arraycopy(input.getIntArray("cooked").map(cooked -> Arrays.copyOf(cooked, PLACES)).orElseGet(() -> new int[PLACES]), 0, this.cooked, 0, PLACES);
        this.fire = input.read("fire", FIRE).orElse(Fire.NONE);
        this.knownUntil = input.getLongOr("known_until", 0);
        this.litAt = input.getLongOr("lit_at", 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
