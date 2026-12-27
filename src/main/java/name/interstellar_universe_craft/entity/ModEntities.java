package name.interstellar_universe_craft.entity;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 注册 Mod 自定义实体。
 */
public class ModEntities {
    public static final EntityType<SulfurArrowEntity> SULFUR_ARROW = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "sulfur_arrow"),
            FabricEntityTypeBuilder.<SulfurArrowEntity>create(SpawnGroup.MISC, SulfurArrowEntity::new)
                    .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(20)
                    .build()
    );

    public static final EntityType<MetalDomainEntity> METAL_DOMAIN = Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "metal_domain"),
            FabricEntityTypeBuilder.<MetalDomainEntity>create(SpawnGroup.MISC, MetalDomainEntity::new)
                    .dimensions(EntityDimensions.fixed(0.1f, 0.1f))
                    .trackRangeBlocks(64)
                    .trackedUpdateRate(20)
                    .build()
    );

    public static void registerModEntities() {
        InterstellarUniverseCraft.LOGGER.debug("Registering mod entities for " + InterstellarUniverseCraft.MOD_ID);
    }
}
