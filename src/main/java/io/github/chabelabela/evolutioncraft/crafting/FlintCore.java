package io.github.chabelabela.evolutioncraft.crafting;

import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A flint that lies on the ground to be shaped. */
public final class FlintCore extends BlockEntity {
    /** In pixels: how wide one cell is, how high the stone is, and how far it is from the edge of the block. */
    public static final double CELL = 1.5;
    public static final double HEIGHT = 2;
    public static final double MARGIN = (16 - Cells.SIZE * CELL) / 2;

    static final VoxelShape WHOLE = shapeOf(Cells.STONE);
    /** The first strike gives a flake, and every third one after it. */
    private static final int STRIKES_FOR_A_FLAKE = 3;
    private static final int FLAKES_FROM_A_BROKEN_STONE = 2;

    private Cells cells = Cells.STONE;
    private int strikes;
    private VoxelShape shape = WHOLE;

    public FlintCore(BlockPos pos, BlockState state) {
        super(CraftingContent.FLINT_CORE_ENTITY.get(), pos, state);
    }

    public Cells cells() {
        return this.cells;
    }

    /** What the stone is, once it can be picked up as a tool. */
    public Optional<Outline> finished() {
        return Outline.finished(this.cells, this.level.registryAccess());
    }

    VoxelShape shape() {
        return this.shape;
    }

    private static VoxelShape shapeOf(Cells cells) {
        VoxelShape shape = Shapes.empty();
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                if (cells.has(x, y)) {
                    double left = MARGIN + x * CELL;
                    double top = MARGIN + y * CELL;
                    shape = Shapes.or(shape, Block.box(left, 0, top, left + CELL, HEIGHT, top + CELL));
                }
            }
        }
        return shape;
    }

    /** The cells that this player would break off here: none in the middle of the stone. */
    public Cells aim(Player player, Vec3 point, Direction side) {
        // A point on a side lies exactly between two cells, so it's moved a little into the stone
        double x = (point.x - this.worldPosition.getX() - side.getStepX() * 0.001) * 16 - MARGIN;
        double y = (point.z - this.worldPosition.getZ() - side.getStepZ() * 0.001) * 16 - MARGIN;
        Strike strike = Strike.at(this.cells, x / CELL, y / CELL, player.isSecondaryUseActive() ? Strike.LIGHT : Strike.NORMAL);
        return strike == null ? Cells.NONE : this.cells.hitBy(strike);
    }

    /** One strike that breaks these cells off, and everything that comes from it. */
    void strike(ServerPlayer player, Cells broken) {
        ServerLevel level = player.level();
        this.knock(broken);
        this.cells = this.cells.without(broken);
        if (this.strikes++ % STRIKES_FOR_A_FLAKE == 0) {
            this.drop(CraftingContent.FLINT_FLAKE.toStack(), broken);
        }
        Knowledge.discover(player, Discovery.SHARP_EDGE);
        if (Outline.on(this.cells, level.registryAccess()).isEmpty()) {
            level.destroyBlock(this.worldPosition, true, player);
            return;
        }
        this.finished().flatMap(outline -> outline.shape().value().discovery()).ifPresent(discovery -> Knowledge.discover(player, discovery));
        this.changed();
    }

    /** The sound and the dust of a strike. */
    void knock(Cells broken) {
        if (this.level instanceof ServerLevel serverLevel) {
            BlockSoundSet sounds = this.getBlockState().getSounds(serverLevel, this.worldPosition, null);
            Vec3 middle = this.middleOf(broken);
            (broken.count() > 0 ? sounds.breakSound() : sounds.hitSound()).ifPresent(sound -> serverLevel.playSound(null, middle.x, middle.y, middle.z,
                    sound, SoundSource.BLOCKS, 0.7F, 1.1F + 0.3F * serverLevel.getRandom().nextFloat()));
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockState()), middle.x, middle.y, middle.z,
                    2 * broken.count(), 0.08, 0.02, 0.08, 0.05);
        }
    }

    private void drop(ItemStack stack, Cells from) {
        Vec3 middle = this.middleOf(from);
        this.level.addFreshEntity(new ItemEntity(this.level, middle.x, middle.y, middle.z, stack));
    }

    private Vec3 middleOf(Cells some) {
        double x = 0;
        double z = 0;
        for (int row = 0; row < Cells.SIZE; row++) {
            for (int column = 0; column < Cells.SIZE; column++) {
                if (some.has(column, row)) {
                    x += column + 0.5;
                    z += row + 0.5;
                }
            }
        }
        double middle = Cells.SIZE / 2.0;
        x = some.count() == 0 ? middle : x / some.count();
        z = some.count() == 0 ? middle : z / some.count();
        return Vec3.atLowerCornerOf(this.worldPosition).add((MARGIN + x * CELL) / 16, HEIGHT / 16, (MARGIN + z * CELL) / 16);
    }

    /** Somebody takes it as a finished tool. */
    void pickUp(ServerPlayer player, Outline tool) {
        ServerLevel level = player.level();
        level.removeBlock(this.worldPosition, false);
        player.getInventory().placeItemBackInInventory(new ItemStack(tool.shape().value().makes()), Prediction.SERVER_ONLY);
        level.playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F + level.getRandom().nextFloat());
    }

    /** What's left when somebody breaks it. */
    ItemStack whatItGives() {
        return this.finished().map(outline -> new ItemStack(outline.shape().value().makes()))
                .orElseGet(() -> this.strikes == 0 ? new ItemStack(Items.FLINT) : CraftingContent.FLINT_FLAKE.toStack(FLAKES_FROM_A_BROKEN_STONE));
    }

    private void changed() {
        this.shape = shapeOf(this.cells);
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("cells", this.cells.bits());
        output.putInt("strikes", this.strikes);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.cells = new Cells(input.getLongOr("cells", Cells.STONE.bits()));
        this.strikes = input.getIntOr("strikes", 0);
        this.shape = shapeOf(this.cells);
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
