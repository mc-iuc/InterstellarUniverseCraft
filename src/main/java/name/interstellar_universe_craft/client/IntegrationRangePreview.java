package name.interstellar_universe_craft.client;

import name.interstellar_universe_craft.entity.MetalDomainEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import org.joml.Vector3f;

/**
 * 集成大招 H 蓄力期间的覆盖范围预览：
 * 以玩家为圆心、领域半径（5 格）为半径，在脚下绘制金色粒子圆圈。
 * 仅客户端视觉，不影响任何服务端逻辑。
 */
public final class IntegrationRangePreview {
    /** 主环金色尘埃 */
    private static final DustParticleEffect RING_DUST =
            new DustParticleEffect(new Vector3f(1.0f, 0.80f, 0.22f), 1.0f);
    /** 间隔点缀的橙金色尘埃（每 4 个点一颗，增加层次） */
    private static final DustParticleEffect ACCENT_DUST =
            new DustParticleEffect(new Vector3f(1.0f, 0.52f, 0.10f), 0.8f);
    /** 圆周采样点数 */
    private static final int POINTS = 48;
    /** 重绘间隔（刻）：每 2 刻重绘一圈，兼顾连续性与粒子数量 */
    private static final int REDRAW_INTERVAL = 2;

    private static int tickCounter = 0;

    private IntegrationRangePreview() {}

    /** 每刻调用（仅当玩家正在按住 H 蓄力时） */
    public static void tick(PlayerEntity player) {
        if (!(player.getWorld() instanceof ClientWorld world)) return;
        tickCounter++;
        if (tickCounter % REDRAW_INTERVAL != 0) return;

        double radius = MetalDomainEntity.RADIUS;
        double cx = player.getX();
        double cy = player.getY() + 0.05;
        double cz = player.getZ();
        // 缓慢旋转，让圆环有流动感
        double phase = (tickCounter / REDRAW_INTERVAL) * 0.06;

        for (int i = 0; i < POINTS; i++) {
            double angle = (Math.PI * 2.0) * i / POINTS + phase;
            double x = cx + Math.cos(angle) * radius;
            double z = cz + Math.sin(angle) * radius;
            DustParticleEffect effect = (i % 4 == 0) ? ACCENT_DUST : RING_DUST;
            world.addParticle(effect, x, cy, z, 0.0, 0.0, 0.0);
        }
    }
}
