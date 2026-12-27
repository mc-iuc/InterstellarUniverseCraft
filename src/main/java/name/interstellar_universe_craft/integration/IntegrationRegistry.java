package name.interstellar_universe_craft.integration;

import net.minecraft.item.Item;

import java.util.HashMap;
import java.util.Map;

/**
 * 集成器 ↔ 集成卡 ↔ 大招 的绑定表。
 * 规则：特定卡对应特定集成器；集成器决定大招，卡是解锁条件。
 */
public final class IntegrationRegistry {
    public record Entry(Item integrator, Item card, IntegratorUltimate ultimate) {}

    private static final Map<Item, Entry> BY_INTEGRATOR = new HashMap<>();

    public static void register(Item integrator, Item card, IntegratorUltimate ultimate) {
        BY_INTEGRATOR.put(integrator, new Entry(integrator, card, ultimate));
    }

    public static Entry get(Item integrator) {
        return BY_INTEGRATOR.get(integrator);
    }
}
