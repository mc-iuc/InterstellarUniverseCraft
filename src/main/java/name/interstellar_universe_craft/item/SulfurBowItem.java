package name.interstellar_universe_craft.item;

import name.interstellar_universe_craft.enchantment.ModEnchantments;
import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import name.interstellar_universe_craft.element.ElementType;
import name.interstellar_universe_craft.energy.StarEnergy;
import name.interstellar_universe_craft.entity.SulfurArrowEntity;
import name.interstellar_universe_craft.integration.ultimate.SulfurBowUltimate;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 集成器：锍曲弓 —— 弓的变种，用星能（STE）驱动，不消耗箭矢/耐久。
 *
 * 模式一：长按右键蓄力，松开射 1 条射线，扣 10 STE，射程按蓄力比例。
 * 模式二：按住 G 蓄力（客户端处理），蓄满进入充能状态；充能状态下点右键逐条射 3 次（满射程、不扣 STE）。
 */
public class SulfurBowItem extends BowItem {

    public SulfurBowItem(Settings settings) {
        super(settings);
    }

    /**
     * 重写 use：绕过原版「必须有箭矢」检查（我们用 STE 代替箭）。
     * 充能状态下点右键直接发射一条，不进入蓄力流程。
     */
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        // 按槽位取这把弓自己的状态，不同弓互不影响
        SulfurBowState.State st = SulfurBowState.get(player, SulfurBowState.slotForHand(player, hand));

        if (st.inCooldown()) return TypedActionResult.fail(stack);

        // 充能状态：点右键射一条满射程射线（不扣 STE）
        if (st.isCharged()) {
            if (world.isClient) {
                // 客户端本地扣减图标显示计数，保证每次点击后能量珠立刻变化（3→2→1）
                if (st.displayShots > 0) st.displayShots--;
            } else {
                // 附魔等级以实际发射的这把弓为准（不信任共享状态，防止换弓后串用聚合光束）
                int chargeLevel = EnchantmentHelper.getLevel(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, stack);
                fireArrow(world, player, stack, 1.0f, true, chargeLevel);
                st.shotsLeft--;
                st.chargedTicksLeft--;
                if (chargeLevel >= 1) {
                    // 附魔「星改·光束聚合」：单束射出后立即结束充能并进入对应 CD
                    endCharge(st, chargeLevel, player);
                } else if (st.shotsLeft <= 0 || st.chargedTicksLeft <= 0) {
                    endCharge(st, chargeLevel, player);
                }
            }
            // 还有剩余发数才进入使用状态，避免射完后图标误显示拉弓贴图
            if (st.displayShots > 0) player.setCurrentHand(hand);
            return TypedActionResult.consume(stack);
        }

