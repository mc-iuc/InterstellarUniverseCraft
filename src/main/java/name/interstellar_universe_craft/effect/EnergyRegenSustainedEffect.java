package name.interstellar_universe_craft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * [能量恢复持续提升]：有益、纯标记效果。
 * 等级（amplifier 0/1/2 → I/II/III）对应 STE 自然恢复速率 8 / 11 / 15 每秒。
 * 恢复逻辑在 InterstellarUniverseCraftClient 的客户端 tick 中按该效果等级判断。
 */
public class EnergyRegenSustainedEffect extends StatusEffect {
    public EnergyRegenSustainedEffect() {
        super(StatusEffectCategory.BENEFICIAL, 0x33CCFF);
    }
}
