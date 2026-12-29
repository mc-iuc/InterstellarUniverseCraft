package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.screen.ScrollRepairTableScreenHandler;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * 卷轴修补台方块实体：把「残缺的锍曲弓之方」修补为「锍曲弓之方」。
 * - 中心输入槽 0（3×3 星阵中心）：仅接受残缺的锍曲弓之方；外围输入槽 1–8：接受材料另定（暂接受任意物品，不参与修补逻辑）
 * - 输出槽 9：只能取出
 * - 修补耗时 200 刻（10 秒），每刻从连通的储星台（或直连的观星台）实时扣除 1 星辉（合计 200 星辉）
 * - 没有星辉供应或未连接时进度每秒回退 1，界面显示「星辉不足」；输出槽已满时暂停
 */
public class ScrollRepairTableBlockEntity extends BlockEntity implements Inventory, ExtendedScreenHandlerFactory {
    public static final int INPUT_SLOT = 0;
    /** 外围 8 个输入槽（星阵外围） */
    public static final int OUTER_SLOT_FIRST = 1;
    public static final int OUTER_SLOT_LAST = 8;
    public static final int OUTPUT_SLOT = 9;
    public static final int INVENTORY_SIZE = 10;

    /** 界面状态：0 空闲，1 修补中，2 星辉不足 / 未连接储星台 */
    public static final int STATUS_IDLE = 0;
    public static final int STATUS_WORKING = 1;
    public static final int STATUS_NO_ENERGY = 2;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(INVENTORY_SIZE, ItemStack.EMPTY);
    private int progress = 0;
    private int status = STATUS_IDLE;
    /** 属性同步：0 进度（0~200），1 状态 */
    private final ArrayPropertyDelegate properties = new ArrayPropertyDelegate(2);

    public ScrollRepairTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SCROLL_REPAIR_TABLE, pos, state);
    }

    public ArrayPropertyDelegate getPropertyDelegate() {
        return properties;
    }

    public int getProgress() {
        return progress;
    }

    public int getStatus() {
        return status;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state) {
        if (world.getBlockEntity(pos) instanceof ScrollRepairTableBlockEntity table) {
            table.tick(world, pos);
        }
    }

    private void tick(World world, BlockPos pos) {
        ItemStack input = items.get(INPUT_SLOT);
        ItemStack output = items.get(OUTPUT_SLOT);
        boolean hasInput = input.isOf(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT);
        boolean outputFits = output.isEmpty()
                || (output.isOf(ModItems.SULFUR_BOW_BLUEPRINT) && output.getCount() < output.getMaxCount());
        int newStatus = STATUS_IDLE;
        if (hasInput && outputFits) {
            if (progress >= StarlightNetwork.REPAIR_TOTAL_TICKS) {
                input.decrement(1);
                if (output.isEmpty()) {
                    items.set(OUTPUT_SLOT, new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT));
                } else {
                    output.increment(1);
                }
                progress = 0;
                markDirty();
                newStatus = STATUS_WORKING;
            } else {
                int drawn = drawEnergy(world, pos, StarlightNetwork.REPAIR_ENERGY_PER_TICK);
                if (drawn >= StarlightNetwork.REPAIR_ENERGY_PER_TICK) {
                    progress++;
                    markDirty();
                    newStatus = STATUS_WORKING;
                } else {
                    if (drawn > 0) {
                        refundEnergy(world, pos, drawn);
                    }
                    // 无星辉供应：进度慢慢回退（每秒 -1 进度）
                    if (progress > 0 && world.getTime() % StarlightNetwork.REPAIR_REGRESS_INTERVAL == 0) {
                        progress--;
                        markDirty();
                    }
                    newStatus = STATUS_NO_ENERGY;
                }
            }
        } else if (!hasInput && progress != 0) {
            progress = 0;
            markDirty();
        }
        if (properties.get(0) != progress || properties.get(1) != newStatus) {
            properties.set(0, progress);
            properties.set(1, newStatus);
        }
        status = newStatus;
    }

    private int drawEnergy(World world, BlockPos pos, int amount) {
        int remaining = amount;
        for (StarStorageTableBlockEntity storage : StarlightNetwork.findStorages(world, pos)) {
            if (remaining <= 0) break;
            remaining -= storage.extractEnergy(remaining);
        }
        // 观星台可直接连接卷轴修补台供能
        if (remaining > 0) {
            for (StarGazingTableBlockEntity gazing : StarlightNetwork.findGazingTables(world, pos)) {
                if (remaining <= 0) break;
                remaining -= gazing.extractBuffer(remaining);
            }
        }
        return amount - remaining;
    }

    private void refundEnergy(World world, BlockPos pos, int amount) {
        int remaining = amount;
        for (StarStorageTableBlockEntity storage : StarlightNetwork.findStorages(world, pos)) {
            if (remaining <= 0) break;
            remaining -= storage.addEnergy(remaining);
        }
        if (remaining > 0) {
            for (StarGazingTableBlockEntity gazing : StarlightNetwork.findGazingTables(world, pos)) {
                if (remaining <= 0) break;
                remaining -= gazing.addBuffer(remaining);
            }
        }
    }

    // ---- Inventory ----

    @Override
    public int size() {
        return INVENTORY_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack removed = Inventories.splitStack(items, slot, amount);
        if (!removed.isEmpty()) markDirty();
        return removed;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack removed = Inventories.removeStack(items, slot);
        if (!removed.isEmpty()) markDirty();
        return removed;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
        }
        markDirty();
    }

    @Override
    public void clear() {
        items.clear();
        markDirty();
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        if (slot == INPUT_SLOT) {
            return stack.isOf(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT);
        }
        if (slot >= OUTER_SLOT_FIRST && slot <= OUTER_SLOT_LAST) {
            // 外围 8 格输入槽：接受材料另定，暂接受任意物品
            return true;
        }
        return false;
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return Inventory.canPlayerUse(this, player);
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    // ---- NBT ----

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, items);
        nbt.putInt("Progress", progress);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        Inventories.readNbt(nbt, items);
        progress = nbt.getInt("Progress");
        properties.set(0, progress);
    }

    // ---- GUI ----

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.interstellar-universe-craft.scroll_repair_table");
    }

    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new ScrollRepairTableScreenHandler(syncId, playerInventory, this);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBlockPos(pos);
    }
}
