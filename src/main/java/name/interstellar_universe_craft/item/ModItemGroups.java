package name.interstellar_universe_craft.item;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.enchantment.ModEnchantments;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.MagmaBlock;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import javax.naming.NamingEnumeration;

public class ModItemGroups {
    public static final String GROUPS_TAB_ELEMENT = "itemgroup.element";
    public static final String GROUPS_TAB_INTEGRATION = "itemgroup.integration";
    public static final String GROUPS_TAB_ENCHANTMENT = "itemgroup.enchantment";
    public static final String GROUPS_TAB_MISC = "itemgroup.misc";
    public static final ItemGroup ELEMENT = Registry.register(Registries.ITEM_GROUP,
            new Identifier(InterstellarUniverseCraft.MOD_ID,"element"),
            FabricItemGroup.builder().displayName(Text.translatable(GROUPS_TAB_ELEMENT))
                    .icon(()-> new ItemStack(ModItems.ELEMENT))
                    .entries((displayContext, entries) -> {
                        entries.add(ModItems.TUNGSTEN_INGOT);
                        entries.add(ModItems.TUNGSTEN_NUGGET);
                        entries.add(ModItems.RAW_TUNGSTEN);
                        entries.add(ModBlocks.TUNGSTEN_BLOCK);
                        entries.add(ModBlocks.TUNGSTEN_ORE);
                        entries.add(ModBlocks.DEEPSLATE_TUNGSTEN_ORE);
                        entries.add(ModItems.TUNGSTEN_WIRE);

                        entries.add(ModItems.ALUMINIUM_INGOT);
                        entries.add(ModItems.ALUMINIUM_NUGGET);
                        entries.add(ModItems.RAW_ALUMINIUM);
                        entries.add(ModBlocks.ALUMINIUM_BLOCK);
                        entries.add(ModBlocks.ALUMINIUM_ORE);
                        entries.add(ModBlocks.DEEPSLATE_ALUMINIUM_ORE);

                        // 铌、硅与碳硅混合物暂不在物品栏显示（仍注册，贴图/模型保留）
                        // entries.add(ModItems.NIOBIUM_INGOT);
                        // entries.add(ModItems.NIOBIUM_NUGGET);
                        // entries.add(ModItems.RAW_NIOBIUM);
                        // entries.add(ModItems.RAW_SILICON);
                        // entries.add(ModItems.CARBON_SILICON_MIXTURE);
                    }).build());
    public static final ItemGroup INTEGRATION = Registry.register(Registries.ITEM_GROUP,
            new Identifier(InterstellarUniverseCraft.MOD_ID,"integration"),
            FabricItemGroup.builder().displayName(Text.translatable(GROUPS_TAB_INTEGRATION))
                    .icon(()-> new ItemStack(ModItems.INTEGRATION))
                    .entries((displayContext, entries) -> {
                        // 四张未完成集成卡（双子 / 天蝎 / 船底 / 巨蛇）与勾刀刃暂不在物品栏显示
                        entries.add(ModItems.INTEGRATED_CARD_CORONA_AUSTRALIS);

                        //锍镀匿葬
                        entries.add(ModItems.INTEGRATOR_SULFUR_BOW);
                    }).build());
    public static final ItemGroup ENCHANTMENT = Registry.register(Registries.ITEM_GROUP,
            new Identifier(InterstellarUniverseCraft.MOD_ID,"enchantment"),
            FabricItemGroup.builder().displayName(Text.translatable(GROUPS_TAB_ENCHANTMENT))
                    .icon(() -> EnchantedBookItem.forEnchantment(
                            new EnchantmentLevelEntry(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, 3)))
                    .entries((displayContext, entries) -> {
                        // 附魔书「星改·光束聚合」I/II/III（原版附魔书 + 存储附魔 NBT，铁砧可应用到锍曲弓）
                        entries.add(EnchantedBookItem.forEnchantment(
                                new EnchantmentLevelEntry(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, 1)));
                        entries.add(EnchantedBookItem.forEnchantment(
                                new EnchantmentLevelEntry(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, 2)));
                        entries.add(EnchantedBookItem.forEnchantment(
                                new EnchantmentLevelEntry(ModEnchantments.STAR_REFORM_BEAM_CONVERGENCE, 3)));
                        // 附魔书「星芒」系列 28 个 × I/II/III
                        for (net.minecraft.enchantment.Enchantment enchantment
                                : name.interstellar_universe_craft.enchantment.StarRadianceEnchantments.all()) {
                            for (int level = 1; level <= 3; level++) {
                                entries.add(EnchantedBookItem.forEnchantment(
                                        new EnchantmentLevelEntry(enchantment, level)));
                            }
                        }
                    }).build());
    public static final ItemGroup MISC = Registry.register(Registries.ITEM_GROUP,
            new Identifier(InterstellarUniverseCraft.MOD_ID,"misc"),
            FabricItemGroup.builder().displayName(Text.translatable(GROUPS_TAB_MISC))
                    .icon(()-> new ItemStack(ModItems.MISC))
                    .entries((displayContext, entries) -> {
                        // 元素相关 / 货币 / 星能
                        entries.add(ModItems.DUST_OF_LEAF);
                        entries.add(ModItems.DUST_OF_POISON);
                        entries.add(ModItems.DUST_OF_ICE);
                        entries.add(ModItems.DUST_OF_RAY);
                        entries.add(ModItems.DUST_OF_ELECTRICITY);
                        entries.add(ModItems.DUST_OF_STONE);
                        entries.add(ModItems.DUST_OF_FOREST);
                        entries.add(ModItems.DAZZLING_STAR);
                        entries.add(ModItems.STAR_ENERGY_JAR);

                        // 元素应用
                        entries.add(ModItems.LAMP_BULB);
                        entries.add(ModItems.MINERAL_DETECTOR);
                        entries.add(ModBlocks.STAR_GAZING_TABLE);
                        entries.add(ModBlocks.STAR_STORAGE_TABLE);
                        entries.add(ModBlocks.SCROLL_REPAIR_TABLE);
                        entries.add(ModBlocks.INTEGRATION_FORGE_TABLE);
                        entries.add(ModBlocks.ENERGY_PIPE);
                        entries.add(ModBlocks.RITUAL_PEDESTAL);
                        entries.add(ModBlocks.PRISM);
                        entries.add(ModBlocks.RITUAL_INPUT_TABLE);

                        //锍镀匿葬
                        entries.add(ModItems.SULFUR_BOW_BLUEPRINT);
                        entries.add(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT);
                        entries.add(ModItems.REPAIR_CLOTH);
                        entries.add(ModItems.REPAIR_GLUE);
                        entries.add(ModItems.REPAIR_WAX);
                        entries.add(ModItems.MANIFEST_STAR_POISON);
                        entries.add(ModItems.MANIFEST_STAR_ICE);
                        entries.add(ModItems.MANIFEST_STAR_RAY);
                        entries.add(ModItems.MANIFEST_STAR_ELECTRICITY);
                        entries.add(ModItems.MANIFEST_STAR_STONE);
                        entries.add(ModItems.MANIFEST_STAR_METAL);
                        entries.add(ModItems.MANIFEST_STAR_FOREST);
                        entries.add(ModItems.MANIFEST_STAR_LEAF);
                        entries.add(ModItems.MANIFEST_STAR_CARRIER);
                        entries.add(ModItems.STARCLUSTER_STONE);
                        entries.add(ModItems.EARTH_PHASE_DUST_CRYSTAL);
                        entries.add(ModItems.WATER_PHASE_DUST_CRYSTAL);
                        entries.add(ModItems.FIRE_PHASE_DUST_CRYSTAL);
                        entries.add(ModItems.WOOD_PHASE_DUST_CRYSTAL);
                        entries.add(ModItems.METAL_COIN);
                        entries.add(ModItems.ELASTIC_ALLOY);
                        entries.add(ModItems.TUNGSTEN_DENSE_ALLOY);
                        entries.add(ModItems.SPRING);
                        entries.add(ModItems.DUST_OF_METAL);
                        entries.add(ModItems.ENERGY_CORE_MODULE);
                        entries.add(ModItems.ENERGY_STORAGE_BATTERY);
                        entries.add(ModItems.ENERGY_GATHERING_CORE);
                        // 锍金之冕：残缺 / 普通 / 传奇三种品质（创造模式直接展示）
                        for (SulfurMetalCrownItem.Quality quality : SulfurMetalCrownItem.Quality.values()) {
                            entries.add(SulfurMetalCrownItem.createStack(quality,
                                    net.minecraft.util.math.random.Random.create(1000L + quality.id())));
                        }
                        entries.add(ModItems.SUNKEN_EARTH_HEAVY_METAL);
                        entries.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_A);
                        entries.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_B);
                        entries.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_C);
                        entries.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_A);
                        entries.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_B);
                        entries.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_C);
                        entries.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_A);
                        entries.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_B);
                        entries.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_C);
                        entries.add(ModItems.SULFUR_METAL_STAR);
                    }).build());


    public static void registerModItemGroup(){
        InterstellarUniverseCraft.LOGGER.debug("Registering mod item group for" + InterstellarUniverseCraft.MOD_ID);
    }
}
