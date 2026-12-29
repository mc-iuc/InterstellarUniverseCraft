package name.interstellar_universe_craft.compat.jei;

import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import name.interstellar_universe_craft.block.entity.ScrollRepairTableBlockEntity;
import name.interstellar_universe_craft.screen.ModScreenHandlers;
import name.interstellar_universe_craft.screen.ScrollRepairTableScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;

import java.util.List;
import java.util.Optional;

/**
 * JEI 配方转移信息：点击配方转移按钮时把残缺的锍曲弓之方自动填入中心输入槽。
 * 仅声明配方槽位（中心槽 0）与玩家物品栏槽位（10–45），实际移动由 JEI 标准流程完成。
 */
public class ScrollRepairRecipeTransferInfo
        implements IRecipeTransferInfo<ScrollRepairTableScreenHandler, ScrollRepairRecipe> {
    @Override
    public Class<? extends ScrollRepairTableScreenHandler> getContainerClass() {
        return ScrollRepairTableScreenHandler.class;
    }

    @Override
    public Optional<ScreenHandlerType<ScrollRepairTableScreenHandler>> getMenuType() {
        return Optional.of(ModScreenHandlers.SCROLL_REPAIR_TABLE);
    }

    @Override
    public RecipeType<ScrollRepairRecipe> getRecipeType() {
        return InterstellarJeiPlugin.SCROLL_REPAIR;
    }

    @Override
    public boolean canHandle(ScrollRepairTableScreenHandler container, ScrollRepairRecipe recipe) {
        return true;
    }

    @Override
    public List<Slot> getRecipeSlots(ScrollRepairTableScreenHandler container, ScrollRepairRecipe recipe) {
        return List.of(container.slots.get(ScrollRepairTableBlockEntity.INPUT_SLOT));
    }

    @Override
    public List<Slot> getInventorySlots(ScrollRepairTableScreenHandler container, ScrollRepairRecipe recipe) {
        int start = ScrollRepairTableBlockEntity.INVENTORY_SIZE;
        return container.slots.subList(start, start + 36);
    }
}
