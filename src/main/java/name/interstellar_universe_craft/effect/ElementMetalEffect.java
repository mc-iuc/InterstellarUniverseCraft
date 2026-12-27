package name.interstellar_universe_craft.effect;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

/**
 * [元素-金]：有害、纯技术标记，无实际效果。
 * 最多 2 层，叠满再 +1 层转化为 [金爆]（转化逻辑在施加处处理）。
 */
public class ElementMetalEffect extends StatusEffect {
    public ElementMetalEffect() {
        super(StatusEffectCategory.HARMFUL, 0xFFD700);
    }

    // 纯标记效果：不重写 applyUpdateEffect / canApplyUpdateEffect，无实际作用
}
