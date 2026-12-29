package name.interstellar_universe_craft.entity;

import name.interstellar_universe_craft.effect.ElementMetalUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;


/**
 * 锍曲弓射出的射线（能量弹）。
 * 继承 PersistentProjectileEntity，完全自定义行为：
 * - 无重力直线飞行
 * - 飞行时生成 END_ROD 拖尾粒子
 * - 击中实体：施加[元素-金] + 固定伤害，然后消失
 * - 击中方块：直接消失（不插地），并在命中点产生小范围粒子溅射（纯视觉，不影响附近实体）
 * - 禁止拾取
 *
 * 伤害固定不衰减：发射时记录目标伤害，每 tick 把 damage 字段设为 目标伤害/当前速度，
 * 抵消原版 ceil(速度×damage) 公式中的速度衰减。
 */
public class SulfurArrowEntity extends PersistentProjectileEntity {
    /** 射线最长存在时间：15 秒 = 300 刻 */
    private static final int MAX_LIFETIME = 300;

    /** 聚合光束飞行速度倍率（仅影响附魔聚合光束，普通射线仍为 1.0） */
    public static final float CONVERGENCE_SPEED_FACTOR = 0.4f;

    /** 聚合光束螺旋伴随粒子参数（仅客户端使用） */
    private static final int HELIX_SAMPLES_PER_TICK = 5;      // 每刻沿飞行段采样点数（降低金粒密度）
    private static final double HELIX_RADIUS = 0.42;          // 螺旋半径（格，加大以与白色尾迹拉开）
    private static final double HELIX_TURNS_PER_BLOCK = 0.4;  // 每格飞行距离绕轴圈数

    /** 金色尘埃粒子（与白色 END_ROD 尾迹明显区分，呼应金属性主题） */
    private static final ParticleEffect GOLD_DUST =
            new DustParticleEffect(new org.joml.Vector3f(1.0f, 0.80f, 0.22f), 1.2f);

    /** 螺旋相位累计（按飞行距离推进，保证不同速度下螺旋间距一致） */
    private double helixPhase;

