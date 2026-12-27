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

import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 附魔写入过滤（原版铁砧在创造模式下会跳过 isAcceptableItem 校验，输出通过 EnchantmentHelper.set 整体写入）：
 * - 锍金之冕暂时无法附魔：只保留物品上已自然携带的附魔与原等级，拒绝任何新增 / 升级
 * - 「星改·光束聚合」仅允许存在于锍曲弓上
 * - 「星芒」系列仅允许附魔到集成器；同系列互斥；单件集成器上星芒附魔总数上限 3 个（含时缩）
 */
@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @Inject(method = "set", at = @At("HEAD"), cancellable = true)
    private static void interstellar$restrictEnchantments(Map<Enchantment, Integer> enchantments,
                                                          ItemStack stack, CallbackInfo ci) {
        if (enchantments == null) return;
        Map<Enchantment, Integer> filtered = new LinkedHashMap<>(enchantments);

        // 冠冕暂时无法附魔，只能自然携带附魔：始终保留物品上已有的自然附魔，拒绝任何新增 / 升级 / 移除
        if (stack.isOf(ModItems.SULFUR_METAL_CROWN)) {
            Map<Enchantment, Integer> existing = EnchantmentHelper.get(stack);
            if (!existing.equals(filtered)) {
                EnchantmentHelper.set(existing, stack);
                ci.cancel();
            }
            return;
        }

        boolean changed = false;

        // 星改：仅限锍曲弓
        if (!stack.isOf(ModItems.INTEGRATOR_SULFUR_BOW)
                && filtered.remove(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE) != null) {
            changed = true;
        }

        // 星芒：仅可附魔到集成器；同系列互斥；总数上限 3
        boolean allowed = StarRadianceEnchantments.isStarRadianceEnchantable(stack.getItem());
        Set<StarRadianceEnchantments.Series> seenSeries =
                EnumSet.noneOf(StarRadianceEnchantments.Series.class);
        int kept = 0;
        Iterator<Map.Entry<Enchantment, Integer>> it = filtered.entrySet().iterator();
        while (it.hasNext()) {
            Enchantment e = it.next().getKey();
            if (!(e instanceof StarRadianceEnchantments.StarRadianceEnchantment star)) continue;
            if (!allowed
                    || kept >= StarRadianceEnchantments.MAX_PER_ITEM
                    || !seenSeries.add(star.getSeries())) {
                it.remove();
                changed = true;
            } else {
                kept++;
            }
        }

        if (changed) {
            EnchantmentHelper.set(filtered, stack);
            ci.cancel();
        }
    }
}
