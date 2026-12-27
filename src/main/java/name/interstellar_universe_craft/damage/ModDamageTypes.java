package name.interstellar_universe_craft.damage;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * 金属性伤害类型（Metal Damage）：锍曲弓与金爆共用。
 * 伤害类型本体由 data/interstellar-universe-craft/damage_type/metal.json 定义。
 */
public class ModDamageTypes {
    public static final RegistryKey<DamageType> METAL = RegistryKey.of(
            RegistryKeys.DAMAGE_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "metal"));

    /** 创建金属性伤害源（无攻击者） */
    public static DamageSource metal(World world) {
        return new DamageSource(
                world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).getEntry(METAL).orElseThrow());
    }

    /** 创建金属性伤害源（带攻击者） */
    public static DamageSource metal(World world, net.minecraft.entity.Entity attacker) {
        return new DamageSource(
                world.getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).getEntry(METAL).orElseThrow(),
                attacker);
    }

    /** 判断一个伤害源是否为金属性伤害 */
    public static boolean isMetal(DamageSource source) {
        return source.isOf(METAL);
    }
}
