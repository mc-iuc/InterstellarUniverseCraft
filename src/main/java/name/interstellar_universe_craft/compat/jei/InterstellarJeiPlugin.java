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
import name.interstellar_universe_craft.client.screen.IntegrationForgeTableScreen;
import name.interstellar_universe_craft.client.screen.ScrollRepairTableScreen;
import name.interstellar_universe_craft.integration.IntegrationForgeLayouts;
import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.starlight.StarlightNetwork;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * JEI 可选联动插件（仅当 JEI 已安装时由 JEI 通过 jei_mod_plugin 入口加载）。
 * - 注册「卷轴修补台」配方类别：展示「残缺的锍曲弓之方 → 锍曲弓之方」，标注需要 200 星辉、耗时 10 秒，
 *   支持配方转移，点击 GUI 进度箭头区域打开配方
 * - 注册「集成锻造台」配方类别：展示「锍曲弓之方 + 8 槽材料 → 锍曲弓」，标注需要 500 星辉、耗时 5 秒，
 *   集成锻造台为催化剂，支持配方转移，点击 GUI 铁砧区域（167,42,43×37）打开配方
 * - 注册「显星体仪式」配方类别：展示「中心输入台放显星体载体（或显星体-属性）+ 四角输入台放属性粉尘
 *   → 按概率生成的显星体」，主属性与 0–2 个副属性记在备注；仪式输入台为催化剂并标注「夜间」，
 *   五个输入台各需 100 星辉充能激活（共 500 星辉）
 */
@JeiPlugin
public class InterstellarJeiPlugin implements IModPlugin {
    public static final Identifier PLUGIN_UID =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "jei_plugin");

    public static final RecipeType<ScrollRepairRecipe> SCROLL_REPAIR = RecipeType.create(
            InterstellarUniverseCraft.MOD_ID, "scroll_repair", ScrollRepairRecipe.class);

    public static final RecipeType<IntegrationForgeRecipe> INTEGRATION_FORGE = RecipeType.create(
            InterstellarUniverseCraft.MOD_ID, "integration_forge", IntegrationForgeRecipe.class);

    public static final RecipeType<ManifestStarRitualRecipe> MANIFEST_STAR_RITUAL = RecipeType.create(
            InterstellarUniverseCraft.MOD_ID, "manifest_star_ritual", ManifestStarRitualRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new ScrollRepairRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new IntegrationForgeRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new ManifestStarRitualRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(SCROLL_REPAIR, List.of(new ScrollRepairRecipe(
                new ItemStack(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT),
                new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT),
                StarlightNetwork.REPAIR_TOTAL_ENERGY,
                StarlightNetwork.REPAIR_TOTAL_TICKS)));
        registration.addRecipes(INTEGRATION_FORGE, List.of(createIntegrationForgeRecipe()));
        registration.addRecipes(MANIFEST_STAR_RITUAL, List.of(createManifestStarRitualRecipe()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.SCROLL_REPAIR_TABLE), SCROLL_REPAIR);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.INTEGRATION_FORGE_TABLE), INTEGRATION_FORGE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.RITUAL_INPUT_TABLE), MANIFEST_STAR_RITUAL);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new ScrollRepairRecipeTransferInfo());
        registration.addRecipeTransferHandler(new IntegrationForgeRecipeTransferInfo());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        // 点击卷轴修补台 GUI 的进度箭头区域可打开该配方
        registration.addRecipeClickArea(ScrollRepairTableScreen.class, 98, 57, 36, 16, SCROLL_REPAIR);
        // 点击集成锻造台 GUI 的铁砧区域（167,42,43×37）可打开该配方
        registration.addRecipeClickArea(IntegrationForgeTableScreen.class, 167, 42, 43, 37, INTEGRATION_FORGE);
    }

    /** 由 IntegrationForgeLayouts 的锍曲弓之方弓形布局生成 JEI 配方（显星体槽含 8 种显星体-属性） */
    private static IntegrationForgeRecipe createIntegrationForgeRecipe() {
        List<List<ItemStack>> materials = new ArrayList<>();
        for (IntegrationForgeLayouts.MaterialSlot slot
                : IntegrationForgeLayouts.getLayout(new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT))) {
            materials.add(switch (slot.kind()) {
                case ENERGY_CORE_MODULE -> List.of(new ItemStack(ModItems.ENERGY_CORE_MODULE));
                case ELASTIC_ALLOY -> List.of(new ItemStack(ModItems.ELASTIC_ALLOY));
                case ENERGY_STORAGE_BATTERY -> List.of(new ItemStack(ModItems.ENERGY_STORAGE_BATTERY));
                case MANIFEST_STAR -> List.of(
                        new ItemStack(ModItems.MANIFEST_STAR_POISON),
                        new ItemStack(ModItems.MANIFEST_STAR_ICE),
                        new ItemStack(ModItems.MANIFEST_STAR_RAY),
                        new ItemStack(ModItems.MANIFEST_STAR_ELECTRICITY),
                        new ItemStack(ModItems.MANIFEST_STAR_STONE),
                        new ItemStack(ModItems.MANIFEST_STAR_METAL),
                        new ItemStack(ModItems.MANIFEST_STAR_FOREST),
                        new ItemStack(ModItems.MANIFEST_STAR_LEAF));
            });
        }
        return new IntegrationForgeRecipe(
                new ItemStack(ModItems.SULFUR_BOW_BLUEPRINT),
                materials,
                new ItemStack(ModItems.INTEGRATOR_SULFUR_BOW),
                StarlightNetwork.FORGE_CRAFT_STARLIGHT_COST,
                StarlightNetwork.FORGE_CRAFT_TICKS);
    }

    /** 显星体仪式 JEI 配方：中心输入台载体或显星体-属性，四角属性粉尘，产出按概率生成的显星体 */
    private static ManifestStarRitualRecipe createManifestStarRitualRecipe() {
        List<ItemStack> manifestStars = List.of(
                new ItemStack(ModItems.MANIFEST_STAR_POISON),
                new ItemStack(ModItems.MANIFEST_STAR_ICE),
                new ItemStack(ModItems.MANIFEST_STAR_RAY),
                new ItemStack(ModItems.MANIFEST_STAR_ELECTRICITY),
                new ItemStack(ModItems.MANIFEST_STAR_STONE),
                new ItemStack(ModItems.MANIFEST_STAR_METAL),
                new ItemStack(ModItems.MANIFEST_STAR_FOREST),
                new ItemStack(ModItems.MANIFEST_STAR_LEAF));
        List<ItemStack> centerOptions = new ArrayList<>();
        centerOptions.add(new ItemStack(ModItems.MANIFEST_STAR_CARRIER));
        centerOptions.addAll(manifestStars);
        List<ItemStack> dusts = List.of(
                new ItemStack(ModItems.DUST_OF_POISON),
                new ItemStack(ModItems.DUST_OF_ICE),
                new ItemStack(ModItems.DUST_OF_RAY),
                new ItemStack(ModItems.DUST_OF_ELECTRICITY),
                new ItemStack(ModItems.DUST_OF_STONE),
                new ItemStack(ModItems.DUST_OF_METAL),
                new ItemStack(ModItems.DUST_OF_FOREST),
                new ItemStack(ModItems.DUST_OF_LEAF));
        return new ManifestStarRitualRecipe(centerOptions, dusts, manifestStars,
                StarlightNetwork.INPUT_TABLE_STARLIGHT_MAX, 5);
    }
}
