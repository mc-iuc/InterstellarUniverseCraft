package name.interstellar_universe_craft.screen;

import name.interstellar_universe_craft.block.entity.ScrollRepairTableBlockEntity;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;

public class ScrollRepairTableScreenHandler extends ScreenHandler {
    /** 错位 3×3 星阵外围 8 槽相对中心的偏移（按库存槽位 1–8 顺序：左上、上、右上、左、右、左下、下、右下）；上下左右贴中心（24），四角向外错位（28） */
    private static final int[][] OUTER_SLOT_OFFSETS = {
            {-28, -28}, {0, -24}, {28, -28},
            {-24, 0}, {24, 0},
            {-28, 28}, {0, 24}, {28, 28}
    };

    private final ScrollRepairTableBlockEntity blockEntity;
    private final Inventory inventory;
    private final ArrayPropertyDelegate properties;

    public ScrollRepairTableScreenHandler(int syncId, PlayerInventory playerInventory, ScrollRepairTableBlockEntity blockEntity) {
        super(ModScreenHandlers.SCROLL_REPAIR_TABLE, syncId);
        this.blockEntity = blockEntity;
        this.inventory = blockEntity != null ? blockEntity : new SimpleInventory(ScrollRepairTableBlockEntity.INVENTORY_SIZE);
        this.properties = blockEntity != null ? blockEntity.getPropertyDelegate() : new ArrayPropertyDelegate(2);
        checkSize(this.inventory, ScrollRepairTableBlockEntity.INVENTORY_SIZE);
        this.addProperties(this.properties);

        // 3×3 星阵中心槽（50,57）：仅接受残缺的锍曲弓之方
        this.addSlot(new Slot(this.inventory, ScrollRepairTableBlockEntity.INPUT_SLOT, 50, 57) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.isOf(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT);
            }
        });
        // 外围 8 个输入槽：仅接受修理用布 / 修理用胶 / 修理用蜡（可乱序放置）
        for (int i = 0; i < OUTER_SLOT_OFFSETS.length; i++) {
            int slotIndex = ScrollRepairTableBlockEntity.OUTER_SLOT_FIRST + i;
            int x = 50 + OUTER_SLOT_OFFSETS[i][0];
            int y = 57 + OUTER_SLOT_OFFSETS[i][1];
            this.addSlot(new Slot(this.inventory, slotIndex, x, y) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return stack.isOf(ModItems.REPAIR_CLOTH)
                            || stack.isOf(ModItems.REPAIR_GLUE)
                            || stack.isOf(ModItems.REPAIR_WAX);
                }
            });
        }
        // 输出槽（箭头右侧）：只能取出
        this.addSlot(new Slot(this.inventory, ScrollRepairTableBlockEntity.OUTPUT_SLOT, 138, 57) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return false;
            }
        });

        // 玩家物品栏（3 行 + 快捷栏）
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 126 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 184));
        }
    }

    public ScrollRepairTableScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(syncId, playerInventory, resolve(playerInventory, buf.readBlockPos()));
    }

    private static ScrollRepairTableBlockEntity resolve(PlayerInventory playerInventory, BlockPos pos) {
        return playerInventory.player.getWorld().getBlockEntity(pos) instanceof ScrollRepairTableBlockEntity table
                ? table : null;
    }

    public int getProgress() {
        return properties.get(0);
    }

    public int getStatus() {
        return properties.get(1);
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return blockEntity != null && !blockEntity.isRemoved() && Inventory.canPlayerUse(blockEntity, player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            int tableEnd = ScrollRepairTableBlockEntity.INVENTORY_SIZE;
            int playerStart = tableEnd;
            int playerEnd = this.slots.size();
            int hotbarStart = playerEnd - 9;
            if (slotIndex == ScrollRepairTableBlockEntity.OUTPUT_SLOT) {
                if (!this.insertItem(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
                slot.onQuickTransfer(stack, result);
            } else if (slotIndex < tableEnd) {
                // 星阵槽位 → 玩家物品栏
                if (!this.insertItem(stack, playerStart, playerEnd, false)) return ItemStack.EMPTY;
            } else {
                // 玩家物品栏 → 星阵输入槽（残缺之方优先中心槽，其余优先外围 8 槽），否则在物品栏/快捷栏间移动
                boolean moved = false;
                if (stack.isOf(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT)) {
                    moved = this.insertItem(stack, ScrollRepairTableBlockEntity.INPUT_SLOT,
                            ScrollRepairTableBlockEntity.INPUT_SLOT + 1, false);
                }
                if (!moved) {
                    moved = this.insertItem(stack, ScrollRepairTableBlockEntity.OUTER_SLOT_FIRST,
                            ScrollRepairTableBlockEntity.OUTER_SLOT_LAST + 1, false);
                }
                if (!moved) {
                    if (slotIndex < hotbarStart) {
                        if (!this.insertItem(stack, hotbarStart, playerEnd, false)) return ItemStack.EMPTY;
                    } else if (!this.insertItem(stack, playerStart, hotbarStart, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
            if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
            slot.onTakeItem(player, stack);
        }
        return result;
    }
}
