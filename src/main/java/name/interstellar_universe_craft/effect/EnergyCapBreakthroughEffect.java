package name.interstellar_universe_craft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * [能量恢复上限突破]：有益、纯标记效果。
 * 等级（amplifier 0/1/2 → I/II/III）对应 STE 上限加成 +40 / +100 / +200（基础上限 200）。
 * 上限逻辑在 InterstellarUniverseCraftClient 的客户端 tick 中按该效果等级设置。
 */
public class EnergyCapBreakthroughEffect extends StatusEffect {
    public EnergyCapBreakthroughEffect() {
        super(StatusEffectCategory.BENEFICIAL, 0xB06BFF);
    }
}
