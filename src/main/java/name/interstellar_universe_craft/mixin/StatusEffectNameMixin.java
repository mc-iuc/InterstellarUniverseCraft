package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.effect.ModEffects;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 强能药剂三类效果（能量恢复效率暴增 / 能量恢复上限突破 / 能量恢复持续提升）
 * 的状态名按 amplifier 0/1/2 显示 I / II / III 等级后缀。
 * 原版只在 amplifier >= 1 时追加罗马数字（0 不显示、1 显示 II），无法满足 I/II/III，
 * 因此在物品栏效果描述生成处直接按等级翻译键返回完整名称。
 */
@Mixin(AbstractInventoryScreen.class)
public class StatusEffectNameMixin {
    @Inject(method = "getStatusEffectDescription", at = @At("HEAD"), cancellable = true)
    private void interstellar$leveledEffectName(StatusEffectInstance effect, CallbackInfoReturnable<Text> cir) {
        if (effect.getEffectType() == ModEffects.ENERGY_REGEN_SURGE
                || effect.getEffectType() == ModEffects.ENERGY_CAP_BREAKTHROUGH
                || effect.getEffectType() == ModEffects.ENERGY_REGEN_SUSTAINED) {
            int level = MathHelper.clamp(effect.getAmplifier(), 0, 2) + 1;
            cir.setReturnValue(Text.translatable(effect.getTranslationKey() + "." + level));
        }
    }
}
