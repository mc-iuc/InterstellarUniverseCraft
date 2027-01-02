package name.interstellar_universe_craft.block;

import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

import java.util.Map;

/**
 * 能量管道：细管造型（中心 6×6×6 接头 + 4×4 截面管臂），
 * 按相邻能量管道 / 三个能量方块自动显示连接形态（端头、直通、拐角、三通、四通及上下连接）。
 * 传输规则不变：仍由 StarlightNetwork 按相邻节点 BFS 查找储星台。
 */
public class EnergyPipeBlock extends Block {
    public static final BooleanProperty NORTH = Properties.NORTH;
    public static final BooleanProperty SOUTH = Properties.SOUTH;
    public static final BooleanProperty EAST = Properties.EAST;
    public static final BooleanProperty WEST = Properties.WEST;
    public static final BooleanProperty UP = Properties.UP;
    public static final BooleanProperty DOWN = Properties.DOWN;

    public static final Map<Direction, BooleanProperty> DIRECTION_PROPERTIES = Map.of(
            Direction.NORTH, NORTH,
            Direction.SOUTH, SOUTH,
            Direction.EAST, EAST,
            Direction.WEST, WEST,
            Direction.UP, UP,
            Direction.DOWN, DOWN);

    private static final VoxelShape CORE_SHAPE = Block.createCuboidShape(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> ARM_SHAPES = Map.of(
            Direction.NORTH, Block.createCuboidShape(6, 6, 0, 10, 10, 6),
            Direction.SOUTH, Block.createCuboidShape(6, 6, 10, 10, 10, 16),
            Direction.EAST, Block.createCuboidShape(10, 6, 6, 16, 10, 10),
            Direction.WEST, Block.createCuboidShape(0, 6, 6, 6, 10, 10),
            Direction.UP, Block.createCuboidShape(6, 10, 6, 10, 16, 10),
            Direction.DOWN, Block.createCuboidShape(6, 0, 6, 10, 6, 10));

    public EnergyPipeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState()
                .with(NORTH, false).with(SOUTH, false)
                .with(EAST, false).with(WEST, false)
                .with(UP, false).with(DOWN, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return updateConnections(this.getDefaultState(), ctx.getWorld(), ctx.getBlockPos());
    }

    @Override
    public BlockState getStateForNeighborUpdate(BlockState state, Direction direction, BlockState neighborState,
                                                WorldAccess world, BlockPos pos, BlockPos neighborPos) {
        return updateConnections(state, world, pos);
    }

    private static BlockState updateConnections(BlockState state, BlockView world, BlockPos pos) {
        BlockState result = state;
        for (Direction direction : Direction.values()) {
            boolean connected = StarlightNetwork.isPipeConnectable(world.getBlockState(pos.offset(direction)));
            result = result.with(DIRECTION_PROPERTIES.get(direction), connected);
        }
        return result;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return buildShape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return buildShape(state);
    }

    private static VoxelShape buildShape(BlockState state) {
        VoxelShape shape = CORE_SHAPE;
        for (Direction direction : Direction.values()) {
            if (state.get(DIRECTION_PROPERTIES.get(direction))) {
                shape = VoxelShapes.union(shape, ARM_SHAPES.get(direction));
            }
        }
        return shape;
    }
}
