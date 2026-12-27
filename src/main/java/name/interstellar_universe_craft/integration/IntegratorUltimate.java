package name.interstellar_universe_craft.integration;

import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 集成大招接口。
 * 每个集成器对应一个实现（集成器决定大招）；集成卡只是解锁/装备条件。
 */
public interface IntegratorUltimate {
    /** 大招唯一标识（注册/调试用） */
    Identifier getId();

    /** 冷却时长（刻） */
    int cooldownTicks();

    /**
     * 实际写入冷却的刻数（默认整段冷却都受星芒·时缩缩减）。
     * 若大招有不可缩减的前置阶段（如领域存续时间），可重写此方法只缩减其余部分。
     */
    default int effectiveCooldownTicks(LivingEntity player) {
        return StarRadianceEnchantments.scaleCooldown(player, cooldownTicks());
    }

    /** 星能消耗（0 = 不消耗） */
    default int steCost() {
        return 0;
    }

    /**
     * 蓄力时长（刻）；0 = 按下 H 即释放。
     * > 0 时由客户端按住 H 蓄力并持续扣 STE，服务端 tryRelease 不再重复检查/扣费。
     */
    default int chargeTicks() {
        return 0;
    }

    /** 额外释放条件（手持集成器、已装备对应集成卡、冷却结束、星能足够之外） */
    default boolean canCast(ServerPlayerEntity player, ItemStack integratorStack) {
        return true;
    }

    /** 大招效果是否正在释放/存续中（此时按 H 提示「正在释放中」而非冷却秒数） */
    default boolean isCasting(PlayerEntity player) {
        return false;
    }

    /** 释放效果本体（服务端执行） */
    void cast(ServerPlayerEntity player, ItemStack integratorStack);
}
