package name.interstellar_universe_craft.block;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

import java.util.Map;

public class ModBlocks {


    //这里注册方块
    //钨
    public static final Block TUNGSTEN_BLOCK = registerBlock("tungsten_block",
            new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK)));
    public static final Block TUNGSTEN_ORE = registerBlock("tungsten_ore",
            new ExperienceDroppingBlock(UniformIntProvider.create(3,5), FabricBlockSettings.copyOf(Blocks.IRON_ORE).sounds(BlockSoundGroup.STONE).strength(30.0f,1000.0f).requiresTool()));
    public static final Block DEEPSLATE_TUNGSTEN_ORE = registerBlock("deepslate_tungsten_ore",
            new ExperienceDroppingBlock(UniformIntProvider.create(3,5), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_IRON_ORE).sounds(BlockSoundGroup.STONE).strength(32.0f,1000.0f).requiresTool()));
    //铝
    public static final Block ALUMINIUM_BLOCK = registerBlock("aluminium_block",
            new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).sounds(BlockSoundGroup.METAL).strength(11.0f,1000.0f).requiresTool()));
    public static final Block ALUMINIUM_ORE = registerBlock("aluminium_ore",
            new ExperienceDroppingBlock(UniformIntProvider.create(2,4), FabricBlockSettings.copyOf(Blocks.IRON_ORE).sounds(BlockSoundGroup.STONE).strength(8.0f,1000.0f).requiresTool()));
    public static final Block DEEPSLATE_ALUMINIUM_ORE = registerBlock("deepslate_aluminium_ore",
            new ExperienceDroppingBlock(UniformIntProvider.create(2,4), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_IRON_ORE).sounds(BlockSoundGroup.STONE).strength(10.0f,1000.0f).requiresTool()));
    //其他
    public static final Block LAMP = registerBlock("lamp",
            new Block(FabricBlockSettings.copyOf(Blocks.GLASS).sounds(BlockSoundGroup.GLASS).ticksRandomly().strength(0.3f, 0.3f).sounds(BlockSoundGroup.GLASS).nonOpaque().requiresTool().luminance(state -> 15)));
    //gui（带方块实体的能量方块：右键打开独立 GUI）
    public static final Block STAR_STORAGE_TABLE = registerBlock("star_storage_table",
            new StarStorageTableBlock(FabricBlockSettings.copyOf(Blocks.STONE).sounds(BlockSoundGroup.STONE)));
    public static final Block STAR_GAZING_TABLE = registerBlock("star_gazing_table",
            new StarGazingTableBlock(FabricBlockSettings.copyOf(Blocks.STONE).sounds(BlockSoundGroup.STONE)));
    //卷轴修补台与能量管道
    public static final Block SCROLL_REPAIR_TABLE = registerBlock("scroll_repair_table",
            new ScrollRepairTableBlock(FabricBlockSettings.copyOf(Blocks.STONE).sounds(BlockSoundGroup.WOOD).strength(3.5f)));
    //集成锻造台（独立 GUI，右键打开）
    public static final Block INTEGRATION_FORGE_TABLE = registerBlock("integration_forge_table",
            new IntegrationForgeTableBlock(FabricBlockSettings.copyOf(Blocks.STONE).sounds(BlockSoundGroup.METAL).strength(3.5f)));
    public static final Block ENERGY_PIPE = registerBlock("energy_pipe",
            new EnergyPipeBlock(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).sounds(BlockSoundGroup.METAL).strength(2.0f)));
    //仪式方块（普通 Block，无交互 / 无 GUI / 无多方块逻辑）
    public static final Block RITUAL_PEDESTAL = registerBlock("ritual_pedestal",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE)));
    private static final Map<Direction, VoxelShape> PRISM_SHAPES = Map.of(
            Direction.NORTH, Block.createCuboidShape(4, 0, 5, 11, 16, 12),
            Direction.EAST, Block.createCuboidShape(4, 0, 4, 11, 16, 11),
            Direction.SOUTH, Block.createCuboidShape(5, 0, 4, 12, 16, 11),
            Direction.WEST, Block.createCuboidShape(5, 0, 5, 12, 16, 12));
    public static final Block PRISM = registerBlock("prism",
            new Block(FabricBlockSettings.copyOf(Blocks.STONE)) {
                @Override
                protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
                    builder.add(Properties.HORIZONTAL_FACING);
                }

                @Override
                public BlockState getPlacementState(ItemPlacementContext ctx) {
                    return this.getDefaultState()
                            .with(Properties.HORIZONTAL_FACING, ctx.getHorizontalPlayerFacing().getOpposite());
                }

                @Override
                public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
                    return PRISM_SHAPES.get(state.get(Properties.HORIZONTAL_FACING));
                }

                @Override
                public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
                    return PRISM_SHAPES.get(state.get(Properties.HORIZONTAL_FACING));
                }

                @Override
                public VoxelShape getRaycastShape(BlockState state, BlockView world, BlockPos pos) {
                    return PRISM_SHAPES.get(state.get(Properties.HORIZONTAL_FACING));
                }
            });
    public static final Block RITUAL_INPUT_TABLE = registerBlock("ritual_input_table",
            new RitualInputTableBlock(FabricBlockSettings.copyOf(Blocks.STONE)));
    //以下为配置
    private static Block registerBlock(String name,Block block){
        registerBlockItem(name,block);
        return Registry.register(Registries.BLOCK,new Identifier(InterstellarUniverseCraft.MOD_ID,name),block);
    }
    private static Item registerBlockItem(String name, Block block){
        return Registry.register(Registries.ITEM,new Identifier(InterstellarUniverseCraft.MOD_ID,name),new BlockItem(block,new FabricItemSettings()));
    }
    public static void registerModBlocks(){
        InterstellarUniverseCraft.LOGGER.info("Registering modBlocks for " + InterstellarUniverseCraft.MOD_ID);
    }
}
