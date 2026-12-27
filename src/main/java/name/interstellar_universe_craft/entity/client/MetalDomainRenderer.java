package name.interstellar_universe_craft.entity.client;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.entity.MetalDomainEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 锍金爆领域渲染器：在实体位置贴地绘制半径 5 格（直径 10 格）的发光法阵平面。
 */
public class MetalDomainRenderer extends EntityRenderer<MetalDomainEntity> {
    private static final Identifier TEXTURE = new Identifier(
            InterstellarUniverseCraft.MOD_ID, "textures/entity/metal_domain.png");
    private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

    public MetalDomainRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(MetalDomainEntity entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLight(MetalDomainEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(MetalDomainEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float half = (float) MetalDomainEntity.RADIUS;
        // 最后 20 刻（1 秒）淡出
        int remain = MetalDomainEntity.DURATION_TICKS - entity.getTicksAlive();
        int alpha = remain < 20 ? Math.max(0, remain * 255 / 20) : 255;

        matrices.push();
        // 贴地：抬高 0.02 避免与地面 z-fighting
        matrices.translate(0.0, 0.02, 0.0);
        // 缓慢旋转（20 秒转 200°）
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((entity.getTicksAlive() + tickDelta) * 0.5f));
        // 平面 XY -> 水平 XZ
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f positionMatrix = entry.getPositionMatrix();
        Matrix3f normalMatrix = entry.getNormalMatrix();
        VertexConsumer consumer = vertexConsumers.getBuffer(LAYER);

        produceVertex(consumer, positionMatrix, normalMatrix, light, alpha, -half, -half, 0, 1);
        produceVertex(consumer, positionMatrix, normalMatrix, light, alpha, half, -half, 1, 1);
        produceVertex(consumer, positionMatrix, normalMatrix, light, alpha, half, half, 1, 0);
        produceVertex(consumer, positionMatrix, normalMatrix, light, alpha, -half, half, 0, 0);

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static void produceVertex(VertexConsumer consumer, Matrix4f positionMatrix, Matrix3f normalMatrix,
                                      int light, int alpha, float x, float y, int u, int v) {
        consumer.vertex(positionMatrix, x, y, 0.0f)
                .color(255, 255, 255, alpha)
                .texture((float) u, (float) v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                .next();
    }
}
