package name.interstellar_universe_craft.effect;

import name.interstellar_universe_craft.damage.ModDamageTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * [元素-金] 施加/叠加/转化逻辑。
 * - 每次施加 +1 层（amplifier 0=1层, 1=2层），时长 15s（300刻），命中刷新
 * - 已有 2 层时再施加 → 移除全部 [元素-金]，施加 [金爆]，并瞬间造成 5 点金属性伤害
 */
public class ElementMetalUtil {
    public static final int DURATION = 300; // 15 秒
    public static final int MAX_AMPLIFIER = 1; // amplifier 1 = 2 层
    public static final float BURST_DAMAGE = 5.0f; // 金爆瞬间伤害（2.5 格）

    /** 给目标施加 1 层 [元素-金]；叠满则触发金爆 */
    public static void apply(LivingEntity target) {
        apply(target, null);
    }

    /** 给目标施加 1 层 [元素-金]；叠满则触发金爆（attacker 用于金爆伤害的元素乘区 D/P/C，可为 null） */
    public static void apply(LivingEntity target, LivingEntity attacker) {
        if (target.getWorld().isClient) return;

        StatusEffectInstance current = target.getStatusEffect(ModEffects.ELEMENT_METAL);
        int amp = current == null ? -1 : current.getAmplifier();

        if (amp < MAX_AMPLIFIER) {
            // 0层→1层(amp0)，1层→2层(amp1)；每次刷新时长
            int nextAmp = amp + 1;
            target.addStatusEffect(new StatusEffectInstance(
                    ModEffects.ELEMENT_METAL, DURATION, nextAmp, false, false, true));
        } else {
            // 已满 2 层：移除 [元素-金]，施加 [金爆]
            target.removeStatusEffect(ModEffects.ELEMENT_METAL);
            target.addStatusEffect(new StatusEffectInstance(
                    ModEffects.METAL_BLASTING, 200, 0, false, false, true));

            // 瞬间造成 5 点金属性伤害（受金爆 +20% 加成在伤害计算处统一处理）
            World world = target.getWorld();
            target.damage(attacker != null ? ModDamageTypes.metal(world, attacker) : ModDamageTypes.metal(world),
                    BURST_DAMAGE);
            world.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
    }
}
