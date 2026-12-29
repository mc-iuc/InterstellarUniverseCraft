package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.energy.StarEnergy;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 星能（STE）HUD：屏幕右侧竖直能量条，贴图渲染，最大值动态取 StarEnergy.getMax()（基础 200）。
 * 蓝条下降时按固定速度匀速逼近真实值（避免指数缓动造成的忽快忽慢），上升时平滑跟随。
 */
@Mixin(InGameHud.class)
public class StarEnergyHudMixin {
    private static final int BAR_WIDTH = 8;
    private static final int BAR_HEIGHT = 120;
    private static final int FRAME_PAD = 20; // frame 贴图每边透明外扩，绘制时偏移补偿
    private static final float SMOOTH_SPEED = 12.0f;
    /** 下降匀速：每秒下降的 STE 显示值（与持续扣能的最大速率 50/秒一致，保证匀速不滞后） */
    private static final float DRAIN_SPEED = 50.0f;
    /** 竖条距屏幕右边缘的间距 */
    private static final int RIGHT_MARGIN = 20;

    private static final Identifier STE_FRAME = new Identifier(
            InterstellarUniverseCraft.MOD_ID, "textures/gui/ste_frame.png");
    private static final Identifier STE_FILL = new Identifier(
            InterstellarUniverseCraft.MOD_ID, "textures/gui/ste_fill.png");

    private static float displayedSte = 0.0f;
    private static long lastFrameTime = 0L;

    @Inject(method = "render", at = @At("TAIL"))
    private void renderStarEnergyBar(DrawContext context, float tickDelta, CallbackInfo ci) {
        long now = System.nanoTime();
        float dt = lastFrameTime == 0L ? 0.016f : (now - lastFrameTime) / 1_000_000_000f;
        lastFrameTime = now;
        float target = StarEnergy.get();
        if (target < displayedSte) {
            // 下降：匀速线性逼近，差值极小时直接吸附，避免忽快忽慢
            float step = DRAIN_SPEED * dt;
            float diff = displayedSte - target;
            displayedSte = diff <= step ? target : displayedSte - step;
        } else if (target > displayedSte) {
            // 上升：保留指数平滑，差值极小时直接吸附到目标，避免向下取整卡在 199 到不了 200
            if (target - displayedSte < 0.5f) {
                displayedSte = target;
            } else {
                displayedSte += (target - displayedSte) * (1.0f - (float) Math.exp(-SMOOTH_SPEED * dt));
            }
        } else {
            displayedSte = target;
        }

        int screenW = context.getScaledWindowWidth();
        int screenH = context.getScaledWindowHeight();

        // 右侧竖条：距右边缘 RIGHT_MARGIN，垂直居中
        int x = screenW - RIGHT_MARGIN - BAR_WIDTH;
        int y = (screenH - BAR_HEIGHT) / 2;

        // 蓝色填充（下层）：取顶部 filledHeight 像素，画到条的底部区域
        int filledHeight = (int) (displayedSte / StarEnergy.getMax() * BAR_HEIGHT);
        if (filledHeight > 0) {
            context.drawTexture(STE_FILL, x, y + (BAR_HEIGHT - filledHeight),
                    0, 0, BAR_WIDTH, filledHeight, BAR_WIDTH, BAR_HEIGHT);
        }

        // 白框（上层）：框内容在贴图内偏移 PAD，故绘制起点回退 PAD；内部透明让下层蓝条透出
        int fw = BAR_WIDTH + FRAME_PAD * 2;
        int fh = BAR_HEIGHT + FRAME_PAD * 2;
        context.drawTexture(STE_FRAME, x - FRAME_PAD, y - FRAME_PAD, 0, 0, fw, fh, fw, fh);

        // 数字提示：XXX/XXX，int 向下取整，放在条的正下方；中心线与能量条中心线对齐
        String text = (int) displayedSte + "/" + StarEnergy.getMax();
        int textW = MinecraftClient.getInstance().textRenderer.getWidth(text);
        int barCenterX = x + BAR_WIDTH / 2;
        int textX = barCenterX - textW / 2;
        int textY = y + BAR_HEIGHT + 8;
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, textX, textY, 0xFFFFFF);
    }
}
