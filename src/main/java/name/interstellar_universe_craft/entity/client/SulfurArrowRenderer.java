package name.interstellar_universe_craft.entity.client;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.entity.SulfurArrowEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 锍曲弓射线（能量弹）渲染器：从零实现，不继承原版箭矢渲染器。
 * 绘制一个始终面向相机的发光贴图平面（billboard），使用 emissive 渲染层实现自发光效果。
 */
public class SulfurArrowRenderer extends EntityRenderer<SulfurArrowEntity> {
    private static final Identifier TEXTURE = new Identifier(
            InterstellarUniverseCraft.MOD_ID, "textures/entity/projectiles/sulfur_arrow.png");
    private static final RenderLayer LAYER = RenderLayer.getEntityTranslucentEmissive(TEXTURE);

    public SulfurArrowRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public Identifier getTexture(SulfurArrowEntity entity) {
        return TEXTURE;
    }

    /** 发光体：方块光照满级，不受环境亮度影响 */
    @Override
    protected int getBlockLight(SulfurArrowEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(SulfurArrowEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.scale(0.5f, 0.5f, 0.5f);
        // billboard：应用渲染器相机的旋转，使平面始终面向玩家
        matrices.multiply(this.dispatcher.getRotation());
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(180.0f));

        MatrixStack.Entry entry = matrices.peek();
        Matrix4f positionMatrix = entry.getPositionMatrix();
        Matrix3f normalMatrix = entry.getNormalMatrix();
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(LAYER);

        // 四边形：顶点坐标 (-0.5,-0.5)~(0.5,0.5)，围绕实体位置居中
        produceVertex(vertexConsumer, positionMatrix, normalMatrix, light, -0.5f, -0.5f, 0, 1);
        produceVertex(vertexConsumer, positionMatrix, normalMatrix, light, 0.5f, -0.5f, 1, 1);
        produceVertex(vertexConsumer, positionMatrix, normalMatrix, light, 0.5f, 0.5f, 1, 0);
        produceVertex(vertexConsumer, positionMatrix, normalMatrix, light, -0.5f, 0.5f, 0, 0);

        matrices.pop();
    }

    /** 绘制单个顶点：位置直接使用（已居中），白色全不透明，法线朝上 */
    private static void produceVertex(VertexConsumer consumer, Matrix4f positionMatrix, Matrix3f normalMatrix,
                                      int light, float x, float y, int u, int v) {
        consumer.vertex(positionMatrix, x, y, 0.0f)
                .color(255, 255, 255, 255)
                .texture((float) u, (float) v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                .next();
    }
}