        // 普通模式：STE < 10 时不能开始右键蓄力；满足后直接进入蓄力（不需要箭矢），由 onStoppedUsing 处理发射
        if (StarEnergy.get() < SulfurBowState.NORMAL_COST) return TypedActionResult.fail(stack);
        player.setCurrentHand(hand);
        return TypedActionResult.consume(stack);
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof PlayerEntity player)) return;

        int slot = SulfurBowState.slotForStack(player, stack);
        if (slot < 0) return; // 不在主手/副手：不处理
        SulfurBowState.State st = SulfurBowState.get(player, slot);

        // CD 期间、充能状态：不处理普通蓄力发射（充能状态在 use 里发射）
        if (st.inCooldown() || st.isCharged()) return;

        int useTicks = getMaxUseTime(stack) - remainingUseTicks;
        float pull = BowItem.getPullProgress(useTicks);
        if (pull <= 0.0f) return;
        if (StarEnergy.get() < SulfurBowState.NORMAL_COST) return; // STE 不足，无法发射

        if (!world.isClient) {
            StarEnergy.add(-SulfurBowState.NORMAL_COST);
            fireArrow(world, player, stack, pull, false, 0);
        }
    }

    /**
     * 发射一条射线（自定义箭矢）。
     * @param pull 蓄力比例(0~1)，决定初速度即射程
     * @param fullRange 充能状态满射程（pull 固定 1.0）
     * @param chargeLevel G 充能时弓的「星改·光束聚合」等级（0=无附魔原 3 发；1/2/3=单束聚合光束）
     */
    private void fireArrow(World world, PlayerEntity player, ItemStack stack, float pull, boolean fullRange, int chargeLevel) {
        SulfurArrowEntity arrow = new SulfurArrowEntity(world, player);
        // 原版弓：speed = pull * 3.0；充值状态固定满射程
        float speed = (fullRange ? 1.0f : pull) * 3.0f;
        // 聚合光束：适当降低飞行速度，使螺旋伴随粒子轨迹更清晰（普通射线速度不变）
        if (chargeLevel >= 1) {
            speed *= SulfurArrowEntity.CONVERGENCE_SPEED_FACTOR;
        }
        // 方向严格跟随玩家准心（pitch/yaw），不继承玩家自身的移动/跳跃速度，避免跳起时射线向下偏
        Vec3d dir = player.getRotationVec(1.0f);
        arrow.setVelocity(dir.x, dir.y, dir.z, speed, 0.0f);
        // 固定伤害：箭矢每刻按速度反算 damage 字段，抵消原版「伤害=速度×damage」的衰减
        double damage;
        int layers;
        if (chargeLevel >= 1) {
            // 聚合光束：3.0 × 3 × 倍率（I=1.3 / II=1.6 / III=2.0），命中一次性施加 3 层[元素-金] → 触发金爆
            damage = chargeLevel == 1 ? 11.7 : (chargeLevel == 2 ? 14.4 : 18.0);
            layers = 3;
        } else {
            damage = 3.0;
            layers = 1;
        }
        arrow.setFixedDamage(damage);
        arrow.setMetalLayers(layers);
        world.spawnEntity(arrow);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f,
                1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + pull * 0.5f);
    }

    /** 充能结束：按附魔等级进入 5/6/7 秒 CD（无附魔 100 刻）；大招「锍金爆领域」存续期间不产生 CD */
    private void endCharge(SulfurBowState.State st, int chargeLevel, PlayerEntity player) {
        st.charged = false;
        st.shotsLeft = 0;
        st.displayShots = 0;
        st.chargedTicksLeft = 0;
        int cd = SulfurBowUltimate.isDomainActive(player) ? 0
                : StarRadianceEnchantments.scaleCooldown(player, SulfurBowState.cooldownFor(chargeLevel));
        st.cooldownTicksLeft = cd;
        st.cooldownTotalTicks = cd;
        st.chargeLevel = 0;
    }

    /** 物品栏悬停提示：默认简化描述；按住 W 展开技能详情。数值全部取自实际常量/附魔状态，随实现自动变化 */
    @Override
    public void appendTooltip(ItemStack stack, World world, java.util.List<Text> tooltip, TooltipContext context) {
        int chargeLevel = EnchantmentHelper.getLevel(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, stack);
        int skillCd = StarRadianceEnchantments.scaleCooldown(stack, SulfurBowState.cooldownFor(chargeLevel));
        boolean detailed = world != null && world.isClient && name.interstellar_universe_craft.client.ClientKeyState.isWDown();

        if (!detailed) {
            // 简化描述
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.1",
                    String.valueOf(SulfurBowState.NORMAL_COST)));
            if (chargeLevel > 0) {
                tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.2_star_reform"));
            } else {
                tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.2",
                        seconds(SulfurBowState.CHARGED_DURATION),
                        String.valueOf(SulfurBowState.CHARGED_SHOTS)));
            }
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.3"));
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.hint")
                    .formatted(net.minecraft.util.Formatting.GRAY));
            appendManifestTooltip(stack, tooltip);
            return;
        }

        // 按住 W：完整技能详情
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.1",
                String.valueOf(SulfurBowState.NORMAL_COST)));
        if (chargeLevel > 0) {
            // 附魔「星改·光束聚合」：直接替换 [技能] 行描述
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.2_star_reform",
                    String.valueOf(SulfurBowState.gChargeCostFor(chargeLevel)), seconds(skillCd)));
        } else {
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.2",
                    seconds(SulfurBowState.CHARGED_DURATION),
                    String.valueOf(SulfurBowState.CHARGED_SHOTS),
                    String.valueOf(SulfurBowState.gChargeCostFor(chargeLevel)),
                    seconds(skillCd)));
        }

        // 时缩只缩减领域结束后的冷却（COOLDOWN_AFTER_DOMAIN），领域存续的 DOMAIN_TICKS 不打折
        int cdAfterDomain = StarRadianceEnchantments.scaleCooldown(stack, SulfurBowUltimate.COOLDOWN_AFTER_DOMAIN);
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3a",
                seconds(SulfurBowUltimate.CHARGE_TICKS),
                String.valueOf(SulfurBowUltimate.STE_COST)));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3b",
                number(name.interstellar_universe_craft.entity.MetalDomainEntity.RADIUS),
                seconds(SulfurBowUltimate.DOMAIN_TICKS)));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3c"));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3d",
                seconds(cdAfterDomain)));
        appendManifestTooltip(stack, tooltip);
    }

    /** 集成锻造台产出的成品备注显星体属性：主属性 + 0–2 行副属性 */
    private static void appendManifestTooltip(ItemStack stack, java.util.List<Text> tooltip) {
        ElementType primary = IntegratorManifestData.getPrimary(stack);
        if (primary == null) return;
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.manifest_primary",
                primary.getDisplayName()).formatted(net.minecraft.util.Formatting.GRAY));
        for (ElementType secondary : IntegratorManifestData.getSecondaries(stack)) {
            tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integrator_sulfur_bow.manifest_secondary",
                    secondary.getDisplayName()).formatted(net.minecraft.util.Formatting.GRAY));
        }
    }

    /** 刻 → 秒（整数秒不带小数，否则保留必要小数） */
    private static String seconds(int ticks) {
        return number(ticks / 20.0);
    }

    private static String number(double value) {
        if (value == Math.rint(value)) return Long.toString((long) value);
        String s = String.format(java.util.Locale.ROOT, "%.2f", value);
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }
}
