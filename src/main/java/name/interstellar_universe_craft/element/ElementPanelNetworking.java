package name.interstellar_universe_craft.element;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 元素面板服务端查询：
 * 原版 1.20.4 不会把非玩家生物的状态效果同步到客户端，
 * 因此客户端无法直接读取目标身上的 [金爆]/[锍金爆]。
 * 客户端发送目标实体 ID，服务端按真实状态计算金属性易伤 MV 后回传。
 */
public final class ElementPanelNetworking {
    public static final Identifier QUERY_CHANNEL =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "element_panel_query");
    public static final Identifier SYNC_CHANNEL =
            new Identifier(InterstellarUniverseCraft.MOD_ID, "element_panel_sync");

    /** 允许查询的最远距离平方（与服务端面板瞄准距离上限一致） */
    private static final double MAX_QUERY_DISTANCE_SQ = 128.0 * 128.0;

    private ElementPanelNetworking() {
    }

    public static void registerServerReceiver() {
        ServerPlayNetworking.registerGlobalReceiver(QUERY_CHANNEL,
                (server, player, handler, buf, responseSender) -> {
                    int entityId = buf.readInt();
                    server.execute(() -> sendEntityData(player, entityId));
                });
    }

    private static void sendEntityData(ServerPlayerEntity player, int entityId) {
        Entity entity = player.getWorld().getEntityById(entityId);
        if (!(entity instanceof LivingEntity living)) return;
        if (living.squaredDistanceTo(player) > MAX_QUERY_DISTANCE_SQ) return;

        PacketByteBuf out = PacketByteBufs.create();
        out.writeInt(entityId);
        out.writeFloat(MetalVulnerability.get(living));
        ServerPlayNetworking.send(player, SYNC_CHANNEL, out);
    }
}
