package name.interstellar_universe_craft.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.particle.SpriteBillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DefaultParticleType;

/**
 * 观星台夜间收集星辉粒子（仅视觉表现）：
 * 1) 在方块上方随机位置生成，沿螺旋缓慢汇聚到顶部中央小孔 (x+8.5, y+16, z+8.5)；
 * 2) 进入小孔后在方块内部下方绕中心水平旋转，透过玻璃可见；
 * 3) 颜色：蓝紫 #8A78FF 为主、深蓝紫 #5B4CC4 作层次、少量冰白 #E6F0FF 星点。
 */
public class StarGazingStarlightParticle extends SpriteBillboardParticle {
    private final double centerX;
    private final double holeY;
    private final double centerZ;

    private boolean orbiting = false;
    private int approachTicks = 0;
    private double orbitRadius;
    private double orbitAngle;
    private double orbitSpeed;
    private double orbitY;
    private int orbitTicks = 0;
    private int orbitDuration = 70;

    protected StarGazingStarlightParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider) {
        super(world, x, y, z);
        // 传入坐标即小孔中心 (x+8.5, y+16, z+8.5)
        this.centerX = x;
        this.holeY = y;
        this.centerZ = z;
        this.collidesWithWorld = false;
        this.gravityStrength = 0f;
        this.velocityMultiplier = 1f;
        this.maxAge = 260;

        // 颜色与大小：蓝紫 #8A78FF 为主、深蓝紫 #5B4CC4 层次、少量冰白 #E6F0FF 星点
        float roll = this.random.nextFloat();
        float r;
        float g;
        float b;
        float size;
        if (roll < 0.60f) {
            r = 0x8A / 255f;
            g = 0x78 / 255f;
            b = 0xFF / 255f;
            size = 0.11f + this.random.nextFloat() * 0.05f;
        } else if (roll < 0.90f) {
            r = 0x5B / 255f;
            g = 0x4C / 255f;
            b = 0xC4 / 255f;
            size = 0.08f + this.random.nextFloat() * 0.04f;
        } else {
            r = 0xE6 / 255f;
            g = 0xF0 / 255f;
            b = 0xFF / 255f;
            size = 0.045f + this.random.nextFloat() * 0.025f;
        }
        this.setColor(r, g, b);
        this.scale = size;
        this.setSprite(spriteProvider.getSprite(this.random));

        // 初始位置：方块上方随机高度与半径
        double startAngle = this.random.nextDouble() * Math.PI * 2.0;
        double startRadius = 0.10 + this.random.nextDouble() * 0.34;
        double startHeight = 0.10 + this.random.nextDouble() * 0.48;
        this.x = this.centerX + Math.cos(startAngle) * startRadius;
        this.z = this.centerZ + Math.sin(startAngle) * startRadius;
        this.y = this.holeY + startHeight;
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

        if (!this.orbiting) {
            this.approachTicks++;
            this.alpha = Math.min(1f, this.approachTicks / 8f);

            double rx = this.x - this.centerX;
            double rz = this.z - this.centerZ;
            double radius = Math.sqrt(rx * rx + rz * rz);
            double angle = Math.atan2(rz, rx);
            angle += 0.045; // 缓慢绕孔旋转
            radius *= 0.962; // 向中心汇聚
            double newY = this.y + (this.holeY - this.y) * 0.085;

            boolean entered = radius < 0.035 && Math.abs(newY - this.holeY) < 0.05;
            if (entered || this.approachTicks > 120) {
                enterOrbit();
            } else {
                this.x = this.centerX + Math.cos(angle) * radius;
                this.z = this.centerZ + Math.sin(angle) * radius;
                this.y = newY;
            }
        } else {
            this.orbitTicks++;
            this.orbitAngle += this.orbitSpeed;
            this.x = this.centerX + Math.cos(this.orbitAngle) * this.orbitRadius;
            this.z = this.centerZ + Math.sin(this.orbitAngle) * this.orbitRadius;
            this.y = this.orbitY + Math.sin(this.orbitTicks * 0.1) * 0.015;

            int fadeStart = this.orbitDuration - 18;
            if (this.orbitTicks >= fadeStart) {
                this.alpha = Math.max(0f, 1f - (this.orbitTicks - fadeStart) / 18f);
            } else {
                this.alpha = 1f;
            }
            if (this.orbitTicks >= this.orbitDuration) {
                this.markDead();
            }
        }
    }

    private void enterOrbit() {
        this.orbiting = true;
        this.approachTicks = 0;
        this.orbitRadius = 0.15 + this.random.nextDouble() * 0.13;
        this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0;
        double speed = 0.055 + this.random.nextDouble() * 0.05;
        this.orbitSpeed = this.random.nextBoolean() ? speed : -speed;
        // 方块内部下方：顶面为 holeY，取顶面下方 0.42..0.64 处（方块下部、玻璃内可见）
        this.orbitY = this.holeY - (0.42 + this.random.nextDouble() * 0.22);
        this.orbitTicks = 0;
        this.orbitDuration = 55 + this.random.nextInt(45);
        this.x = this.centerX + Math.cos(this.orbitAngle) * this.orbitRadius;
        this.z = this.centerZ + Math.sin(this.orbitAngle) * this.orbitRadius;
        this.y = this.orbitY;
        this.alpha = 1f;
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
            return new StarGazingStarlightParticle(world, x, y, z, this.spriteProvider);
        }
    }
}
