package name.interstellar_universe_craft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * [锍金之冕]：有害 debuff，由佩戴锍金之冕的玩家命中目标时触发，对佩戴者周围生物施加 15 秒。
 * 效果：目标金属性抗性 R 直接 −30%（最低减到 0，不为负），
 * 代入现有伤害公式：MR_eff = max(0, MR − 0.30) × (1 − MP)，
 * 实际计算位于 {@link name.interstellar_universe_craft.element.ElementDamage}。
 */
public class SulfurMetalCrownEffect extends StatusEffect {
    public SulfurMetalCrownEffect() {
        super(StatusEffectCategory.HARMFUL, 0xE8A317);
    }
}
