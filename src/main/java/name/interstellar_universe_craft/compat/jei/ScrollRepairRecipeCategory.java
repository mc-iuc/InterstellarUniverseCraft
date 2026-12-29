package name.interstellar_universe_craft.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import name.interstellar_universe_craft.block.ModBlocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/**
 * JEI 配方类别：卷轴修补台。
 * 展示「残缺的锍曲弓之方 → 锍曲弓之方」，并标注需要 200 星辉、耗时 10 秒。
 */
public class ScrollRepairRecipeCategory implements IRecipeCategory<ScrollRepairRecipe> {
    private static final int WIDTH = 112;
    private static final int HEIGHT = 58;
    private static final int INPUT_X = 16;
    private static final int INPUT_Y = 12;
    private static final int OUTPUT_X = 88;
    private static final int OUTPUT_Y = 12;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slotBackground;

    public ScrollRepairRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.SCROLL_REPAIR_TABLE));
        this.slotBackground = guiHelper.getSlotDrawable();
    }

    @Override
    public RecipeType<ScrollRepairRecipe> getRecipeType() {
        return InterstellarJeiPlugin.SCROLL_REPAIR;
    }

    @Override
    public Text getTitle() {
        return Text.translatable("jei.interstellar-universe-craft.category.scroll_repair");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ScrollRepairRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, INPUT_X, INPUT_Y)
                .setBackground(slotBackground, -1, -1)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.input());
        builder.addSlot(RecipeIngredientRole.OUTPUT, OUTPUT_X, OUTPUT_Y)
                .setBackground(slotBackground, -1, -1)
                .addIngredient(VanillaTypes.ITEM_STACK, recipe.output());
    }

    @Override
    public void draw(ScrollRepairRecipe recipe, IRecipeSlotsView recipeSlotsView, DrawContext drawContext,
                     double mouseX, double mouseY) {
        // 中间箭头（原版灰白风格）
        int arrowStart = INPUT_X + 20;
        int arrowEnd = OUTPUT_X - 4;
        int midY = INPUT_Y + 8;
        int arrowColor = 0xFF404040;
        drawContext.fill(arrowStart, midY - 1, arrowEnd - 4, midY + 1, arrowColor);
        for (int i = 0; i < 4; i++) {
            int x = arrowEnd - 4 + i;
            int half = 4 - i;
            drawContext.fill(x, midY - half, x + 1, midY + half, arrowColor);
        }

        // 标注：需要 200 星辉、耗时 10 秒
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        Text starlightText = Text.translatable("jei.interstellar-universe-craft.scroll_repair.starlight",
                recipe.starlightCost());
        Text timeText = Text.translatable("jei.interstellar-universe-craft.scroll_repair.time",
                recipe.durationTicks() / 20);
        drawContext.drawText(textRenderer, starlightText,
                (WIDTH - textRenderer.getWidth(starlightText)) / 2, 34, 0x404040, false);
        drawContext.drawText(textRenderer, timeText,
                (WIDTH - textRenderer.getWidth(timeText)) / 2, 45, 0x404040, false);
    }
}
