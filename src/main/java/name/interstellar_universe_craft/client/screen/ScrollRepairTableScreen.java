package name.interstellar_universe_craft.client.screen;

import name.interstellar_universe_craft.screen.ScrollRepairTableScreenHandler;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class ScrollRepairTableScreen extends HandledScreen<ScrollRepairTableScreenHandler> {
    private static final Identifier BACKGROUND = new Identifier("interstellar-universe-craft", "textures/gui/scroll_repair_table.png");
    private static final Identifier ARROW_BG = new Identifier("interstellar-universe-craft", "textures/gui/scroll_repair_arrow_bg.png");
    private static final Identifier ARROW_FILL = new Identifier("interstellar-universe-craft", "textures/gui/scroll_repair_arrow_fill.png");
    private static final int ARROW_X = 98;
    private static final int ARROW_Y = 57;
    private static final int ARROW_W = 36;
    private static final int ARROW_H = 16;

    public ScrollRepairTableScreen(ScrollRepairTableScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 208;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int left = this.x;
        int top = this.y;
        context.drawTexture(BACKGROUND, left, top, 0, 0, backgroundWidth, backgroundHeight, backgroundWidth, backgroundHeight);

        // 右侧箭头进度：随修补进度从左向右填充
        int arrowX = left + ARROW_X;
        int arrowY = top + ARROW_Y;
        context.drawTexture(ARROW_BG, arrowX, arrowY, 0, 0, ARROW_W, ARROW_H, ARROW_W, ARROW_H);
        float ratio = MathHelper.clamp(handler.getProgress() / (float) StarlightNetwork.REPAIR_TOTAL_TICKS, 0f, 1f);
        int fillW = Math.round(ARROW_W * ratio);
        if (fillW > 0) {
            context.drawTexture(ARROW_FILL, arrowX, arrowY, 0, 0, fillW, ARROW_H, ARROW_W, ARROW_H);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        int titleX = (this.backgroundWidth - this.textRenderer.getWidth(this.title)) / 2;
        context.drawText(this.textRenderer, this.title, titleX, 4, 0x404040, false);
    }
}
