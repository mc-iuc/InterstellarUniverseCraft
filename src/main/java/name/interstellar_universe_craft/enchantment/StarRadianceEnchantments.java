package name.interstellar_universe_craft.enchantment;

import dev.emi.trinkets.api.TrinketsApi;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.element.ElementParameter;
import name.interstellar_universe_craft.element.ElementProfile;
import name.interstellar_universe_craft.element.ElementType;
import name.interstellar_universe_craft.integration.IntegrationRegistry;
import name.interstellar_universe_craft.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 通用属性附魔「星芒」系列（与改造集成器技能的「星改」系列区分）。
 * - 生效目标：所有集成器（目前为锍曲弓）与锍金之冕；集成器手持或冠冕槽装备时生效，可与「星改·光束聚合」共存
 * - 获取目标：仅集成器可被附魔（附魔书 + 铁砧）；锍金之冕暂时无法附魔，只能自然携带随机星芒附魔
 * - 共 28 个附魔，各 I/II/III 三级：
 *   · 星芒·时缩：集成技能(G) 与集成释放(大招 H) 冷却 −10% / −25% / −40%
 *   · 星芒·淬锋：8 元素增伤 D 全 +5% / +13% / +30%
 *   · 星芒·击穿：8 元素穿透 P 全 +5% / +13% / +30%
 *   · 星芒·御守：8 元素抗性 R 全 +5% / +13% / +30%
 *   · 星芒·⌈元素⌋淬锋/击穿/御守：该元素 D/P/R +15% / +30% / +60%（8 元素各一条）
 * - 同系列互斥：全属性淬锋与任一单元素淬锋同属「淬锋」系，只能存在一个；击穿、御守同理
 * - 一件集成器 / 冠冕上星芒附魔总数上限 3 个（含时缩）
 */
public final class StarRadianceEnchantments {
    /** 同系列互斥分组：时缩独立；淬锋/击穿/御守各自成系（全属性与单元素同系） */
    public enum Series {
        TIME,
        DAMAGE,      // 淬锋
        PENETRATION, // 击穿
        RESISTANCE   // 御守
    }

    /** 时缩冷却缩减：I/II/III = −10% / −25% / −40% */
    private static final float[] TIME_REDUCTION = {0.10f, 0.25f, 0.40f};
    /** 全属性 D/P/R 加成：I/II/III = +5% / +13% / +30% */
    private static final float[] ALL_VALUES = {0.05f, 0.13f, 0.30f};
    /** 单元素 D/P/R 加成：I/II/III = +15% / +30% / +60% */
    private static final float[] SINGLE_VALUES = {0.15f, 0.30f, 0.60f};

    /** 单件集成器 / 冠冕上星芒附魔总数上限（含时缩） */
    public static final int MAX_PER_ITEM = 3;

    public static final Enchantment TIME_REDUCTION_ENCHANTMENT;

    private static final Map<Series, Enchantment> GLOBAL = new EnumMap<>(Series.class);
    private static final Map<Series, Map<ElementType, Enchantment>> PER_ELEMENT = new EnumMap<>(Series.class);
    private static final List<Enchantment> ALL = new ArrayList<>();

    static {
        TIME_REDUCTION_ENCHANTMENT = register("star_radiance_time_reduction",
                new StarRadianceEnchantment(Series.TIME, null));

        GLOBAL.put(Series.DAMAGE, register("star_radiance_all_damage",
                new StarRadianceEnchantment(Series.DAMAGE, null)));
        GLOBAL.put(Series.PENETRATION, register("star_radiance_all_penetration",
                new StarRadianceEnchantment(Series.PENETRATION, null)));
        GLOBAL.put(Series.RESISTANCE, register("star_radiance_all_resistance",
                new StarRadianceEnchantment(Series.RESISTANCE, null)));

        for (Series series : new Series[]{Series.DAMAGE, Series.PENETRATION, Series.RESISTANCE}) {
            Map<ElementType, Enchantment> map = new EnumMap<>(ElementType.class);
            PER_ELEMENT.put(series, map);
            for (ElementType element : ElementType.values()) {
                String suffix = seriesSuffix(series);
                String id = "star_radiance_" + element.name().toLowerCase(Locale.ROOT) + "_" + suffix;
                map.put(element, register(id, new StarRadianceEnchantment(series, element)));
            }
        }
    }

