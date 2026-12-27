package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.effect.SulfurMetalCrownUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 锍金之冕基础加成触发：
 * 佩戴者以任意伤害来源命中目标（damage 成功结算）后，对佩戴者周围半径 10 格内
 * 所有自身以外生物施加 [锍金之冕] 15 秒；触发冷却 15 秒。
 */
@Mixin(LivingEntity.class)
public abstract class SulfurMetalCrownDamageMixin {
    @Inject(method = "damage", at = @At("RETURN"))
    private void interstellar$triggerCrown(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        LivingEntity target = (LivingEntity) (Object) this;
        if (target.getWorld().isClient) return;
        if (source.getAttacker() instanceof LivingEntity attacker && attacker != target) {
            SulfurMetalCrownUtil.onDamageDealt(attacker, target);
        }
    }
}
