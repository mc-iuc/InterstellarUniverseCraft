package name.interstellar_universe_craft.starlight;

import name.interstellar_universe_craft.block.ScrollRepairTableBlock;
import name.interstellar_universe_craft.block.StarGazingTableBlock;
import name.interstellar_universe_craft.block.StarStorageTableBlock;
import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.block.entity.StarGazingTableBlockEntity;
import name.interstellar_universe_craft.block.entity.StarStorageTableBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 卷轴修补台与能量管道共用的「星辉」能量网络（独立于星能 STE）。
 * 相邻自动连通：能量管道与三个能量方块（观星台 / 储星台 / 卷轴修补台）互相连通。
 */
public final class StarlightNetwork {
    /** 观星台内部缓冲上限 */
    public static final int GAZING_BUFFER_MAX = 1000;
    /** 观星台收集间隔（刻）：每 20 刻 +1 星辉（1 点/秒） */
    public static final int GAZING_COLLECT_INTERVAL = 20;
    /** 观星台白天消散间隔（刻）：每 20 刻 -1 星辉（1 点/秒） */
    public static final int GAZING_DECAY_INTERVAL = 20;
    /** 观星台向外推送间隔（刻） */
    public static final int GAZING_PUSH_INTERVAL = 10;
    /** 观星台夜间星辉粒子生成间隔（刻）：每 4 刻 1 个（仅视觉） */
    public static final int GAZING_PARTICLE_INTERVAL = 4;
    /** 观星台白天缓冲未清空时向外发散粒子的间隔（刻）：每 5 刻 1 个（仅视觉） */
    public static final int GAZING_DISPERSE_PARTICLE_INTERVAL = 5;
    /** 储星台储有星辉时环绕橙色粒子的间隔（刻）：每 5 刻 1 个（仅视觉） */
    public static final int STORAGE_PARTICLE_INTERVAL = 5;
    /** 储星台储量上限 */
    public static final int STORAGE_MAX = 5000;
    /** 修补总时长（刻）：200 刻 = 10 秒 */
    public static final int REPAIR_TOTAL_TICKS = 200;
    /** 修补每秒消耗（星辉/秒）：20 */
    public static final int REPAIR_ENERGY_PER_SECOND = 20;
    /** 修补每刻消耗（星辉/刻）：1，合计 200 星辉/个 */
    public static final int REPAIR_ENERGY_PER_TICK = REPAIR_ENERGY_PER_SECOND / 20;
    /** 修补单个卷轴总耗能：200 星辉 */
    public static final int REPAIR_TOTAL_ENERGY = REPAIR_TOTAL_TICKS * REPAIR_ENERGY_PER_TICK;
    /** 无星辉供应时修补进度回退间隔（刻）：每 20 刻 -1 进度（1 点/秒） */
    public static final int REPAIR_REGRESS_INTERVAL = 20;
    /** 单次 BFS 最大访问节点数，防止大网络卡顿 */
    public static final int MAX_NODES = 2048;

    private StarlightNetwork() {
    }

    public static boolean isNode(BlockState state) {
        return state.isOf(ModBlocks.ENERGY_PIPE)
                || state.getBlock() instanceof StarGazingTableBlock
                || state.getBlock() instanceof StarStorageTableBlock
                || state.getBlock() instanceof ScrollRepairTableBlock;
    }

    /** 夜间：13000–23000 刻 */
    public static boolean isNight(World world) {
        long time = world.getTimeOfDay() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    /**
     * 从指定位置出发，沿相邻的能量管道 / 能量方块查找所有连通的储星台与观星台。
     * 服务端调用；客户端返回空列表。
     */
    private static void collectNodes(World world, BlockPos origin, List<StarStorageTableBlockEntity> storages,
                                     List<StarGazingTableBlockEntity> gazings) {
        if (world == null || world.isClient || origin == null) return;
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);
        int visitedCount = 0;
        while (!queue.isEmpty() && visitedCount < MAX_NODES) {
            BlockPos current = queue.poll();
            visitedCount++;
            for (Direction direction : Direction.values()) {
                BlockPos next = current.offset(direction);
                if (!visited.add(next)) continue;
                if (!world.isPosLoaded(next.getX(), next.getZ())) continue;
                BlockState state = world.getBlockState(next);
                if (!isNode(state)) continue;
                if (world.getBlockEntity(next) instanceof StarStorageTableBlockEntity storage) {
                    storages.add(storage);
                } else if (world.getBlockEntity(next) instanceof StarGazingTableBlockEntity gazing) {
                    gazings.add(gazing);
                }
                queue.add(next);
            }
        }
    }

    /** 查找与指定位置连通的所有储星台 */
    public static List<StarStorageTableBlockEntity> findStorages(World world, BlockPos origin) {
        if (world == null || world.isClient || origin == null) return Collections.emptyList();
        List<StarStorageTableBlockEntity> storages = new ArrayList<>();
        collectNodes(world, origin, storages, new ArrayList<>());
        return storages;
    }

    /** 查找与指定位置连通的所有观星台（可直接为卷轴修补台供能） */
    public static List<StarGazingTableBlockEntity> findGazingTables(World world, BlockPos origin) {
        if (world == null || world.isClient || origin == null) return Collections.emptyList();
        List<StarGazingTableBlockEntity> gazings = new ArrayList<>();
        collectNodes(world, origin, new ArrayList<>(), gazings);
        return gazings;
    }
}
