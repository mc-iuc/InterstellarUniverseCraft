package name.interstellar_universe_craft.block;

import name.interstellar_universe_craft.block.entity.RitualInputTableBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 仪式输入台：右键手持物品可把该物品展示在台内小架子上；
 * 已展示时再手持物品会换下旧物品并展示新物品；空手右键取回展示物品。
 */
public class RitualInputTableBlock extends Block implements BlockEntityProvider {
    public RitualInputTableBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new RitualInputTableBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        if (world.isClient) return null;
        return (world1, pos, state1, blockEntity) -> {
            if (blockEntity instanceof RitualInputTableBlockEntity table) {
                RitualInputTableBlockEntity.serverTick(world1, pos, state1);
            }
        };
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        BlockEntity be = world.getBlockEntity(pos);
        RitualInputTableBlockEntity table;
        if (be instanceof RitualInputTableBlockEntity existing) {
            table = existing;
        } else {
            // 兼容旧存档中改动前已放置、未带方块实体的输入台：首次交互时补建
            table = new RitualInputTableBlockEntity(pos, state);
            world.addBlockEntity(table);
        }
        // 仪式进行中禁止取放物品
        if (table.isRitualActive()) return ActionResult.CONSUME;

        ItemStack held = player.getStackInHand(hand);
        ItemStack current = table.getDisplayed();

        if (!held.isEmpty()) {
            // 换下旧物品（若有），再取 1 个手持物品展示
            if (!current.isEmpty()) {
                giveOrDrop(player, current);
            }
            ItemStack shown = held.copyWithCount(1);
            if (!player.getAbilities().creativeMode) {
                held.decrement(1);
            }
            table.setDisplayed(shown);
            world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM, SoundCategory.BLOCKS, 1.0f, 1.0f);
            return ActionResult.CONSUME;
        }

        if (!current.isEmpty()) {
            giveOrDrop(player, current);
            table.setDisplayed(ItemStack.EMPTY);
            world.playSound(null, pos, SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM, SoundCategory.BLOCKS, 1.0f, 1.0f);
            return ActionResult.CONSUME;
        }
        return ActionResult.PASS;
    }

    private static void giveOrDrop(PlayerEntity player, ItemStack stack) {
        ItemStack remaining = stack.copy();
        if (!player.getInventory().insertStack(remaining) && !remaining.isEmpty()) {
            player.dropItem(remaining, false);
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.isOf(newState.getBlock())) {
            if (world.getBlockEntity(pos) instanceof RitualInputTableBlockEntity table) {
                ItemStack stack = table.getDisplayed();
                if (!stack.isEmpty()) {
                    ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
                    table.clearDisplayed();
                }
            }
            super.onStateReplaced(state, world, pos, newState, moved);
        }
    }
}
