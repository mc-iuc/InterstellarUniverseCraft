package name.interstellar_universe_craft.integration;

import net.minecraft.item.Item;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 集成大招冷却：按「玩家 + 集成器」分别记录，每个集成器的大招有独立冷却（冷却挂在集成/大招上，不是集成器物品上）。
 * 以服务端世界时间为基准；当前为内存态（服务器重启后清空），后续可改为持久化。
 */
public final class IntegrationCooldown {
    private static final Map<UUID, Map<Item, Long>> END_TIMES = new HashMap<>();

    /** 剩余冷却刻数（0 = 可用） */
    public static long getRemainingTicks(ServerPlayerEntity player, Item integrator) {
        return getRemainingTicks(player.getUuid(), player.getWorld().getTime(), integrator);
    }

    /** 剩余冷却刻数（通用版本，按玩家 UUID + 当前世界时间；客户端在单人环境下也可读取同一份静态数据） */
    public static long getRemainingTicks(UUID playerUuid, long currentTime, Item integrator) {
        Map<Item, Long> map = END_TIMES.get(playerUuid);
        if (map == null) return 0;
        Long end = map.get(integrator);
        if (end == null) return 0;
        return Math.max(0, end - currentTime);
    }

    /** 让指定集成器的大招进入冷却 */
    public static void set(ServerPlayerEntity player, Item integrator, int ticks) {
        if (ticks <= 0) return;
        END_TIMES.computeIfAbsent(player.getUuid(), k -> new HashMap<>())
                .put(integrator, player.getWorld().getTime() + ticks);
    }

    public static void clear(ServerPlayerEntity player) {
        END_TIMES.remove(player.getUuid());
    }
}
