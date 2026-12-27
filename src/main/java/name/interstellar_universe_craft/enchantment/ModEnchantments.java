package name.interstellar_universe_craft.enchantment;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 自定义附魔注册。
 * 星改·光束聚合（star_reform_beam_convergence）：
 * - 仅可应用于锍曲弓（isAcceptableItem 只接受 INTEGRATOR_SULFUR_BOW）
 * - 最大 III 级；不进入附魔台随机池 / 村民附魔书交易，仅可通过附魔书 + 铁砧应用
 * - 效果逻辑见 SulfurBowItem（G 充能发射）与 InterstellarUniverseCraftClient（G 蓄力扣费）
 */
public class ModEnchantments {
    public static final Enchantment STAR_REFORM_BEAM_CONVERGENCE = Registry.register(
            Registries.ENCHANTMENT,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "star_reform_beam_convergence"),
            new StarReformBeamConvergenceEnchantment()
    );

    public static void registerEnchantments() {
        // 触发「星芒」系列 28 个通用属性附魔的静态注册
        StarRadianceEnchantments.register();
        InterstellarUniverseCraft.LOGGER.info("Registering enchantments for " + InterstellarUniverseCraft.MOD_ID);
    }

    public static class StarReformBeamConvergenceEnchantment extends Enchantment {
        public StarReformBeamConvergenceEnchantment() {
            super(Enchantment.Rarity.RARE, EnchantmentTarget.BOW,
                    new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
        }

        @Override
        public int getMinLevel() {
            return 1;
        }

        @Override
        public int getMaxLevel() {
            return 3;
        }

        @Override
        public int getMinPower(int level) {
            return 15 + (level - 1) * 9;
        }

        @Override
        public int getMaxPower(int level) {
            return getMinPower(level) + 15;
        }

        /** 仅允许锍曲弓接受该附魔（1.20.4 Yarn 中对应方法名为 isAcceptableItem） */
        @Override
        public boolean isAcceptableItem(ItemStack stack) {
            return stack.isOf(ModItems.INTEGRATOR_SULFUR_BOW);
        }

        /** 不进入附魔台随机池 */
        @Override
        public boolean isAvailableForRandomSelection() {
            return false;
        }

        /** 不出现在村民附魔书交易中 */
        @Override
        public boolean isAvailableForEnchantedBookOffer() {
            return false;
        }
    }
}
