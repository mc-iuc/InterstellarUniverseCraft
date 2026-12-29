package name.interstellar_universe_craft.particle;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.DefaultParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/** 本模组粒子类型注册 */
public final class ModParticles {
    /** 观星台夜间收集星辉时的星空粒子（仅视觉表现） */
    public static final DefaultParticleType STAR_GAZING_STARLIGHT = FabricParticleTypes.simple(true);
    /** 观星台白天缓冲未清空时向外发散的星空粒子（仅视觉表现） */
    public static final DefaultParticleType STAR_GAZING_DISPERSING = FabricParticleTypes.simple(true);
    /** 储星台储有星辉时环绕的橙色粒子（仅视觉表现） */
    public static final DefaultParticleType STAR_STORAGE_STARLIGHT = FabricParticleTypes.simple(true);

    private ModParticles() {
    }

    public static void registerParticles() {
        Registry.register(Registries.PARTICLE_TYPE,
                new Identifier(InterstellarUniverseCraft.MOD_ID, "star_gazing_starlight"),
                STAR_GAZING_STARLIGHT);
        Registry.register(Registries.PARTICLE_TYPE,
                new Identifier(InterstellarUniverseCraft.MOD_ID, "star_gazing_dispersing"),
                STAR_GAZING_DISPERSING);
        Registry.register(Registries.PARTICLE_TYPE,
                new Identifier(InterstellarUniverseCraft.MOD_ID, "star_storage_starlight"),
                STAR_STORAGE_STARLIGHT);
    }
}
