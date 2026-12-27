package name.interstellar_universe_craft.integration.ultimate;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.entity.MetalDomainEntity;
import name.interstellar_universe_craft.integration.IntegratorUltimate;
import name.interstellar_universe_craft.item.SulfurBowState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 集成器：锍曲弓 的集成大招「锍金爆领域」。
 * - 长按 H 蓄力 2 秒（40 刻），客户端蓄力期间持续扣 100 STE，期间不能移动
 * - 蓄满后在释放位置展开半径 5 格、持续 20 秒的领域（MetalDomainEntity）：
 *   · 持续检测领域内（除施法者）带 [金爆] 的生物：[金爆] 替换为 [锍金爆]（15 秒）并造成 8 点金属性伤害
 *   · 释放时及 3s / 6s / 10s / 15s / 20s 后，各给领域内（除施法者）所有生物施加 1 层 [元素-金]
 * - 开大期间 G 技能无 CD（按玩家生效，对该玩家所有锍曲弓都生效）：
 *   · 开大瞬间清空该玩家所有锍曲弓当前的 G 技能剩余 CD
 *   · 领域存续期间 G 充能结束不产生 CD、已有 CD 不倒计时、冷却遮罩不显示
 *   · 领域结束不补发 CD，之后恢复正常 CD
 * - 冷却：领域 20 秒结束后再冷却 60 秒（从释放时起共 1600 刻）
 */
public class SulfurBowUltimate implements IntegratorUltimate {
    public static final Identifier ID = new Identifier(InterstellarUniverseCraft.MOD_ID, "sulfur_bow");
    /** 蓄力 2 秒 = 40 刻 */
    public static final int CHARGE_TICKS = 40;
    /** 释放消耗 100 STE */
    public static final int STE_COST = 100;
    /** 领域持续 20 秒 = 400 刻 */
    public static final int DOMAIN_TICKS = 400;
    /** 领域结束后冷却 60 秒 = 1200 刻 */
    public static final int COOLDOWN_AFTER_DOMAIN = 1200;

    /** 玩家领域存续结束时刻（世界时间刻）：玩家 UUID → 结束刻。单人游戏下客户端/服务端共享同一份静态数据 */
    private static final Map<UUID, Long> DOMAIN_END_TIMES = new ConcurrentHashMap<>();

    /** 领域是否对该玩家生效中（G 技能无 CD 窗口） */
    public static boolean isDomainActive(PlayerEntity player) {
        Long end = DOMAIN_END_TIMES.get(player.getUuid());
        return end != null && player.getWorld().getTime() < end;
    }

    /** 标记该玩家领域开始存续（释放大招时调用，同时清空其所有锍曲弓的 G 技能剩余 CD） */
    public static void onDomainCast(PlayerEntity player) {
        DOMAIN_END_TIMES.put(player.getUuid(), player.getWorld().getTime() + DOMAIN_TICKS);
        SulfurBowState.clearCooldowns(player.getUuid());
    }

    /** 领域存续期间视为「正在释放中」 */
    @Override
    public boolean isCasting(net.minecraft.entity.player.PlayerEntity player) {
        return isDomainActive(player);
    }

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public int cooldownTicks() {
        return DOMAIN_TICKS + COOLDOWN_AFTER_DOMAIN;
    }

    /**
     * 星芒·时缩只缩减领域结束后的冷却（60 秒 / 1200 刻），领域存续的 20 秒（400 刻）不打折：
     * 例 III 级（−40%）总冷却 = 400 + 1200×0.6 = 1120 刻 = 56 秒。
     */
    @Override
    public int effectiveCooldownTicks(net.minecraft.entity.LivingEntity player) {
        return DOMAIN_TICKS + name.interstellar_universe_craft.enchantment.StarRadianceEnchantments
                .scaleCooldown(player, COOLDOWN_AFTER_DOMAIN);
    }

    @Override
    public int steCost() {
        return STE_COST;
    }

    @Override
    public int chargeTicks() {
        return CHARGE_TICKS;
    }

    @Override
    public void cast(ServerPlayerEntity player, ItemStack integratorStack) {
        MetalDomainEntity domain = new MetalDomainEntity(player.getWorld(), player);
        player.getWorld().spawnEntity(domain);
        onDomainCast(player);
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.8f);
    }
}
