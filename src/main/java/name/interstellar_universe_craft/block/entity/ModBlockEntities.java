package name.interstellar_universe_craft.block.entity;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModBlockEntities {
    public static final BlockEntityType<StarGazingTableBlockEntity> STAR_GAZING_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "star_gazing_table"),
            FabricBlockEntityTypeBuilder.create(StarGazingTableBlockEntity::new, ModBlocks.STAR_GAZING_TABLE).build());

    public static final BlockEntityType<StarStorageTableBlockEntity> STAR_STORAGE_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "star_storage_table"),
            FabricBlockEntityTypeBuilder.create(StarStorageTableBlockEntity::new, ModBlocks.STAR_STORAGE_TABLE).build());

    public static final BlockEntityType<ScrollRepairTableBlockEntity> SCROLL_REPAIR_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "scroll_repair_table"),
            FabricBlockEntityTypeBuilder.create(ScrollRepairTableBlockEntity::new, ModBlocks.SCROLL_REPAIR_TABLE).build());

    public static final BlockEntityType<RitualInputTableBlockEntity> RITUAL_INPUT_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "ritual_input_table"),
            FabricBlockEntityTypeBuilder.create(RitualInputTableBlockEntity::new, ModBlocks.RITUAL_INPUT_TABLE).build());

    public static final BlockEntityType<IntegrationForgeTableBlockEntity> INTEGRATION_FORGE_TABLE = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "integration_forge_table"),
            FabricBlockEntityTypeBuilder.create(IntegrationForgeTableBlockEntity::new, ModBlocks.INTEGRATION_FORGE_TABLE).build());

    public static void registerBlockEntities() {
        InterstellarUniverseCraft.LOGGER.info("Registering block entities for " + InterstellarUniverseCraft.MOD_ID);
    }
}
