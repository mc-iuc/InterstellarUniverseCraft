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
 * 卷轴修补台、集成锻造台与能量管道共用的「星辉」能量网络（独立于星能 STE）。
 * 连通规则：
 * - 能量管道是通用通路：与相邻的能量管道 / 观星台 / 储星台 / 仪式基座连通，但不直接连接需星辉供应的交互方块；
 * - 仪式基座是单向向上通路：只向上传输，正上方为仪式基座、能量管道或需星辉供应的交互方块（卷轴修补台、仪式输入台、集成锻造台）时连通；
 * - 卷轴修补台、仪式输入台与集成锻造台只能由正下方的仪式基座向上供能，不能经能量管道或其他方向取能；
 * - 其余方块之间（观星台、储星台、卷轴修补台、仪式输入台、集成锻造台、仪式基座）不能直接相邻互传，星辉必须经能量管道（或基座向上）传输。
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
    /** 仪式输入台激活所需星辉（每个输入台各需 100 星辉） */
    public static final int INPUT_TABLE_STARLIGHT_MAX = 100;
    /** 仪式输入台每刻从网络抽取的星辉 */
    public static final int INPUT_TABLE_CHARGE_PER_TICK = 1;
    /** 集成锻造台单次合成消耗的星辉 */
    public static final int FORGE_CRAFT_STARLIGHT_COST = 500;
    /** 集成锻造台单次合成耗时（刻）：100 刻 = 5 秒 */
    public static final int FORGE_CRAFT_TICKS = 100;

    private StarlightNetwork() {
    }

    public static boolean isNode(BlockState state) {
        return state.isOf(ModBlocks.ENERGY_PIPE)
                || state.isOf(ModBlocks.RITUAL_PEDESTAL)
                || state.isOf(ModBlocks.RITUAL_INPUT_TABLE)
                || state.isOf(ModBlocks.INTEGRATION_FORGE_TABLE)
                || state.getBlock() instanceof StarGazingTableBlock
                || state.getBlock() instanceof StarStorageTableBlock
                || state.getBlock() instanceof ScrollRepairTableBlock;
    }

    /** 需星辉供应的交互方块（卷轴修补台、仪式输入台、集成锻造台）：只能由正下方的仪式基座向上给它传输星辉 */
    public static boolean isStarlightConsumer(BlockState state) {
        return state.getBlock() instanceof ScrollRepairTableBlock
                || state.isOf(ModBlocks.RITUAL_INPUT_TABLE)
                || state.isOf(ModBlocks.INTEGRATION_FORGE_TABLE);
    }

    /** 能量管道可连接的方块：管道 / 观星台 / 储星台 / 仪式基座（不含需星辉供应的交互方块，它们由基座向上供能） */
    public static boolean isPipeConnectable(BlockState state) {
        return isNode(state) && !isStarlightConsumer(state);
    }

    /**
     * 沿 direction（from 在 to 的该方向反侧）从 from 向 to 传输星辉是否连通：
     * - 能量管道是通用通路，与管道 / 观星台 / 储星台 / 仪式基座双向连通（不直接连接需星辉供应的交互方块）；
     * - 仪式基座只向上连通：正上方为仪式基座、能量管道或需星辉供应的交互方块时连通；
     * - 卷轴修补台 / 仪式输入台 / 集成锻造台只接受正下方仪式基座的向上供能。
     */
    public static boolean canTransmit(BlockState from, BlockState to, Direction direction) {
        if (!isNode(from) || !isNode(to)) return false;
        if (from.isOf(ModBlocks.ENERGY_PIPE) || to.isOf(ModBlocks.ENERGY_PIPE)) {
            return isPipeConnectable(from) && isPipeConnectable(to);
        }
        if (direction == Direction.UP && from.isOf(ModBlocks.RITUAL_PEDESTAL)) {
            return to.isOf(ModBlocks.RITUAL_PEDESTAL) || isStarlightConsumer(to);
        }
        return false;
    }

    /** BFS 遍历用：正向或反向连通均可走（查找上游来源 / 下游目标） */
    public static boolean canPassThrough(BlockState from, BlockState to, Direction direction) {
        return canTransmit(from, to, direction) || canTransmit(to, from, direction.getOpposite());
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
            BlockState currentState = world.getBlockState(current);
            for (Direction direction : Direction.values()) {
                BlockPos next = current.offset(direction);
                if (!visited.add(next)) continue;
                if (!world.isPosLoaded(next.getX(), next.getZ())) continue;
                BlockState state = world.getBlockState(next);
                if (!canPassThrough(currentState, state, direction)) continue;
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
