package name.interstellar_universe_craft.compat.jei;

import net.minecraft.item.ItemStack;

/**
 * JEI 展示用的卷轴修补台配方：残缺的锍曲弓之方 → 锍曲弓之方。
 * 仅用于 JEI 展示，不参与实际修补逻辑（实际逻辑在 ScrollRepairTableBlockEntity）。
 */
public record ScrollRepairRecipe(ItemStack input, ItemStack output, int starlightCost, int durationTicks) {
}
