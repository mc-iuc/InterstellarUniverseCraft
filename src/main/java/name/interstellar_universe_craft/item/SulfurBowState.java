package name.interstellar_universe_craft.item;

import name.interstellar_universe_craft.integration.ultimate.SulfurBowUltimate;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 锍曲弓的状态管理（按玩家 UUID + 物品栏槽位区分，每把弓独立计算）。
 * 单人游戏下与 STE 同为 JVM 内静态状态；切换物品保留、死亡清除由客户端 tick 处理。
 *
 * 状态：
 * - G 蓄力中：按住 G，持续扣 STE，蓄满进入充能状态
 * - 充能状态：15s 内可逐条射 3 次（满射程、不扣 STE）
 * - CD：充能结束后 5s，禁止射击与充能
 */
public class SulfurBowState {
    // G 蓄力总时长：原版蓄满 20 刻 * 1.7 ≈ 34 刻
    public static final int G_CHARGE_TICKS = 34;
    // G 蓄力总消耗（蓄满后扣除）
    public static final int G_CHARGE_COST = 35;
    // 充能状态持续 15s = 300 刻
    public static final int CHARGED_DURATION = 300;
    // 充能状态射击次数
    public static final int CHARGED_SHOTS = 3;
    // CD 5s = 100 刻
    public static final int COOLDOWN_TICKS = 100;
    // 模式一单次消耗
    public static final int NORMAL_COST = 10;

    // 副手槽位编号（PlayerInventory 中副手固定为 40）
    public static final int OFFHAND_SLOT = 40;

    public static class State {
        public boolean gCharging = false;      // 是否按住 G 蓄力中
        public int gChargeTicks = 0;           // 已蓄力刻数
        public int gSpent = 0;                 // 本次 G 蓄力已扣 STE（用于失败返还）

        public boolean charged = false;        // 是否处于充能状态
        public int chargedTicksLeft = 0;       // 充能状态剩余刻数
        public int shotsLeft = 0;              // 充能状态剩余射击次数（服务端权威）
        public int displayShots = 0;           // 客户端图标显示用的剩余发数（每次客户端点击扣 1）

        public int cooldownTicksLeft = 0;      // CD 剩余刻数
        public int cooldownTotalTicks = 0;     // 本次 CD 总刻数（用于计算冷却遮罩进度）

        public int chargeLevel = 0;            // 本次 G 充能时弓的附魔「星改·光束聚合」等级（0/1/2/3），供发射与 CD 使用

        public boolean inCooldown() { return cooldownTicksLeft > 0; }
        public boolean isCharged() { return charged && chargedTicksLeft > 0 && shotsLeft > 0; }
    }

    /** 每把锍曲弓独立状态：玩家 UUID → 槽位 → 状态 */
    private static final Map<UUID, Map<Integer, State>> STATES = new HashMap<>();

    public static State get(PlayerEntity player, int slot) {
        return all(player).computeIfAbsent(slot, k -> new State());
    }

    /** 某玩家全部槽位的状态表（用于逐刻倒计时 / 清理遗留蓄力） */
    public static Map<Integer, State> all(PlayerEntity player) {
        return STATES.computeIfAbsent(player.getUuid(), k -> new HashMap<>());
    }

    /** 当前主手选中的槽位 */
    public static int mainHandSlot(PlayerEntity player) {
        return player.getInventory().selectedSlot;
    }

    /** 按使用的手返回槽位（主手 = 当前选中槽位，副手 = 40） */
    public static int slotForHand(PlayerEntity player, Hand hand) {
        return hand == Hand.OFF_HAND ? OFFHAND_SLOT : mainHandSlot(player);
    }

    /** 按物品堆叠定位所在槽位（快捷栏 0~8 / 副手 40），找不到返回 -1 */
    public static int slotForStack(PlayerEntity player, ItemStack stack) {
        if (stack == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().main.get(i) == stack) return i;
        }
        if (player.getOffHandStack() == stack) return OFFHAND_SLOT;
        return -1;
    }

    /** 这把弓自己的冷却遮罩进度（0~1，1=刚进入 CD），供物品栏/快捷栏冷却遮罩按弓分别显示 */
    public static float getCooldownProgress(PlayerEntity player, ItemStack stack, float tickDelta) {
        // 大招「锍金爆领域」存续期间 G 技能无 CD，不显示冷却遮罩
        if (SulfurBowUltimate.isDomainActive(player)) return 0.0f;
        int slot = slotForStack(player, stack);
        if (slot < 0) return 0.0f;
        State st = all(player).get(slot);
        if (st == null || st.cooldownTicksLeft <= 0 || st.cooldownTotalTicks <= 0) return 0.0f;
        // 与原版一致：progress = (剩余刻数 - tickDelta) / 总刻数（tickDelta 随时间增大，进度单调递减，避免抖动）
        return MathHelper.clamp((st.cooldownTicksLeft - tickDelta) / (float) st.cooldownTotalTicks, 0.0f, 1.0f);
    }

    public static void clear(PlayerEntity player) {
        STATES.remove(player.getUuid());
    }

    /** 清空该玩家所有锍曲弓当前剩余的 G 技能 CD（大招「锍金爆领域」释放瞬间调用） */
    public static void clearCooldowns(UUID playerUuid) {
        Map<Integer, State> map = STATES.get(playerUuid);
        if (map == null) return;
        for (State s : map.values()) {
            s.cooldownTicksLeft = 0;
            s.cooldownTotalTicks = 0;
        }
    }

    /** 按附魔等级返回 G 蓄满总消耗：0/I = 35，II = 40，III = 45 */
    public static int gChargeCostFor(int chargeLevel) {
        return chargeLevel == 2 ? 40 : (chargeLevel == 3 ? 45 : G_CHARGE_COST);
    }

    /** 按附魔等级返回充能结束后 CD：0/I = 100，II = 120，III = 140 刻 */
    public static int cooldownFor(int chargeLevel) {
        return chargeLevel == 2 ? 120 : (chargeLevel == 3 ? 140 : COOLDOWN_TICKS);
    }
}
