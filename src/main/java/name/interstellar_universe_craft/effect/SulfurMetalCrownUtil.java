package name.interstellar_universe_craft.effect;

import dev.emi.trinkets.api.TrinketsApi;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.element.MetalVulnerability;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 锍金之冕的基础加成与 [锍金之冕] debuff：
 * - 佩戴者（Trinkets 冠冕槽装备锍金之冕）以任意伤害来源命中目标时触发
 * - 以佩戴者为中心半径 10 格内所有自身以外生物施加 [锍金之冕] 15 秒
 * - 触发冷却 15 秒（按佩戴者 UUID 记录）
 * - debuff 使目标金属性抗性 R 直接 −30%（最低 0），在 ElementDamage 中按
 *   MR_eff = max(0, MR − 0.30) × (1 − MP) 代入现有公式
 */
public final class SulfurMetalCrownUtil {
    /** 触发范围半径（格） */
    public static final double RADIUS = 10.0;
    /** [锍金之冕] 持续时间（刻）：15 秒 */
    public static final int DEBUFF_DURATION = 300;
    /** 触发冷却（刻）：15 秒 */
    public static final int TRIGGER_COOLDOWN = 300;
    /** 金属性抗性直接减少量：0.30 = −30% */
    public static final float RESISTANCE_REDUCTION = 0.30f;

    private static final Identifier EFFECT_ID =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "sulfur_metal_crown");
    /** 佩戴者 UUID → 冷却结束的世界刻 */
    private static final Map<UUID, Long> COOLDOWN_UNTIL = new HashMap<>();

    private SulfurMetalCrownUtil() {
    }

    /** 实体是否在 Trinkets 冠冕槽装备了锍金之冕 */
    public static boolean isWearingCrown(LivingEntity entity) {
        if (entity == null) return false;
        return TrinketsApi.getTrinketComponent(entity)
                .map(component -> component.isEquipped(stack -> stack.isOf(ModItems.SULFUR_METAL_CROWN)))
                .orElse(false);
    }

    /** 目标是否带有 [锍金之冕] debuff */
    public static boolean hasDebuff(LivingEntity entity) {
        return entity != null && MetalVulnerability.hasEffect(entity, ModEffects.SULFUR_METAL_CROWN, EFFECT_ID);
    }

    /**
     * 佩戴者对目标造成伤害后调用（服务端）。
     * 冷却结束时对佩戴者周围半径 10 格内所有其他存活生物施加 [锍金之冕]。
     */
    public static void onDamageDealt(LivingEntity attacker, LivingEntity target) {
        if (attacker == null || attacker.getWorld().isClient) return;
        if (attacker == target) return;
        if (!isWearingCrown(attacker)) return;

        long now = attacker.getWorld().getTime();
        Long until = COOLDOWN_UNTIL.get(attacker.getUuid());
        if (until != null && now < until) return;

        applyDebuffAround(attacker);
        COOLDOWN_UNTIL.put(attacker.getUuid(), now + TRIGGER_COOLDOWN);
    }

    private static void applyDebuffAround(LivingEntity wearer) {
        World world = wearer.getWorld();
        double r = RADIUS;
        Box box = new Box(
                wearer.getX() - r, wearer.getY() - r, wearer.getZ() - r,
                wearer.getX() + r, wearer.getY() + r, wearer.getZ() + r);
        List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, box,
                e -> e != wearer && e.isAlive() && !e.isSpectator()
                        && e.squaredDistanceTo(wearer) <= r * r);
        for (LivingEntity target : targets) {
            target.addStatusEffect(new StatusEffectInstance(
                    ModEffects.SULFUR_METAL_CROWN, DEBUFF_DURATION, 0, false, true, true));
        }
    }
}
