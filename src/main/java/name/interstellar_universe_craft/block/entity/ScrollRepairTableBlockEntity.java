package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.item.DamagedSulfurBowBlueprintItem;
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
 * - 中心输入槽 0（3×3 星阵中心）：仅接受残缺的锍曲弓之方
 * - 外围输入槽 1–8：仅接受修理用布 / 修理用胶 / 修理用蜡，可乱序放入；
 *   数量凑齐中心残卷 NBT 记录的修补材料需求即开始修补，多余材料留在槽里，修补完成时按所需数量扣除
 * - 输出槽 9：只能取出
 * - 修补耗时 200 刻（10 秒），每刻从连通的储星台（或直连的观星台）实时扣除 1 星辉（合计 200 星辉）
 * - 没有星辉供应或未连接时进度每秒回退 1；材料不足或输出槽已满时暂停（进度保留）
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
        int[] required = hasInput ? DamagedSulfurBowBlueprintItem.getRepairMaterials(input) : new int[3];
        boolean hasMaterials = hasInput && hasRequiredMaterials(required);
        int newStatus = STATUS_IDLE;
        if (hasInput && outputFits) {
            if (progress >= StarlightNetwork.REPAIR_TOTAL_TICKS) {
                if (hasMaterials) {
                    consumeRequiredMaterials(required);
                    input.decrement(1);
                    if (output.isEmpty()) {
                        items.set(OUTPUT_SLOT, new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT));
                    } else {
                        output.increment(1);
                    }
                    progress = 0;
                    markDirty();
                    newStatus = STATUS_WORKING;
                }
            } else if (hasMaterials) {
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

    /** 修补材料类型下标：0 布、1 胶、2 蜡；非修补材料返回 -1 */
    private static int materialType(ItemStack stack) {
        if (stack.isOf(ModItems.REPAIR_CLOTH)) return 0;
        if (stack.isOf(ModItems.REPAIR_GLUE)) return 1;
        if (stack.isOf(ModItems.REPAIR_WAX)) return 2;
        return -1;
    }

    private static boolean isRepairMaterial(ItemStack stack) {
        return materialType(stack) >= 0;
    }

    /** 统计外围 8 槽中三种修补材料的现有数量 */
    private int[] countOuterMaterials() {
        int[] counts = new int[3];
        for (int slot = OUTER_SLOT_FIRST; slot <= OUTER_SLOT_LAST; slot++) {
            ItemStack stack = items.get(slot);
            int type = materialType(stack);
            if (type >= 0) {
                counts[type] += stack.getCount();
            }
        }
        return counts;
    }

    /** 外围 8 槽中的材料数量是否满足中心残卷的需求（需求全 0 视为已满足） */
    private boolean hasRequiredMaterials(int[] required) {
        int[] have = countOuterMaterials();
        return have[0] >= required[0] && have[1] >= required[1] && have[2] >= required[2];
    }

    /** 修补完成时按所需数量从外围 8 槽扣除材料，多余材料保留 */
    private void consumeRequiredMaterials(int[] required) {
        int[] need = required.clone();
        for (int slot = OUTER_SLOT_FIRST; slot <= OUTER_SLOT_LAST; slot++) {
            if (need[0] <= 0 && need[1] <= 0 && need[2] <= 0) break;
            ItemStack stack = items.get(slot);
            int type = materialType(stack);
            if (type < 0 || need[type] <= 0) continue;
            int take = Math.min(need[type], stack.getCount());
            stack.decrement(take);
            need[type] -= take;
            if (stack.isEmpty()) {
                items.set(slot, ItemStack.EMPTY);
            }
        }
        markDirty();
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

    /** 卷轴修补台每格只允许放 1 个物品（不堆叠） */
    @Override
    public int getMaxCountPerStack() {
        return 1;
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
            // 外围 8 槽：仅接受修理用布 / 修理用胶 / 修理用蜡
            return isRepairMaterial(stack);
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
