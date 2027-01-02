package name.interstellar_universe_craft.multiblock;

import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.block.entity.RitualInputTableBlockEntity;
import name.interstellar_universe_craft.element.ElementType;
import name.interstellar_universe_craft.item.ManifestStarItem;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 显星体多方块结构（7×7 范围，共 3 层）：
 * <ul>
 *   <li>中心 (0,0) 与四角 (±3,±3)：自下而上「基座 / 输入台」两层
 *       （y=0 仪式基座，y=1 仪式输入台）</li>
 *   <li>内四角 (±2,±2)：自下而上「基座 / 基座 / 棱镜」三层
 *       （y=0、y=1 仪式基座，y=2 棱镜）</li>
 *   <li>7×7 范围内其余列在 y=0..2 均需为空气</li>
 * </ul>
 * 坐标原点 {@code centerBase} 为中心柱最底层的基座位置（结构最低层）。
 * 棱镜朝向不限。
 * <p>
 * 展示物品要求：中心 (0,0) 输入台内必须展示显星体载体，或副属性少于 2 个的显星体-属性（0→1、1→2，最多 2 个副属性）；
 * 四角 (±3,±3) 输入台内必须各自展示一件属性粉尘（目前为叶之粉尘 / 金之粉尘）。
 */
public final class ManifestStarMultiblock {
    /** 7×7 范围：以中心柱为原点的水平半径 */
    public static final int RADIUS = 3;
    /** 结构最大高度层数（y=0..2） */
    public static final int HEIGHT = 3;

    private ManifestStarMultiblock() {
    }

    /** 以中心柱底层基座为原点校验显星体多方块结构是否完整成形 */
    public static boolean isFormed(World world, BlockPos centerBase) {
        return findMismatches(world, centerBase).isEmpty();
    }

    /** 以中心输入台位置为基准校验结构（内部换算到底层基座 centerBase.down()） */
    public static boolean isFormedAtInputTable(World world, BlockPos inputTablePos) {
        return isFormed(world, inputTablePos.down());
    }

    /** 校验 5 个输入台内展示的物品：中心为显星体载体或可加副属性的显星体-属性，四角为属性粉尘 */
    public static boolean hasRequiredDisplayedItems(World world, BlockPos centerBase) {
        // 中心 (0,0)：显星体载体，或尚无副属性的显星体-属性
        ItemStack center = getDisplayed(world, centerBase.up());
        if (!isValidCenterItem(center)) {
            return false;
        }
        // 四角 (±3,±3)：属性粉尘
        for (int sx : new int[]{-RADIUS, RADIUS}) {
            for (int sz : new int[]{-RADIUS, RADIUS}) {
                ItemStack corner = getDisplayed(world, centerBase.add(sx, 1, sz));
                if (!isAttributeDust(corner)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** 中心输入台可接受的物品：显星体载体，或副属性数量少于 2 的显星体-属性（0→1、1→2，已有 2 个则不可再参加仪式） */
    public static boolean isValidCenterItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.isOf(ModItems.MANIFEST_STAR_CARRIER)) return true;
        return ManifestStarItem.canAddSecondary(stack);
    }

    /** 结构成形且 5 个输入台展示物品均符合要求 */
    public static boolean isComplete(World world, BlockPos centerBase) {
        return isFormed(world, centerBase) && hasRequiredDisplayedItems(world, centerBase);
    }

    /** 属性粉尘对应的属性；非属性粉尘返回 null（8 种属性粉尘分别对应 8 个细分元素） */
    public static ElementType getDustElement(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        Item item = stack.getItem();
        if (item == ModItems.DUST_OF_POISON) return ElementType.POISON;
        if (item == ModItems.DUST_OF_ICE) return ElementType.ICE;
        if (item == ModItems.DUST_OF_RAY) return ElementType.RAY;
        if (item == ModItems.DUST_OF_ELECTRICITY) return ElementType.ELECTRICITY;
        if (item == ModItems.DUST_OF_STONE) return ElementType.STONE;
        if (item == ModItems.DUST_OF_METAL) return ElementType.METAL;
        if (item == ModItems.DUST_OF_FOREST) return ElementType.FOREST;
        if (item == ModItems.DUST_OF_LEAF) return ElementType.LEAF;
        return null;
    }

    /** 是否为属性粉尘 */
    public static boolean isAttributeDust(ItemStack stack) {
        return getDustElement(stack) != null;
    }

    private static ItemStack getDisplayed(World world, BlockPos inputTablePos) {
        if (world.getBlockEntity(inputTablePos) instanceof RitualInputTableBlockEntity table) {
            return table.getDisplayed();
        }
        return ItemStack.EMPTY;
    }

    /** 返回结构中不符合要求的位置列表（空列表表示成形），便于调试或高亮缺失位置 */
    public static List<BlockPos> findMismatches(World world, BlockPos centerBase) {
        List<BlockPos> mismatches = new ArrayList<>();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                boolean centerOrCorner = (ax == 0 && az == 0) || (ax == 3 && az == 3);
                boolean innerCorner = ax == 2 && az == 2;
                for (int dy = 0; dy < HEIGHT; dy++) {
                    BlockPos pos = centerBase.add(dx, dy, dz);
                    Block expected = expectedBlock(centerOrCorner, innerCorner, dy);
                    if (expected == null) {
                        if (!world.getBlockState(pos).isAir()) {
                            mismatches.add(pos);
                        }
                    } else if (!world.getBlockState(pos).isOf(expected)) {
                        mismatches.add(pos);
                    }
                }
            }
        }
        return mismatches;
    }

    private static Block expectedBlock(boolean centerOrCorner, boolean innerCorner, int dy) {
        if (centerOrCorner) {
            if (dy == 0) return ModBlocks.RITUAL_PEDESTAL;
            if (dy == 1) return ModBlocks.RITUAL_INPUT_TABLE;
            return null;
        }
        if (innerCorner) {
            if (dy == 0 || dy == 1) return ModBlocks.RITUAL_PEDESTAL;
            if (dy == 2) return ModBlocks.PRISM;
            return null;
        }
        return null;
    }
}
