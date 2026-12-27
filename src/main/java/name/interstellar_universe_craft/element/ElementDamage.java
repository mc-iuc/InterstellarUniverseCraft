package name.interstellar_universe_craft.element;

import name.interstellar_universe_craft.effect.SulfurMetalCrownUtil;
import net.minecraft.entity.LivingEntity;

/**
 * 元素伤害公式结算：
 * T = B × (1 + D) × [1 − R × (1 − P)] × (1 + V) × C × M
 * 本类负责除 B 与 M（原版护甲/附魔/抗性减免）以外的元素乘区：
 * - D / P：攻击者该元素的增伤 / 穿透（含「星芒」系列附魔并入的加成）
 * - R：受击者该元素的抗性（含「星芒」系列附魔并入的加成）；
 *   金属性受击者带有 [锍金之冕] 时 MR_eff = max(0, MR − 0.30)，再乘 (1 − MP)
 * - V：受击者该元素的易伤；金属性使用 {@link MetalVulnerability#get}（含 [金爆] / [锍金爆] 加成）
 * - C：双方大元素归属的克制乘区；任一方为「空」时为 1.0
 * 攻击者未知（如环境伤害）时 D = 0、P = 0、C = 1.0。
 */
public final class ElementDamage {
    private ElementDamage() {
    }

    /** 元素乘区（不含原版减免 M） */
    public static float multiplier(LivingEntity attacker, LivingEntity target, ElementType element) {
        float damageBonus = 0.0f;
        float penetration = 0.0f;
        float restraint = 1.0f;
        if (attacker != null) {
            ElementProfile attackerProfile = ElementAttributes.get(attacker);
            damageBonus = attackerProfile.get(element, ElementParameter.DAMAGE_BONUS);
            penetration = attackerProfile.get(element, ElementParameter.PENETRATION);
            if (target != null) {
                restraint = BigElement.restraintMultiplier(
                        attackerProfile.getBigElement(), ElementAttributes.get(target).getBigElement());
            }
        }
        float resistance = 0.0f;
        float vulnerability = 0.0f;
        if (target != null) {
            ElementProfile targetProfile = ElementAttributes.get(target);
            resistance = targetProfile.get(element, ElementParameter.RESISTANCE);
            // [锍金之冕]：目标金属性抗性直接 −30%（最低减到 0，不为负）
            // MR_eff = max(0, MR − 0.30) × (1 − MP)
            if (element == ElementType.METAL && SulfurMetalCrownUtil.hasDebuff(target)) {
                resistance = Math.max(0.0f, resistance - SulfurMetalCrownUtil.RESISTANCE_REDUCTION);
            }
            vulnerability = element == ElementType.METAL
                    ? MetalVulnerability.get(target)
                    : targetProfile.get(element, ElementParameter.VULNERABILITY);
        }
        float resistanceFactor = Math.max(0.0f, 1.0f - resistance * (1.0f - penetration));
        return (1.0f + damageBonus) * resistanceFactor * (1.0f + vulnerability) * restraint;
    }

    /** 对基础伤害应用元素乘区（不含原版减免 M） */
    public static float apply(LivingEntity attacker, LivingEntity target, ElementType element, float baseDamage) {
        return baseDamage * multiplier(attacker, target, element);
    }
}
