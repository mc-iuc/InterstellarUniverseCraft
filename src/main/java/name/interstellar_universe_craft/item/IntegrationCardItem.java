package name.interstellar_universe_craft.item;

import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.SlotType;
import dev.emi.trinkets.api.TrinketEnums;
import dev.emi.trinkets.api.TrinketItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.List;

/**
 * 集成卡：只能装备到 Trinkets 的「集成卡槽」（integration/card）。
 * - 其他 Trinkets 槽不可放入（canEquip 校验槽位）
 * - 右键可直接装备
 * - 死亡保留（DropRule.KEEP）
 * 具体哪张卡对应哪个集成器，见 {@code integration.IntegrationRegistry}。
 */
public class IntegrationCardItem extends TrinketItem {
    public IntegrationCardItem(Settings settings) {
        super(settings);
    }

    /** 槽位是否为集成卡专用槽 integration/card */
    public static boolean isIntegrationCardSlot(SlotReference slot) {
        if (slot == null) return false;
        SlotType type = slot.inventory().getSlotType();
        return "integration".equals(type.getGroup()) && "card".equals(type.getName());
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotReference slot, LivingEntity entity) {
        return isIntegrationCardSlot(slot);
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
