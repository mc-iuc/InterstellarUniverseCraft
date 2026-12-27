package name.interstellar_universe_craft.item;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.TrinketEnums;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.List;

/**
 * 集成卡：可装备到 Trinkets 的「集成卡槽」（integration/card）。
 * - 右键可直接装备
 * - 死亡保留（DropRule.KEEP）
 * 具体哪张卡对应哪个集成器，见 {@code integration.IntegrationRegistry}。
 */
public class IntegrationCardItem extends TrinketItem {
    public IntegrationCardItem(Settings settings) {
        super(settings);
    }

    @Override
    public TrinketEnums.DropRule getDropRule(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return TrinketEnums.DropRule.KEEP;
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.interstellar-universe-craft.integration_card"));
    }
}
