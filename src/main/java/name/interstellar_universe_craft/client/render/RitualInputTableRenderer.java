package name.interstellar_universe_craft.client.render;

import name.interstellar_universe_craft.block.entity.RitualInputTableBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

/** 仪式输入台渲染：展示物品在台内小架子上方缓慢自转并带柔和光效；未充满星辉（未激活）时不旋转、不发光。 */
public class RitualInputTableRenderer implements BlockEntityRenderer<RitualInputTableBlockEntity> {
    private static final Identifier GLOW_TEXTURE =
            new Identifier("interstellar-universe-craft", "textures/entity/ritual_input_table_glow.png");

    public RitualInputTableRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    @Override
    public void render(RitualInputTableBlockEntity entity, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light, int overlay) {
        ItemStack stack = entity.getDisplayed();
        if (stack.isEmpty()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        boolean activated = entity.isActivated();
        int fullLight = LightmapTextureManager.pack(15, 15);
        long time = entity.getWorld() != null ? entity.getWorld().getTime() : 0L;
        float pulse = 0.5f + 0.5f * MathHelper.sin((time + tickDelta) * 0.10f);

        matrices.push();
        // 小架子顶面在 y=5/16=0.3125；物品模型缩放 0.5 后半高 0.25，使底部正好落在架面上
        matrices.translate(0.5, 0.5625, 0.5);
        // 激活后缓慢自转：1 度/刻（约 6 秒一圈），叠加 tickDelta 保证帧间平滑；未激活保持静止
        float angle = activated ? (time + tickDelta) * 1.0f : 0.0f;
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(angle));
        matrices.scale(0.5f, 0.5f, 0.5f);
        // 激活后满亮度渲染（带微光），未激活按正常光照渲染
        client.getItemRenderer().renderItem(
                stack, ModelTransformationMode.FIXED, activated ? fullLight : light, overlay,
                matrices, vertexConsumers, entity.getWorld(), 0);
        matrices.pop();

        if (!activated) return;

        // 柔和光晕：面向镜头的小光斑，透明度轻微呼吸
        matrices.push();
        matrices.translate(0.5, 0.5625, 0.5);
        if (client.gameRenderer != null) {
            matrices.multiply(client.gameRenderer.getCamera().getRotation());
        }
        float size = 0.34f + 0.03f * pulse;
        int alpha = Math.round((0.18f + 0.10f * pulse) * 255.0f);
        VertexConsumer glow = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucentEmissive(GLOW_TEXTURE));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        glow.vertex(mat, -size, -size, 0).color(190, 180, 255, alpha).texture(0, 1)
                .overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(0, 0, 1).next();
        glow.vertex(mat, size, -size, 0).color(190, 180, 255, alpha).texture(1, 1)
                .overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(0, 0, 1).next();
        glow.vertex(mat, size, size, 0).color(190, 180, 255, alpha).texture(1, 0)
                .overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(0, 0, 1).next();
        glow.vertex(mat, -size, size, 0).color(190, 180, 255, alpha).texture(0, 0)
                .overlay(OverlayTexture.DEFAULT_UV).light(fullLight).normal(0, 0, 1).next();
        matrices.pop();
    }
}
