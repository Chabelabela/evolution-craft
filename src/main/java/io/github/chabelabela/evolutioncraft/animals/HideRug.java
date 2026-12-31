package io.github.chabelabela.evolutioncraft.animals;

import io.github.chabelabela.evolutioncraft.world.LyingBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.Vec3;

/** A smoked hide on the ground. It lies on one block, and reaches half a block farther with its head and its tail. */
public final class HideRug extends LyingBlock {
    public static final EnumProperty<Fur> FUR = EnumProperty.create("fur", Fur.class);
    /** Where its head is. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final double HALF_ITS_LENGTH = 1;
    private static final double HALF_ITS_WIDTH = 0.75;

    HideRug(Properties properties) {
        super(properties, Block.box(0, 0, 0, 16, 1, 16));
        this.registerDefaultState(this.defaultBlockState().setValue(FUR, Fur.PLAIN).setValue(FACING, Direction.NORTH));
    }

    /** Whether somebody stands or sits on one, or lies there. */
    public static boolean isUnder(Entity entity) {
        BlockPos feet = entity.blockPosition();
        return BlockPos.betweenClosedStream(feet.offset(-1, 0, -1), feet.offset(1, 0, 1)).anyMatch(pos -> {
            BlockState state = entity.level().getBlockState(pos);
            if (!(state.getBlock() instanceof HideRug)) {
                return false;
            }
            Vec3 fromTheMiddle = entity.position().subtract(Vec3.atBottomCenterOf(pos));
            boolean alongX = state.getValue(FACING).getAxis() == Direction.Axis.X;
            return Math.abs(alongX ? fromTheMiddle.x : fromTheMiddle.z) <= HALF_ITS_LENGTH && Math.abs(alongX ? fromTheMiddle.z : fromTheMiddle.x) <= HALF_ITS_WIDTH;
        });
    }

    private static ItemStack asItem(BlockState state) {
        return state.getValue(FUR).on(AnimalsContent.SMOKED_HIDE.toStack());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FUR, Fur.of(context.getItemInHand())).setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(asItem(state));
    }

    @SuppressWarnings("deprecation") // NeoForge's own version calls this one
    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return asItem(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FUR, FACING);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}
