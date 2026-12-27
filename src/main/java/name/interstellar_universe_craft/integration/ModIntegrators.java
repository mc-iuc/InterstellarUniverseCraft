package name.interstellar_universe_craft.integration;

import name.interstellar_universe_craft.integration.ultimate.SulfurBowUltimate;
import name.interstellar_universe_craft.item.ModItems;

/**
 * 集成器 ↔ 集成卡 ↔ 大招 的注册入口。
 * 新增集成器时在此登记：register(集成器, 对应集成卡, 大招实现)。
 */
public final class ModIntegrators {
    public static void registerIntegrators() {
        // 集成器：锍曲弓 ← 集成卡-南冕
        IntegrationRegistry.register(ModItems.INTEGRATOR_SULFUR_BOW,
                ModItems.INTEGRATED_CARD_CORONA_AUSTRALIS,
                new SulfurBowUltimate());
    }
}
