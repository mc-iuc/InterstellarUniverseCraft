package name.interstellar_universe_craft.client.screen;

import name.interstellar_universe_craft.screen.StarStorageTableScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class StarStorageTableScreen extends HandledScreen<StarStorageTableScreenHandler> {
    private static final Identifier BACKGROUND = new Identifier("interstellar-universe-craft", "textures/gui/star_storage_table.png");
    private static final Identifier BAR_BG = new Identifier("interstellar-universe-craft", "textures/gui/star_storage_bar_bg.png");
    private static final Identifier BAR_FILL = new Identifier("interstellar-universe-craft", "textures/gui/star_storage_bar.png");

    public StarStorageTableScreen(StarStorageTableScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 120;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int left = this.x;
        int top = this.y;
        context.drawTexture(BACKGROUND, left, top, 0, 0, backgroundWidth, backgroundHeight, backgroundWidth, backgroundHeight);

        int barX = left + 16;
        int barY = top + 42;
        context.drawTexture(BAR_BG, barX, barY, 0, 0, 144, 14, 144, 14);
        int max = Math.max(1, handler.getStoredMax());
        float ratio = MathHelper.clamp(handler.getStored() / (float) max, 0f, 1f);
        int fillW = Math.round(142 * ratio);
        if (fillW > 0) {
            context.drawTexture(BAR_FILL, barX + 1, barY + 1, 0, 0, fillW, 12, 142, 12);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0x404040, false);
        context.drawText(this.textRenderer,
                Text.translatable("gui.interstellar-universe-craft.storage.stored", handler.getStored(), handler.getStoredMax()),
                16, 28, 0x404040, false);
    }
}
