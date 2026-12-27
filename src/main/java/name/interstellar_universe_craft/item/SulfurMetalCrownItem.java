package name.interstellar_universe_craft.item;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketEnums;
import dev.emi.trinkets.api.TrinketItem;
import name.interstellar_universe_craft.effect.SulfurMetalCrownUtil;
import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 锍金之冕：可装备到 Trinkets 的「冠冕槽」（crown/crown），不可合成。
 * - 产出方式待定（后续由自设计遗迹产出），当前无战利品表/合成配方
 * - 三种品质：残缺（0 个星芒附魔）/ 普通（1 个）/ 传奇（2 个）
 * - 附魔从全部 28 个星芒附魔中随机抽取，遵守同系列互斥，等级 I~III 随机
 * - 冠冕暂时无法附魔（附魔台 / 铁砧 / 命令均不可写入），只能自然携带上述随机附魔
 * - 基础加成见 {@link SulfurMetalCrownUtil}：命中目标时对周围生物施加 [锍金之冕]（金属性抗性 −30%）
 * - 死亡保留（DropRule.KEEP）
 */
public class SulfurMetalCrownItem extends TrinketItem {
    public static final String QUALITY_NBT_KEY = "CrownQuality";

    /** 品质：id 写入物品 NBT；enchantCount 为随机携带的星芒附魔数量 */
    public enum Quality {
        DAMAGED("damaged", 0, 0),
        NORMAL("normal", 1, 1),
        LEGENDARY("legendary", 2, 2);

        private final String key;
        private final int id;
        private final int enchantCount;

        Quality(String key, int id, int enchantCount) {
            this.key = key;
            this.id = id;
            this.enchantCount = enchantCount;
        }

        public String key() {
            return key;
        }

        public int id() {
            return id;
        }

        public int enchantCount() {
            return enchantCount;
        }

        public static Quality byId(int id) {
            for (Quality q : values()) {
                if (q.id == id) return q;
            }
            return NORMAL;
        }
    }

    public SulfurMetalCrownItem(Settings settings) {
        super(settings);
    }

    /** 读取品质；无 NBT 的默认视为普通 */
    public static Quality getQuality(ItemStack stack) {
        if (stack == null || !stack.isOf(ModItems.SULFUR_METAL_CROWN)) return Quality.NORMAL;
        NbtCompound nbt = stack.getNbt();
        if (nbt == null || !nbt.contains(QUALITY_NBT_KEY)) return Quality.NORMAL;
        return Quality.byId(nbt.getInt(QUALITY_NBT_KEY));
    }

    public static void setQuality(ItemStack stack, Quality quality) {
        stack.getOrCreateNbt().putInt(QUALITY_NBT_KEY, quality.id());
    }

    /** 按品质权重随机：残缺 60% / 普通 30% / 传奇 10% */
    public static Quality rollQuality(Random random) {
        int roll = random.nextInt(100);
        if (roll < 60) return Quality.DAMAGED;
        if (roll < 90) return Quality.NORMAL;
        return Quality.LEGENDARY;
    }

    /** 生成指定品质的冠冕（含对应数量的随机星芒附魔） */
    public static ItemStack createStack(Quality quality, Random random) {
        ItemStack stack = new ItemStack(ModItems.SULFUR_METAL_CROWN);
        setQuality(stack, quality);
        applyRandomStarRadiance(stack, quality.enchantCount(), random);
        return stack;
    }

    /**
     * 从全部 28 个星芒附魔中随机抽取 count 个（遵守同系列互斥，等级 I~III 随机）。
     * 直接写入 Enchantments NBT，绕过「冠冕无法附魔」的写入拦截（仅用于自然生成）。
     */
    public static void applyRandomStarRadiance(ItemStack stack, int count, Random random) {
        if (count <= 0) return;
        List<Enchantment> candidates = new ArrayList<>(StarRadianceEnchantments.all());
        EnumSet<StarRadianceEnchantments.Series> usedSeries =
                EnumSet.noneOf(StarRadianceEnchantments.Series.class);
        Map<Enchantment, Integer> enchants = new LinkedHashMap<>();
        while (enchants.size() < count && !candidates.isEmpty()) {
            Enchantment enchantment = candidates.remove(random.nextInt(candidates.size()));
            if (!(enchantment instanceof StarRadianceEnchantments.StarRadianceEnchantment star)) continue;
            if (!usedSeries.add(star.getSeries())) continue;
            enchants.put(enchantment, 1 + random.nextInt(3));
        }
        if (enchants.isEmpty()) return;
        NbtList list = new NbtList();
        for (Map.Entry<Enchantment, Integer> entry : enchants.entrySet()) {
            list.add(EnchantmentHelper.createNbt(
                    EnchantmentHelper.getEnchantmentId(entry.getKey()), entry.getValue()));
        }
        stack.getOrCreateNbt().put("Enchantments", list);
    }

    @Override
    public Text getName(ItemStack stack) {
        return Text.translatable("item.interstellar-universe-craft.sulfur_metal_crown."
                + getQuality(stack).key());
    }

    @Override
    public TrinketEnums.DropRule getDropRule(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return TrinketEnums.DropRule.KEEP;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        Quality quality = getQuality(stack);
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality",
                Text.translatable("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality." + quality.key()))
                .formatted(Formatting.GOLD));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.sulfur_metal_crown.slot"));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.sulfur_metal_crown.trigger",
                number(SulfurMetalCrownUtil.RADIUS),
                seconds(SulfurMetalCrownUtil.DEBUFF_DURATION),
                seconds(SulfurMetalCrownUtil.TRIGGER_COOLDOWN)));
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.sulfur_metal_crown.debuff",
                Math.round(SulfurMetalCrownUtil.RESISTANCE_REDUCTION * 100) + "%"));
    }

    private static String seconds(int ticks) {
        return number(ticks / 20.0);
    }

    private static String number(double value) {
        if (value == Math.rint(value)) return Long.toString((long) value);
        String s = String.format(Locale.ROOT, "%.2f", value);
        while (s.endsWith("0")) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }
}
