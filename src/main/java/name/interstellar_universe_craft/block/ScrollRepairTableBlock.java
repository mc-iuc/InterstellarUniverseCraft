package name.interstellar_universe_craft.block;

import name.interstellar_universe_craft.block.entity.ScrollRepairTableBlockEntity;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

import java.util.List;

/** 卷轴修补台：消耗储星台星辉，把残缺的锍曲弓之方修补为锍曲弓之方；右键打开独立 GUI。 */
public class ScrollRepairTableBlock extends Block implements BlockEntityProvider {
    // 按模型各部件实际坐标合并出的轮廓，逐块贴合模型外形
    private static final VoxelShape SHAPE = List.of(
            Block.createCuboidShape(0, 0, 0, 16, 1, 16),
            Block.createCuboidShape(1, 1, 0, 15, 6, 1),
            Block.createCuboidShape(0, 1, 0, 1, 12, 1),
            Block.createCuboidShape(15, 1, 15, 16, 12, 16),
            Block.createCuboidShape(15, 1, 0, 16, 12, 1),
            Block.createCuboidShape(0, 1, 15, 1, 12, 16),
            Block.createCuboidShape(1, 1, 15, 15, 6, 16),
            Block.createCuboidShape(0, 1, 1, 1, 6, 15),
            Block.createCuboidShape(15, 1, 1, 16, 6, 15),
            Block.createCuboidShape(0, 12, 0, 16, 13, 16),
            Block.createCuboidShape(3, 13, 3, 13, 14, 13),
            Block.createCuboidShape(1, 14, 1, 15, 15, 15)
    ).stream().reduce(VoxelShapes.empty(), (a, b) -> VoxelShapes.combineAndSimplify(a, b, BooleanBiFunction.OR));

    public ScrollRepairTableBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new ScrollRepairTableBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) return null;
        return (world1, pos, state1, blockEntity) -> {
            if (blockEntity instanceof ScrollRepairTableBlockEntity table) {
                ScrollRepairTableBlockEntity.serverTick(world1, pos, state1);
            }
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!world.isClient) {
            if (world.getBlockEntity(pos) instanceof ExtendedScreenHandlerFactory factory) {
                player.openHandledScreen(factory);
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            if (blockEntity instanceof ScrollRepairTableBlockEntity table) {
                ItemScatterer.spawn(world, pos, (Inventory) table);
                table.clear();
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
