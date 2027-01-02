package name.interstellar_universe_craft.gen;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.item.ModItemGroups;
import name.interstellar_universe_craft.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.data.client.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.TextifiedException;

import java.util.Optional;

public class ModItemModelGenerator extends FabricModelProvider {
    public ModItemModelGenerator(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.TUNGSTEN_BLOCK);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.TUNGSTEN_ORE);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.DEEPSLATE_TUNGSTEN_ORE);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.ALUMINIUM_BLOCK);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.ALUMINIUM_ORE);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.DEEPSLATE_ALUMINIUM_ORE);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.LAMP);
        blockStateModelGenerator.registerSimpleCubeAll(ModBlocks.RITUAL_PEDESTAL);
        // 能量管道、棱镜（prism）、仪式输入台（ritual_input_table）、卷轴修补台（scroll_repair_table）、集成锻造台（integration_forge_table）的 blockstate / 模型 / 物品模型均手写在 resources 中，不经 datagen 生成
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(ModItems.TUNGSTEN_INGOT,Models.GENERATED);
        itemModelGenerator.register(ModItems.TUNGSTEN_NUGGET,Models.GENERATED);
        itemModelGenerator.register(ModItems.RAW_TUNGSTEN,Models.GENERATED);
        itemModelGenerator.register(ModItems.TUNGSTEN_WIRE,Models.GENERATED);

        itemModelGenerator.register(ModItems.ALUMINIUM_INGOT,Models.GENERATED);
        itemModelGenerator.register(ModItems.ALUMINIUM_NUGGET,Models.GENERATED);
        itemModelGenerator.register(ModItems.RAW_ALUMINIUM,Models.GENERATED);

        itemModelGenerator.register(ModItems.NIOBIUM_INGOT,Models.GENERATED);
        itemModelGenerator.register(ModItems.NIOBIUM_NUGGET,Models.GENERATED);
        itemModelGenerator.register(ModItems.RAW_NIOBIUM,Models.GENERATED);

        itemModelGenerator.register(ModItems.RAW_SILICON,Models.GENERATED);
        itemModelGenerator.register(ModItems.CARBON_SILICON_MIXTURE,Models.GENERATED);

        itemModelGenerator.register(ModItems.LAMP_BULB,Models.GENERATED);
        itemModelGenerator.register(ModItems.MINERAL_DETECTOR,Models.GENERATED);

        itemModelGenerator.register(ModItems.ELEMENT,Models.GENERATED);
        itemModelGenerator.register(ModItems.INTEGRATION,Models.GENERATED);
        itemModelGenerator.register(ModItems.MISC,Models.GENERATED);

        itemModelGenerator.register(ModItems.DUST_OF_LEAF,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_POISON,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_ICE,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_RAY,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_ELECTRICITY,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_STONE,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_FOREST,Models.GENERATED);
        itemModelGenerator.register(ModItems.DAZZLING_STAR,Models.GENERATED);
        itemModelGenerator.register(ModItems.STAR_ENERGY_JAR,Models.GENERATED);

        itemModelGenerator.register(ModItems.INTEGRATED_CARD_CARINA,Models.GENERATED);
        itemModelGenerator.register(ModItems.INTEGRATED_CARD_SCORPIO,Models.GENERATED);
        itemModelGenerator.register(ModItems.INTEGRATED_CARD_SERPENT,Models.GENERATED);
        itemModelGenerator.register(ModItems.INTEGRATED_CARD_GEMINI,Models.GENERATED);
        itemModelGenerator.register(ModItems.INTEGRATED_CARD_CORONA_AUSTRALIS,Models.GENERATED);

        itemModelGenerator.register(ModBlocks.TUNGSTEN_BLOCK.asItem(),registerItemBlock(ModBlocks.TUNGSTEN_BLOCK));
        itemModelGenerator.register(ModBlocks.TUNGSTEN_ORE.asItem(),registerItemBlock(ModBlocks.TUNGSTEN_ORE));
        itemModelGenerator.register(ModBlocks.DEEPSLATE_TUNGSTEN_ORE.asItem(),registerItemBlock(ModBlocks.DEEPSLATE_TUNGSTEN_ORE));

        itemModelGenerator.register(ModBlocks.ALUMINIUM_BLOCK.asItem(),registerItemBlock(ModBlocks.ALUMINIUM_BLOCK));
        itemModelGenerator.register(ModBlocks.ALUMINIUM_ORE.asItem(),registerItemBlock(ModBlocks.ALUMINIUM_ORE));
        itemModelGenerator.register(ModBlocks.DEEPSLATE_ALUMINIUM_ORE.asItem(),registerItemBlock(ModBlocks.DEEPSLATE_ALUMINIUM_ORE));

        itemModelGenerator.register(ModBlocks.LAMP.asItem(),registerItemBlock(ModBlocks.LAMP));
        itemModelGenerator.register(ModBlocks.RITUAL_PEDESTAL.asItem(),registerItemBlock(ModBlocks.RITUAL_PEDESTAL));

        //锍镀匿葬
        // 锍曲弓是 BowItem，模型由 resources 手写（含拉弓动画），不在 datagen 生成，避免重复冲突
        itemModelGenerator.register(ModItems.SULFUR_BOW_BLUEPRINT,Models.GENERATED);
        itemModelGenerator.register(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT,Models.GENERATED);
        itemModelGenerator.register(ModItems.REPAIR_CLOTH,Models.GENERATED);
        itemModelGenerator.register(ModItems.REPAIR_GLUE,Models.GENERATED);
        itemModelGenerator.register(ModItems.REPAIR_WAX,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_POISON,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_ICE,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_RAY,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_ELECTRICITY,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_STONE,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_METAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_FOREST,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_LEAF,Models.GENERATED);
        itemModelGenerator.register(ModItems.MANIFEST_STAR_CARRIER,Models.GENERATED);
        itemModelGenerator.register(ModItems.STARCLUSTER_STONE,Models.GENERATED);
        itemModelGenerator.register(ModItems.EARTH_PHASE_DUST_CRYSTAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.WATER_PHASE_DUST_CRYSTAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.FIRE_PHASE_DUST_CRYSTAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.WOOD_PHASE_DUST_CRYSTAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.METAL_COIN,Models.GENERATED);
        itemModelGenerator.register(ModItems.ELASTIC_ALLOY,Models.GENERATED);
        itemModelGenerator.register(ModItems.TUNGSTEN_DENSE_ALLOY,Models.GENERATED);
        itemModelGenerator.register(ModItems.SPRING,Models.GENERATED);
        itemModelGenerator.register(ModItems.DUST_OF_METAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.ENERGY_CORE_MODULE,Models.GENERATED);
        itemModelGenerator.register(ModItems.ENERGY_STORAGE_BATTERY,Models.GENERATED);
        itemModelGenerator.register(ModItems.ENERGY_GATHERING_CORE,Models.GENERATED);
        itemModelGenerator.register(ModItems.SULFUR_METAL_CROWN,Models.GENERATED);
        itemModelGenerator.register(ModItems.SUNKEN_EARTH_HEAVY_METAL,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_EXCITATION_A,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_EXCITATION_B,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_EXCITATION_C,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_A,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_B,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_C,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_SUSTAINED_A,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_SUSTAINED_B,Models.GENERATED);
        itemModelGenerator.register(ModItems.POTENT_ENERGY_POTION_SUSTAINED_C,Models.GENERATED);
        itemModelGenerator.register(ModItems.SULFUR_METAL_STAR,Models.GENERATED);
    }
    private static Model registerItemBlock(Block block, TextureKey... requiredTextureKeys) {
        String name = ModelIds.getBlockModelId(block).getPath();
        return new Model(Optional.of(new Identifier(InterstellarUniverseCraft.MOD_ID,name)),Optional.empty(), requiredTextureKeys);
    }
}
