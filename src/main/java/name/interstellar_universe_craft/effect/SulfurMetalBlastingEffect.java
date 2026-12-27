package name.interstellar_universe_craft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * 锍金爆（Sulfur Metal Blasting）：金爆的加强版，纯标记效果。
 * - 金属性易伤 MV +80%（经 (1 + MV) 乘区结算，不再作为独立乘区叠乘）
 * - 受到非金属性伤害时，额外附加「最终扣血 × 12%」的金属性伤害（该伤害本身也按 MV 结算）
 * 实际逻辑由 MetalDamageMixin 统一处理。
 */
public class SulfurMetalBlastingEffect extends StatusEffect {
    public SulfurMetalBlastingEffect() {
        super(StatusEffectCategory.HARMFUL, 0xE8A317);
    }
}
