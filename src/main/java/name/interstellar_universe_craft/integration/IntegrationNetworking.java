package name.interstellar_universe_craft.integration;

import dev.emi.trinkets.api.TrinketsApi;
import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.energy.StarEnergy;
import name.interstellar_universe_craft.item.IntegrationCardItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * 集成释放的网络入口：客户端蓄力完成后发送 C2S 空包，服务端校验后执行大招。
 */
public final class IntegrationNetworking {
    public static final Identifier RELEASE_CHANNEL =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "integration_release");

    public static void registerServerReceiver() {
        ServerPlayNetworking.registerGlobalReceiver(RELEASE_CHANNEL, (server, player, handler, buf, responseSender) ->
                server.execute(() -> tryRelease(player)));
    }

    /** 服务端校验并释放：手持集成器 + 对应集成卡 + 冷却结束 + 星能足够 + 额外条件 */
    public static void tryRelease(ServerPlayerEntity player) {
        ItemStack held = player.getMainHandStack();
        Item integrator = held.getItem();
        IntegrationRegistry.Entry entry = IntegrationRegistry.get(integrator);
        if (entry == null) return; // 手持的不是集成器

        // 需要装备对应的集成卡
        if (!hasCardEquipped(player, entry.card())) {
            player.sendMessage(Text.translatable("message.interstellar-universe-craft.integration.no_card"), true);
            return;
        }

        // 冷却检查（每个集成器独立）；大招效果存续期间提示「正在释放中」而非冷却秒数
        long remain = IntegrationCooldown.getRemainingTicks(player, integrator);
        if (remain > 0) {
            if (entry.ultimate().isCasting(player)) {
                player.sendMessage(Text.translatable("message.interstellar-universe-craft.integration.casting"), true);
            } else {
                player.sendMessage(Text.translatable("message.interstellar-universe-craft.integration.cooldown",
                        (remain + 19) / 20), true);
            }
            return;
        }

        if (!entry.ultimate().canCast(player, held)) return;

        // 蓄力型大招（chargeTicks > 0）的 STE 已在客户端蓄力期间持续扣除，这里不再重复检查/扣费
        if (entry.ultimate().chargeTicks() <= 0) {
            int cost = entry.ultimate().steCost();
            if (cost > 0) {
                if (StarEnergy.get() < cost) return;
                StarEnergy.add(-cost);
            }
        }

        entry.ultimate().cast(player, held);
        // 冷却只记在「集成（大招）」上（IntegrationCooldown）；冷却视觉显示在对应的集成卡上（不是集成器物品）
        // 星芒·时缩：按手持集成器上的附魔等级缩减 H 冷却（大招可决定哪一段参与缩减）
        int cooldown = entry.ultimate().effectiveCooldownTicks(player);
        IntegrationCooldown.set(player, integrator, cooldown);
        player.getItemCooldownManager().set(entry.card(), cooldown);
    }

    /** 玩家是否在 Trinkets 的 integration/card 槽中装备了指定集成卡（其他槽位不生效） */
    public static boolean hasCardEquipped(LivingEntity player, Item card) {
        return TrinketsApi.getTrinketComponent(player)
                .map(component -> component.getEquipped(stack -> stack.isOf(card)).stream()
                        .anyMatch(pair -> IntegrationCardItem.isIntegrationCardSlot(pair.getLeft())))
                .orElse(false);
    }
}
