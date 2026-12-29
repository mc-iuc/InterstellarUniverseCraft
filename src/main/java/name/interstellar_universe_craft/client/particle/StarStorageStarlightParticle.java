package name.interstellar_universe_craft.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

/**
 * 储星台储有星辉时的环绕橙色粒子（仅视觉表现）：
 * 在方块外侧不同高度绕方块中心水平环绕并轻微上下浮动，淡入淡出。
 * 颜色：主橙 #FF9E3D 为主、深橙 #E2741A 作层次、少量亮橙 #FFC97A。
 */
public class StarStorageStarlightParticle extends SpriteBillboardParticle {
    private final double centerX;
    private final double baseY;
    private final double centerZ;
    private final double orbitRadius;
    private final double heightOffset;
    private final double bobPhase;
    private final int fadeOutTicks = 14;
    private double orbitAngle;
    private double orbitSpeed;

    protected StarStorageStarlightParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider) {
        super(world, x, y, z);
        // 传入坐标为储星台方块中心 (x+0.5, y+0.5, z+0.5)
        this.centerX = x;
        this.baseY = y;
        this.centerZ = z;
        this.collidesWithWorld = false;
        this.gravityStrength = 0f;
        this.velocityMultiplier = 1f;
        this.maxAge = 44 + this.random.nextInt(30);

        // 颜色与大小：橙色系
        float roll = this.random.nextFloat();
        float r;
        float g;
        float b;
        float size;
        if (roll < 0.70f) {
            r = 0xFF / 255f;
            g = 0x9E / 255f;
            b = 0x3D / 255f;
            size = 0.09f + this.random.nextFloat() * 0.05f;
        } else if (roll < 0.90f) {
            r = 0xE2 / 255f;
            g = 0x74 / 255f;
            b = 0x1A / 255f;
            size = 0.075f + this.random.nextFloat() * 0.04f;
        } else {
            r = 0xFF / 255f;
            g = 0xC9 / 255f;
            b = 0x7A / 255f;
            size = 0.045f + this.random.nextFloat() * 0.025f;
        }
        this.setColor(r, g, b);
        this.scale = size;
        this.setSprite(spriteProvider.getSprite(this.random));

        // 绕方块外侧（半径 0.62–0.84）在方块高度范围内环绕
        this.orbitRadius = 0.62 + this.random.nextDouble() * 0.22;
        this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0;
        double speed = 0.06 + this.random.nextDouble() * 0.07;
        this.orbitSpeed = this.random.nextBoolean() ? speed : -speed;
        this.heightOffset = (this.random.nextDouble() - 0.5) * 0.9;
        this.bobPhase = this.random.nextDouble() * Math.PI * 2.0;

        this.x = this.centerX + Math.cos(this.orbitAngle) * this.orbitRadius;
        this.z = this.centerZ + Math.sin(this.orbitAngle) * this.orbitRadius;
        this.y = this.baseY + this.heightOffset;
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        this.alpha = 0f;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        this.age++;

        this.orbitAngle += this.orbitSpeed;
        this.x = this.centerX + Math.cos(this.orbitAngle) * this.orbitRadius;
        this.z = this.centerZ + Math.sin(this.orbitAngle) * this.orbitRadius;
        this.y = this.baseY + this.heightOffset + Math.sin(this.age * 0.12 + this.bobPhase) * 0.04;

        this.alpha = Math.min(1f, this.age / 6f);
        int remaining = this.maxAge - this.age;
        if (remaining <= this.fadeOutTicks) {
            this.alpha = Math.max(0f, remaining / (float) this.fadeOutTicks);
        }

        if (this.age >= this.maxAge) {
            this.markDead();
        }
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Factory implements ParticleFactory<DefaultParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(DefaultParticleType type, ClientWorld world, double x, double y, double z,
                                       double velocityX, double velocityY, double velocityZ) {
            return new StarStorageStarlightParticle(world, x, y, z, this.spriteProvider);
        }
    }
}
