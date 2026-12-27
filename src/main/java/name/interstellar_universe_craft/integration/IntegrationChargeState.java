package name.interstellar_universe_craft.integration;

import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 集成大招 H 键蓄力状态（客户端，按玩家 UUID 区分）。
 * 与 G 键蓄力一致：按住 H 期间按进度每刻持续扣 STE，松开 / STE 不足则失败并返还已扣。
 */
public class IntegrationChargeState {
    public static class State {
        public boolean charging = false;
        public int ticks = 0;
        public int spent = 0;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    public static State get(PlayerEntity player) {
        return STATES.computeIfAbsent(player.getUuid(), k -> new State());
    }

    public static void clear(PlayerEntity player) {
        STATES.remove(player.getUuid());
    }
}
