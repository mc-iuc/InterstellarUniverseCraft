package name.interstellar_universe_craft.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.item.SulfurBowItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 手持锍曲弓（第一人称）时，将原版十字准星替换为 GUI 图集贴图绘制的斜十字（X 形）准星。
 * 贴图位于 assets/interstellar-universe-craft/textures/gui/sprites/hud/sulfur_bow_crosshair.png，
 * 由原版 GUI 图集自动收录；混合模式沿用原版准星的反色混合，呈现与原版一致的半透明自适应效果。
 */
@Mixin(InGameHud.class)
public class SulfurBowCrosshairMixin {
    private static final Identifier CROSSHAIR_SPRITE = new Identifier(
            InterstellarUniverseCraft.MOD_ID, "hud/sulfur_bow_crosshair");
    private static final int SIZE = 15;

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void renderSulfurBowCrosshair(DrawContext context, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hudHidden) return;
        if (!client.options.getPerspective().isFirstPerson()) return;
        if (!(player.getMainHandStack().getItem() instanceof SulfurBowItem)) return;

        // 与原版准星相同的反色混合：白色像素处将背景反色，呈现半透明效果
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SrcFactor.ONE_MINUS_DST_COLOR,
                GlStateManager.DstFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SrcFactor.ONE,
                GlStateManager.DstFactor.ZERO);

        int x = (context.getScaledWindowWidth() - SIZE) / 2;
        int y = (context.getScaledWindowHeight() - SIZE) / 2;
        context.drawGuiTexture(CROSSHAIR_SPRITE, x, y, SIZE, SIZE);

        RenderSystem.defaultBlendFunc();
        ci.cancel();
    }
}