    /** 同步到客户端的命中施加[元素-金]层数（仅用于聚合光束的粒子视觉增强） */
    private static final TrackedData<Integer> METAL_LAYERS =
            DataTracker.registerData(SulfurArrowEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private double fixedDamage = 3.0;
    private int metalLayers = 1;

    /** 聚合光束发射初速度：每刻恢复以抵消原版箭矢的逐刻减速，保持匀速直线飞行 */
    private Vec3d cruiseVelocity;

    public SulfurArrowEntity(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
        super(entityType, world, ItemStack.EMPTY);
        setNoGravity(true);
    }

    public SulfurArrowEntity(World world, LivingEntity owner) {
        super(ModEntities.SULFUR_ARROW, owner, world, ItemStack.EMPTY);
        setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(METAL_LAYERS, 1);
    }

    /** 设置固定伤害目标（发射后调用） */
    public void setFixedDamage(double damage) {
        this.fixedDamage = damage;
        applyFixedDamage();
    }

    /** 设置命中时施加[元素-金]的层数（1=普通射线，3=聚合光束） */
    public void setMetalLayers(int n) {
        this.metalLayers = n;
        this.dataTracker.set(METAL_LAYERS, n);
        if (n >= 3) {
            // 发射时记录初速度（此时 setVelocity 已调用），后续每刻恢复
            this.cruiseVelocity = getVelocity();
        }
    }

    @Override
    public void tick() {
        super.tick();
        // 已命中并移除（例如击中方块）：本刻不再生成拖尾/命中粒子
        if (isRemoved()) return;
        int layers = dataTracker.get(METAL_LAYERS);

        // 聚合光束：每刻恢复发射初速度，抵消原版箭矢的 0.99 逐刻减速（及水中阻力）
        if (layers >= 3 && !isRemoved()) {
            maintainCruiseVelocity();
        }
        applyFixedDamage();

        // 超过最长存在时间自动消失（所有射线统一 15 秒 = 300 刻）
        if (age >= MAX_LIFETIME) {
            discard();
            return;
        }

        // 拖尾粒子：生成在本 tick 的移动起点（prevX/Y/Z），使粒子链紧贴飞行轨迹
        if (getWorld().isClient) {
            getWorld().addParticle(ParticleTypes.END_ROD,
                    prevX, prevY, prevZ,
                    0.0, 0.0, 0.0);
            // 聚合光束：绕飞行轴螺旋前进的伴随粒子（替换原随机散点）
            if (layers >= 3) {
                spawnHelixParticles();
            }
        }
    }

    /** 维持聚合光束匀速直线飞行（客户端首刻按同步到的速度惰性记录） */
    private void maintainCruiseVelocity() {
        if (cruiseVelocity == null) {
            cruiseVelocity = getVelocity();
            if (cruiseVelocity.lengthSquared() < 1.0e-8) {
                cruiseVelocity = null;
                return;
            }
        }
        if (getVelocity().squaredDistanceTo(cruiseVelocity) > 1.0e-10) {
            setVelocity(cruiseVelocity);
            velocityModified = true;
        }
    }

    /**
     * 沿本 tick 的飞行线段生成螺旋伴随粒子：
     * 以速度方向为轴建立正交基，按飞行距离推进相位，粒子分布在线段各采样点上，
     * 随箭矢一起前进并留下清晰的螺旋轨迹。
     */
    private void spawnHelixParticles() {
        double dx = getX() - prevX;
        double dy = getY() - prevY;
        double dz = getZ() - prevZ;
        double segLen = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (segLen < 1.0e-4) {
            dx = getVelocity().x;
            dy = getVelocity().y;
            dz = getVelocity().z;
            segLen = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (segLen < 1.0e-4) return;
        }
        double ax = dx / segLen;
        double ay = dy / segLen;
        double az = dz / segLen;

        // 构造垂直于飞行轴的两个单位基向量
        double rx, ry, rz;
        if (Math.abs(ay) < 0.95) {
            rx = 0.0; ry = 1.0; rz = 0.0;
        } else {
            rx = 1.0; ry = 0.0; rz = 0.0;
        }
        // n1 = normalize(axis × ref)
        double n1x = ay * rz - az * ry;
        double n1y = az * rx - ax * rz;
        double n1z = ax * ry - ay * rx;
        double n1Len = Math.sqrt(n1x * n1x + n1y * n1y + n1z * n1z);
        n1x /= n1Len; n1y /= n1Len; n1z /= n1Len;
        // n2 = axis × n1
        double n2x = ay * n1z - az * n1y;
        double n2y = az * n1x - ax * n1z;
        double n2z = ax * n1y - ay * n1x;

        double phaseStepPerBlock = HELIX_TURNS_PER_BLOCK * Math.PI * 2.0;
        World world = getWorld();
        for (int i = 0; i < HELIX_SAMPLES_PER_TICK; i++) {
            double t = (i + 1) / (double) HELIX_SAMPLES_PER_TICK;
            double baseX = prevX + dx * t;
            double baseY = prevY + dy * t;
            double baseZ = prevZ + dz * t;
            double phase = helixPhase + segLen * t * phaseStepPerBlock;
            // 单股金色螺旋：零初速度留在原地，与白色中心尾迹沿路径交错缠绕
            double cos = Math.cos(phase);
            double sin = Math.sin(phase);
            world.addParticle(GOLD_DUST,
                    baseX + (n1x * cos + n2x * sin) * HELIX_RADIUS,
                    baseY + (n1y * cos + n2y * sin) * HELIX_RADIUS,
                    baseZ + (n1z * cos + n2z * sin) * HELIX_RADIUS,
                    0.0, 0.0, 0.0);
        }
        helixPhase = (helixPhase + segLen * phaseStepPerBlock) % (Math.PI * 2.0);

        // 中心光束本体加粗：线段中点与两端补 END_ROD，保持比普通射线更亮
        world.addParticle(ParticleTypes.END_ROD,
                prevX + dx * 0.5, prevY + dy * 0.5, prevZ + dz * 0.5,
                0.0, 0.0, 0.0);
        world.addParticle(ParticleTypes.END_ROD,
                getX(), getY(), getZ(),
                0.0, 0.0, 0.0);
    }

    /** 每刻修正 damage 字段，使 ceil(速度 × damage) = 固定伤害 */
    private void applyFixedDamage() {
        double speed = getVelocity().length();
        if (speed > 0.0001) {
            setDamage(fixedDamage / speed);
        }
    }

    /** 命中实体：按层数施加[元素-金]（3 层即触发金爆），然后消失 */
    @Override
    protected void onHit(LivingEntity target) {
        super.onHit(target);
        LivingEntity attacker = getOwner() instanceof LivingEntity living ? living : null;
        for (int i = 0; i < metalLayers; i++) {
            ElementMetalUtil.apply(target, attacker);
        }
        discard();
    }

    /** 击中方块：在命中点产生小范围粒子溅射（纯视觉），然后直接消失（不插地） */
    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        if (getWorld() instanceof ServerWorld serverWorld) {
            splash(serverWorld, blockHitResult.getPos());
        }
        discard();
    }

    /**
     * 击中方块的小范围溅射：仅从命中点向外迸散 END_ROD / 金色尘埃粒子（纯视觉效果），
     * 不对附近实体造成伤害或施加 [元素-金]，也不影响方块。
     */
    private void splash(ServerWorld world, Vec3d center) {
        world.spawnParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                10, 0.3, 0.3, 0.3, 0.08);
        world.spawnParticles(GOLD_DUST, center.x, center.y, center.z,
                8, 0.35, 0.35, 0.35, 0.12);
    }

    /** 禁止拾取 */
    @Override
    protected boolean tryPickup(PlayerEntity player) {
        return false;
    }
}
