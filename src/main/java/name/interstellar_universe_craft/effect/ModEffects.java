package name.interstellar_universe_craft.effect;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEffects {
    // 在这里注册效果
    public static final StatusEffect METAL_BLASTING = registerEffect("metal_blasting",
            new MetalBlastingEffect());
    public static final StatusEffect ELEMENT_METAL = registerEffect("element_metal",
            new ElementMetalEffect());
    public static final StatusEffect SULFUR_METAL_BLASTING = registerEffect("sulfur_metal_blasting",
            new SulfurMetalBlastingEffect());
    public static final StatusEffect SULFUR_METAL_CROWN = registerEffect("sulfur_metal_crown",
            new SulfurMetalCrownEffect());
    public static final StatusEffect ENERGY_REGEN_SURGE = registerEffect("energy_regen_surge",
            new EnergyRegenSurgeEffect());
    public static final StatusEffect ENERGY_CAP_BREAKTHROUGH = registerEffect("energy_cap_breakthrough",
            new EnergyCapBreakthroughEffect());
    public static final StatusEffect ENERGY_REGEN_SUSTAINED = registerEffect("energy_regen_sustained",
            new EnergyRegenSustainedEffect());

    private static StatusEffect registerEffect(String name, StatusEffect effect) {
        return Registry.register(Registries.STATUS_EFFECT,
                new Identifier(InterstellarUniverseCraft.MOD_ID, name), effect);
    }

    public static void registerEffects() {
        InterstellarUniverseCraft.LOGGER.info("Registering effects for " + InterstellarUniverseCraft.MOD_ID);
    }
}
