package name.interstellar_universe_craft.entity;

import name.interstellar_universe_craft.damage.ModDamageTypes;
import name.interstellar_universe_craft.effect.ElementMetalUtil;
import name.interstellar_universe_craft.effect.ModEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

/**
 * 锍曲弓集成大招「锍金爆领域」的领域实体。
 * - 以释放位置为中心、半径 5 格、持续 20 秒（400 刻），不随施法者移动
 * - 领域内持续检测带 [金爆] 的生物（排除施法者）：[金爆] 替换为 [锍金爆]（15 秒）并造成 8 点金属性伤害
 * - 在 0s / 3s / 6s / 10s / 15s / 20s 时，给领域内所有生物（排除施法者）各施加 1 层 [元素-金]
 * 客户端仅用于渲染法阵，逻辑只在服务端执行。
 */
public class MetalDomainEntity extends Entity {
    public static final double RADIUS = 5.0;
    public static final int DURATION_TICKS = 400;
    /** [元素-金] 脉冲时刻（刻）：0s / 3s / 6s / 10s / 15s / 20s */
    private static final int[] PULSE_TICKS = {0, 60, 120, 200, 300, 400};
    /** 替换后 [锍金爆] 持续时间：15 秒 = 300 刻 */
    private static final int SULFUR_DURATION = 300;
    /** 替换时造成的金属性伤害 */
    private static final float REPLACE_DAMAGE = 8.0f;

    private int ticksAlive = 0;
    private UUID casterUuid = null;

    public MetalDomainEntity(EntityType<?> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    public MetalDomainEntity(World world, LivingEntity caster) {
        this(ModEntities.METAL_DOMAIN, world);
        this.casterUuid = caster.getUuid();
        this.setPosition(caster.getX(), caster.getY(), caster.getZ());
    }

    public int getTicksAlive() {
        return ticksAlive;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            ticksAlive++;
            if (ticksAlive > DURATION_TICKS) discard();
            return;
        }

        if (ticksAlive <= DURATION_TICKS) {
            // 元素-金脉冲（先施加，再检测金爆，使 6s 那次叠出的金爆能被立即转化为锍金爆）
            if (isPulseTick(ticksAlive)) {
                for (LivingEntity target : getTargets()) {
                    ElementMetalUtil.apply(target);
                }
            }
            convertMetalBlasting();
        }

        ticksAlive++;
        if (ticksAlive > DURATION_TICKS) {
            discard();
        }
    }

    private static boolean isPulseTick(int ticks) {
        for (int t : PULSE_TICKS) {
            if (ticks == t) return true;
        }
        return false;
    }

    /** 领域内所有存活生物（排除施法者自己），按球面半径 5 格判定 */
    private List<LivingEntity> getTargets() {
        Box box = new Box(this.getX() - RADIUS, this.getY() - RADIUS, this.getZ() - RADIUS,
                this.getX() + RADIUS, this.getY() + RADIUS, this.getZ() + RADIUS);
        return getWorld().getEntitiesByClass(LivingEntity.class, box, e -> e.isAlive()
                && (casterUuid == null || !e.getUuid().equals(casterUuid))
                && e.squaredDistanceTo(this) <= RADIUS * RADIUS);
    }

    /** 将领域内带 [金爆] 的生物替换为 [锍金爆] 并造成 8 点金属性伤害 */
    private void convertMetalBlasting() {
        PlayerEntity caster = casterUuid == null ? null : getWorld().getPlayerByUuid(casterUuid);
        for (LivingEntity target : getTargets()) {
            if (!target.hasStatusEffect(ModEffects.METAL_BLASTING)) continue;
            target.removeStatusEffect(ModEffects.METAL_BLASTING);
            target.addStatusEffect(new StatusEffectInstance(
                    ModEffects.SULFUR_METAL_BLASTING, SULFUR_DURATION, 0, false, false, true));
            DamageSource source = caster != null
                    ? ModDamageTypes.metal(getWorld(), caster)
                    : ModDamageTypes.metal(getWorld());
            target.damage(source, REPLACE_DAMAGE);
        }
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("TicksAlive", ticksAlive);
        if (casterUuid != null) nbt.putUuid("Caster", casterUuid);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        ticksAlive = nbt.getInt("TicksAlive");
        if (nbt.containsUuid("Caster")) casterUuid = nbt.getUuid("Caster");
    }
}
