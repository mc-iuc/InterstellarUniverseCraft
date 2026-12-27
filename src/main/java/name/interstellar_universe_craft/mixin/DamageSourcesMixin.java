package name.interstellar_universe_craft.mixin;

import name.interstellar_universe_craft.damage.ModDamageTypes;
import name.interstellar_universe_craft.entity.SulfurArrowEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.damage.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让锍曲弓（SulfurArrowEntity）的箭矢伤害走金属性伤害类型。
 * 拦截 DamageSources.arrow()，当 projectile 是锍曲弓箭矢时返回金属性伤害源。
 */
@Mixin(DamageSources.class)
public class DamageSourcesMixin {
    @Shadow
    private Registry<DamageType> registry;

    @Inject(method = "arrow", at = @At("HEAD"), cancellable = true)
    private void sulfurArrowMetalDamage(PersistentProjectileEntity projectile, net.minecraft.entity.Entity attacker,
                                         CallbackInfoReturnable<DamageSource> cir) {
        if (projectile instanceof SulfurArrowEntity) {
            RegistryEntry<DamageType> entry = registry.getEntry(ModDamageTypes.METAL).orElseThrow();
            cir.setReturnValue(new DamageSource(entry, attacker != null ? attacker : projectile));
        }
    }
}
