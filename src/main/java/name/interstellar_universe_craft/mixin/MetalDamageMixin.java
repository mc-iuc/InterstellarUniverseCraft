package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.damage.ModDamageTypes;
import name.interstellar_universe_craft.effect.ModEffects;
import name.interstellar_universe_craft.element.ElementDamage;
import name.interstellar_universe_craft.element.ElementType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 金属性易伤 MV（仅作用于金属性伤害）：
 * - [金爆]：MV +20%
 * - [锍金爆]：MV +80%
 * 两者均计入同一金属性易伤参数 MV，经 (1 + MV) 乘区结算，不再作为独立乘区叠乘；
 * 受到非金属性伤害且带有 [锍金爆] 时，额外附加「最终扣血 × 12%」的金属性伤害。
 * 金爆/锍金爆自身的金属性伤害也走这里，按 MV 结算一次；附加伤害是金属性伤害，同样再按 MV 结算。
 */
@Mixin(LivingEntity.class)
public abstract class MetalDamageMixin {
    @Shadow
    protected abstract void applyDamage(DamageSource source, float amount);

    @Unique
    private float sulfurBlastingHealthBefore;

    @Inject(method = "modifyAppliedDamage", at = @At("HEAD"), cancellable = true)
    private void applyMetalVulnerability(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if (!ModDamageTypes.isMetal(source)) return;
        LivingEntity self = (LivingEntity) (Object) this;
        LivingEntity attacker = source.getAttacker() instanceof LivingEntity living ? living : null;
        // 按元素伤害公式结算金属性乘区：
        // (1 + D) × [1 − R × (1 − P)] × (1 + V) × C，其中 V 为金属性易伤 MV（含金爆 +20% / 锍金爆 +80%）
        float multiplier = ElementDamage.multiplier(attacker, self, ElementType.METAL);
        if (multiplier != 1.0f) {
            cir.setReturnValue(amount * multiplier);
        }
    }

    @Inject(method = "damage", at = @At("HEAD"))
    private void recordHealthBeforeDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        this.sulfurBlastingHealthBefore = ((LivingEntity) (Object) this).getHealth();
    }

    @Inject(method = "damage", at = @At("RETURN"))
    private void applySulfurBlastingBonusDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.getWorld().isClient) return;
        if (ModDamageTypes.isMetal(source)) return;
        if (!self.hasStatusEffect(ModEffects.SULFUR_METAL_BLASTING)) return;
        if (self.getHealth() <= 0.0f) return;

        // 最终扣血 = 本次伤害实际扣掉的生命值（护甲、抗性、附魔、吸收全部结算之后）
        float finalDamage = this.sulfurBlastingHealthBefore - self.getHealth();
        if (finalDamage <= 0.0f) return;

        // 附加伤害本身是金属性伤害：走 applyDamage（跳过无敌帧），会再次经过 modifyAppliedDamage 按 (1 + MV) 结算
        this.applyDamage(ModDamageTypes.metal(self.getWorld()), finalDamage * 0.12f);
    }
}
