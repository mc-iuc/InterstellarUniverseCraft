package name.interstellar_universe_craft.effect;

import name.interstellar_universe_craft.damage.ModDamageTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * 金爆（Metal Blasting）：持续期间每 1 秒造成 1.0 点金属性伤害。
 * 颜色 0xFFD700 为金色。
 * 金属性易伤 MV +20% 由 MetalDamageMixin 统一处理（含金爆自身伤害）。
 */
public class MetalBlastingEffect extends StatusEffect {
    public MetalBlastingEffect() {
        super(StatusEffectCategory.HARMFUL, 0xFFD700);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        // 20 刻 = 1 秒；age 是实体存活的刻数
        if (entity.age % 20 == 0) {
            entity.damage(ModDamageTypes.metal(entity.getWorld()), 1.0f);
        }
    }
}
