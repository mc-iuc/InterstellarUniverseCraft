package name.interstellar_universe_craft.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

/**
 * 观星台白天向外发散的星辉粒子（仅视觉表现，缓冲中仍有星辉未清空时生成）：
 * 从顶部中央小孔附近向四周缓慢发散并上浮，逐渐减速、淡出。
 * 颜色沿用夜间收集粒子：蓝紫 #8A78FF 为主、深蓝紫 #5B4CC4 作层次、少量冰白 #E6F0FF 星点。
 */
public class StarGazingDispersingParticle extends SpriteBillboardParticle {
    private final int fadeOutTicks = 14;

    protected StarGazingDispersingParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider) {
        super(world, x, y, z);
        // 传入坐标为顶部中央小孔 (x+8.5, y+16, z+8.5)
        this.collidesWithWorld = false;
        this.gravityStrength = 0f;
        this.velocityMultiplier = 1f;
        this.maxAge = 34 + this.random.nextInt(24);

        // 颜色与大小：与夜间收集粒子一致
        float roll = this.random.nextFloat();
        float r;
        float g;
        float b;
        float size;
        if (roll < 0.60f) {
            r = 0x8A / 255f;
            g = 0x78 / 255f;
            b = 0xFF / 255f;
            size = 0.10f + this.random.nextFloat() * 0.05f;
        } else if (roll < 0.90f) {
            r = 0x5B / 255f;
            g = 0x4C / 255f;
            b = 0xC4 / 255f;
            size = 0.075f + this.random.nextFloat() * 0.04f;
        } else {
            r = 0xE6 / 255f;
            g = 0xF0 / 255f;
            b = 0xFF / 255f;
            size = 0.04f + this.random.nextFloat() * 0.025f;
        }
        this.setColor(r, g, b);
        this.scale = size;
        this.setSprite(spriteProvider.getSprite(this.random));

        // 从小孔附近出发
        double startAngle = this.random.nextDouble() * Math.PI * 2.0;
        double startRadius = this.random.nextDouble() * 0.10;
        this.x = x + Math.cos(startAngle) * startRadius;
        this.z = z + Math.sin(startAngle) * startRadius;
        this.y = y + this.random.nextDouble() * 0.06;
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;

        // 向外发散方向：随机水平方位 + 轻微切向偏转，并略微上浮
        double outwardAngle = startAngle + (this.random.nextDouble() - 0.5) * 0.7;
        double horizontalSpeed = 0.035 + this.random.nextDouble() * 0.045;
        this.velocityX = Math.cos(outwardAngle) * horizontalSpeed;
        this.velocityZ = Math.sin(outwardAngle) * horizontalSpeed;
        this.velocityY = 0.010 + this.random.nextDouble() * 0.028;
        this.alpha = 0f;
    }

    @Override
    public void tick() {
        this.prevPosX = this.x;
        this.prevPosY = this.y;
        this.prevPosZ = this.z;
        this.age++;

        this.alpha = Math.min(1f, this.age / 5f);
        int remaining = this.maxAge - this.age;
        if (remaining <= this.fadeOutTicks) {
            this.alpha = Math.max(0f, remaining / (float) this.fadeOutTicks);
        }

        // 逐渐减速并向外漂散
        this.velocityX *= 0.945;
        this.velocityY *= 0.985;
        this.velocityZ *= 0.945;
        this.x += this.velocityX;
        this.y += this.velocityY;
        this.z += this.velocityZ;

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
            return new StarGazingDispersingParticle(world, x, y, z, this.spriteProvider);
        }
    }
}
