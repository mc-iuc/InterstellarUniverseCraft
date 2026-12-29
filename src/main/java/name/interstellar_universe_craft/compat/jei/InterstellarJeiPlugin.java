package name.interstellar_universe_craft.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.client.screen.ScrollRepairTableScreen;
import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.List;

/**
 * JEI 可选联动插件（仅当 JEI 已安装时由 JEI 通过 jei_mod_plugin 入口加载）。
 * - 注册「卷轴修补台」配方类别
 * - 展示「残缺的锍曲弓之方 → 锍曲弓之方」，标注需要 200 星辉、耗时 10 秒
 * - 支持通过 JEI 配方转移按钮把残缺的锍曲弓之方填入中心输入槽
 */
@JeiPlugin
public class InterstellarJeiPlugin implements IModPlugin {
    public static final Identifier PLUGIN_UID =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "jei_plugin");

    public static final RecipeType<ScrollRepairRecipe> SCROLL_REPAIR = RecipeType.create(
            InterstellarUniverseCraft.MOD_ID, "scroll_repair", ScrollRepairRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new ScrollRepairRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SCROLL_REPAIR, List.of(new ScrollRepairRecipe(
                new ItemStack(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT),
                new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT),
                StarlightNetwork.REPAIR_TOTAL_ENERGY,
                StarlightNetwork.REPAIR_TOTAL_TICKS)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SCROLL_REPAIR_TABLE), SCROLL_REPAIR);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new ScrollRepairRecipeTransferInfo());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // 点击卷轴修补台 GUI 的进度箭头区域可打开该配方
        registration.addRecipeClickArea(ScrollRepairTableScreen.class, 98, 57, 36, 16, SCROLL_REPAIR);
    }
}
