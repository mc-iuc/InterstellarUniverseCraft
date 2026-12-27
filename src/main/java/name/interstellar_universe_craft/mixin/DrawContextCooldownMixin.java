package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.item.SulfurBowState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 冷却遮罩按「每把锍曲弓」独立显示。
 * 原版 DrawContext.drawItemInSlot 只按物品类型（Item）读取 ItemCooldownManager 的冷却进度，
 * 导致一把锍曲弓进入 CD 时，物品栏里其他锍曲弓也会出现冷却遮罩。
 * 这里拦截该处读取：锍曲弓改为读取自己所在槽位的 SulfurBowState 冷却状态，
 * 其他物品仍走原版 ItemCooldownManager。
 */
@Mixin(DrawContext.class)
public class DrawContextCooldownMixin {
    @Unique
    private static ItemStack interstellar$slotStack;

    @Inject(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
            at = @At("HEAD"))
    private void interstellar$captureStack(TextRenderer textRenderer, ItemStack stack, int x, int y,
                                           String countOverride, CallbackInfo ci) {
        interstellar$slotStack = stack;
    }

    @Redirect(method = "drawItemInSlot(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/ItemCooldownManager;getCooldownProgress(Lnet/minecraft/item/Item;F)F"))
    private float interstellar$perBowCooldown(ItemCooldownManager manager, Item item, float tickDelta) {
        if (item == ModItems.INTEGRATOR_SULFUR_BOW) {
            ItemStack stack = interstellar$slotStack;
            PlayerEntity player = MinecraftClient.getInstance().player;
            if (player == null || stack == null || stack.getItem() != item) return 0.0f;
            return SulfurBowState.getCooldownProgress(player, stack, tickDelta);
        }
        return manager.getCooldownProgress(item, tickDelta);
    }
}
