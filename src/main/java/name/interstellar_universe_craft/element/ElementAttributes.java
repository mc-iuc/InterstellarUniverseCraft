package name.interstellar_universe_craft.element;

import name.interstellar_universe_craft.enchantment.StarRadianceEnchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 生物元素档案的客户端查询入口（同时供面板展示与伤害结算读取）。
 * 未登记的实体一律返回 {@link ElementProfile#EMPTY}（显示为「空」），包括玩家默认。
 * 若生物手持带「星芒」系列附魔的集成器，其 D/P/R 加成会并入返回的档案。
 */
public final class ElementAttributes {
    private static final Map<UUID, ElementProfile> PROFILES = new HashMap<>();

    private ElementAttributes() {
    }

    public static ElementProfile get(Entity entity) {
        if (entity == null) return ElementProfile.EMPTY;
        ElementProfile base = PROFILES.getOrDefault(entity.getUuid(), ElementProfile.EMPTY);
        if (entity instanceof LivingEntity living) {
            return StarRadianceEnchantments.applyElementBonuses(living, base);
        }
        return base;
    }

    public static ElementProfile get(UUID uuid) {
        if (uuid == null) return ElementProfile.EMPTY;
        return PROFILES.getOrDefault(uuid, ElementProfile.EMPTY);
    }

    public static void set(Entity entity, ElementProfile profile) {
        if (entity == null) return;
        if (profile == null || profile.isEmpty()) {
            PROFILES.remove(entity.getUuid());
        } else {
            PROFILES.put(entity.getUuid(), profile);
        }
    }

    public static void clear(Entity entity) {
        if (entity != null) PROFILES.remove(entity.getUuid());
    }

    public static void clearAll() {
        PROFILES.clear();
    }
}