    private StarRadianceEnchantments() {
    }

    /** 触发静态初始化（注册全部 28 个附魔） */
    public static void register() {
        // 类加载时静态块已完成注册
    }

    private static Enchantment register(String path, Enchantment enchantment) {
        Enchantment registered = Registry.register(Registries.ENCHANTMENT,
                new Identifier(InterstellarUniverseCraft.MOD_ID, path), enchantment);
        ALL.add(registered);
        return registered;
    }

    private static String seriesSuffix(Series series) {
        return switch (series) {
            case DAMAGE -> "damage";
            case PENETRATION -> "penetration";
            case RESISTANCE -> "resistance";
            default -> "time";
        };
    }

    /** 全部 28 个星芒附魔（注册顺序） */
    public static List<Enchantment> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static boolean isStarRadiance(Enchantment enchantment) {
        return enchantment instanceof StarRadianceEnchantment;
    }

    /** 是否属于星芒系列且为指定系列 */
    public static boolean isSeries(Enchantment enchantment, Series series) {
        return enchantment instanceof StarRadianceEnchantment sr && sr.series == series;
    }

    private static float levelValue(float[] values, int level) {
        if (level <= 0) return 0.0f;
        return values[Math.min(level, values.length) - 1];
    }

    /** 星芒附魔可自然携带 / 生效的物品：所有集成器 + 锍金之冕 */
    public static boolean isStarRadianceTarget(Item item) {
        return IntegrationRegistry.get(item) != null || item == ModItems.SULFUR_METAL_CROWN;
    }

    /** 星芒附魔可被附魔（附魔台 / 铁砧 / 命令写入）的物品：仅集成器；锍金之冕暂时无法附魔 */
    public static boolean isStarRadianceEnchantable(Item item) {
        return IntegrationRegistry.get(item) != null;
    }

    /**
     * 当前生效的星芒附魔来源：
     * - 手持的集成器（主手 + 副手）
     * - Trinkets 已装备物品（冠冕槽中的锍金之冕等）
     */
    private static List<ItemStack> activeStacks(LivingEntity entity) {
        if (entity == null) return Collections.emptyList();
        List<ItemStack> result = new ArrayList<>(3);
        ItemStack main = entity.getMainHandStack();
        if (IntegrationRegistry.get(main.getItem()) != null) result.add(main);
        ItemStack off = entity.getOffHandStack();
        if (off != main && IntegrationRegistry.get(off.getItem()) != null) result.add(off);
        TrinketsApi.getTrinketComponent(entity).ifPresent(component ->
                component.forEach((slot, stack) -> {
                    if (!stack.isEmpty() && isStarRadianceTarget(stack.getItem())) {
                        result.add(stack);
                    }
                }));
        return result;
    }

    /** 冷却缩减比例（0.10 / 0.25 / 0.40）；取所有生效来源中的最高等级 */
    public static float cooldownReduction(LivingEntity entity) {
        float reduction = 0.0f;
        for (ItemStack stack : activeStacks(entity)) {
            int level = EnchantmentHelper.getLevel(TIME_REDUCTION_ENCHANTMENT, stack);
            reduction = Math.max(reduction, levelValue(TIME_REDUCTION, level));
        }
        return reduction;
    }

    /** 冷却倍率（1 − 缩减），用于 G 技能与 H 大招冷却 */
    public static float cooldownMultiplier(LivingEntity entity) {
        return 1.0f - cooldownReduction(entity);
    }

    /** 按冷却倍率缩放冷却刻数（0 保持 0） */
    public static int scaleCooldown(LivingEntity entity, int ticks) {
        if (ticks <= 0) return 0;
        return Math.max(1, Math.round(ticks * cooldownMultiplier(entity)));
    }

    /** 按单件物品上的「星芒·时缩」缩放冷却刻数（供物品介绍展示实际 Cd，0 保持 0） */
    public static int scaleCooldown(ItemStack stack, int ticks) {
        if (ticks <= 0) return 0;
        int level = EnchantmentHelper.getLevel(TIME_REDUCTION_ENCHANTMENT, stack);
        return Math.max(1, Math.round(ticks * (1.0f - levelValue(TIME_REDUCTION, level))));
    }

