package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.enchantment.ModEnchantments;
import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/**
 * 附魔写入限制：
 * - 锍金之冕暂时无法附魔：任何附魔一律拒绝写入（只能自然携带随机附魔）
 * - 「星改·光束聚合」仅允许存在于锍曲弓上（拦截 /enchant 等路径，非锍曲弓一律拒绝写入）
 * - 「星芒」系列仅允许写入集成器；同系列互斥（全属性与单元素淬锋/击穿/御守同系）；
 *   单件集成器上星芒附魔总数上限 3 个（含时缩）
 */
@Mixin(ItemStack.class)
public class ItemStackEnchantmentMixin {
    @Inject(method = "addEnchantment", at = @At("HEAD"), cancellable = true)
    private void interstellar$restrictEnchantments(Enchantment enchantment, int level, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        // 冠冕暂时无法附魔，只能自然携带附魔
        if (self.isOf(ModItems.SULFUR_METAL_CROWN)) {
            ci.cancel();
            return;
        }
        if (enchantment == ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE) {
            if (!self.isOf(ModItems.INTEGRATOR_SULFUR_BOW)) {
                ci.cancel();
            }
            return;
        }
        if (!(enchantment instanceof StarRadianceEnchantments.StarRadianceEnchantment star)) return;

        // 星芒系列仅可附魔到集成器
        if (!StarRadianceEnchantments.isStarRadianceEnchantable(self.getItem())) {
            ci.cancel();
            return;
        }
        Map<Enchantment, Integer> existing = EnchantmentHelper.get(self);
        // 升级已有同名附魔：不增加数量，也不产生系列冲突
        if (existing.containsKey(enchantment)) return;

        int count = 0;
        for (Enchantment e : existing.keySet()) {
            if (e instanceof StarRadianceEnchantments.StarRadianceEnchantment other) {
                count++;
                // 同系列互斥
                if (other.getSeries() == star.getSeries()) {
                    ci.cancel();
                    return;
                }
            }
        }
        // 星芒附魔总数上限（含时缩）
        if (count >= StarRadianceEnchantments.MAX_PER_ITEM) {
            ci.cancel();
        }
    }
}