    /** 元素增伤 D 加成（淬锋：全属性 + 单元素，可叠加） */
    public static float damageBonus(LivingEntity entity, ElementType element) {
        return elementBonus(entity, element, Series.DAMAGE);
    }

    /** 元素穿透 P 加成（击穿：全属性 + 单元素，可叠加） */
    public static float penetrationBonus(LivingEntity entity, ElementType element) {
        return elementBonus(entity, element, Series.PENETRATION);
    }

    /** 元素抗性 R 加成（御守：全属性 + 单元素，可叠加） */
    public static float resistanceBonus(LivingEntity entity, ElementType element) {
        return elementBonus(entity, element, Series.RESISTANCE);
    }

    private static float elementBonus(LivingEntity entity, ElementType element, Series series) {
        float total = 0.0f;
        Enchantment global = GLOBAL.get(series);
        Enchantment single = PER_ELEMENT.get(series).get(element);
        for (ItemStack stack : activeStacks(entity)) {
            total += levelValue(ALL_VALUES, EnchantmentHelper.getLevel(global, stack));
            total += levelValue(SINGLE_VALUES, EnchantmentHelper.getLevel(single, stack));
        }
        return total;
    }

    /** 该实体当前生效来源（手持集成器 / 已装备冠冕）是否带有任意元素类星芒附魔（D/P/R） */
    public static boolean hasAnyElementBonus(LivingEntity entity) {
        for (ItemStack stack : activeStacks(entity)) {
            Map<Enchantment, Integer> enchants = EnchantmentHelper.get(stack);
            for (Enchantment e : enchants.keySet()) {
                if (e instanceof StarRadianceEnchantment sr
                        && (sr.series == Series.DAMAGE || sr.series == Series.PENETRATION || sr.series == Series.RESISTANCE)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 把星芒附魔提供的 D/P/R 加成并入实体元素档案，返回新的档案（不修改原档案）。
     * 无任何元素加成时返回 base 本身。
     */
    public static ElementProfile applyElementBonuses(LivingEntity entity, ElementProfile base) {
        if (!hasAnyElementBonus(entity)) return base;
        ElementType[] elements = ElementType.values();
        ElementParameter[] params = ElementParameter.values();
        float[][] values = new float[elements.length][params.length];
        for (ElementType e : elements) {
            for (ElementParameter p : params) {
                values[e.ordinal()][p.ordinal()] = base.get(e, p);
            }
            values[e.ordinal()][ElementParameter.DAMAGE_BONUS.ordinal()] += damageBonus(entity, e);
            values[e.ordinal()][ElementParameter.PENETRATION.ordinal()] += penetrationBonus(entity, e);
            values[e.ordinal()][ElementParameter.RESISTANCE.ordinal()] += resistanceBonus(entity, e);
        }
        return ElementProfile.of(base.getBigElement(), values);
    }

    /** 星芒附魔实现：生效于集成器 / 锍金之冕；可被附魔的仅集成器；不可附魔台随机获取 / 村民交易；同系列互斥 */
    public static class StarRadianceEnchantment extends Enchantment {
        private final Series series;
        private final ElementType element; // null = 时缩 / 全属性

        public StarRadianceEnchantment(Series series, ElementType element) {
            super(Enchantment.Rarity.RARE, EnchantmentTarget.BOW,
                    new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
            this.series = series;
            this.element = element;
        }

        public Series getSeries() {
            return series;
        }

        /** 单元素附魔对应的元素；全属性 / 时缩为 null */
        public ElementType getElement() {
            return element;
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

        /** 仅可被附魔到集成器（目前为锍曲弓）；锍金之冕暂时无法附魔（仅自然携带） */
        @Override
        public boolean isAcceptableItem(ItemStack stack) {
            return isStarRadianceEnchantable(stack.getItem());
        }

        /** 同系列互斥：全属性与单元素淬锋同系；击穿、御守同理；不同系列与星改可共存 */
        @Override
        protected boolean canAccept(Enchantment other) {
            if (!super.canAccept(other)) return false;
            if (other instanceof StarRadianceEnchantment sr) {
                if (this == sr) return true;
                return this.series != sr.series;
            }
            return true;
        }

        @Override
        public boolean isAvailableForRandomSelection() {
            return false;
        }

        @Override
        public boolean isAvailableForEnchantedBookOffer() {
            return false;
        }
    }
}
