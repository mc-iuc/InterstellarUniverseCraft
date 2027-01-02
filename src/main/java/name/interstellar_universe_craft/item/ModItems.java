package name.interstellar_universe_craft.item;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import name.interstellar_universe_craft.effect.ModEffects;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    //这里注册物品
    //钨
    // 钨锭
    public static final Item TUNGSTEN_INGOT = registerItem("tungsten_ingot",
            new Item(new FabricItemSettings()));
    // 粗钨
    public static final Item RAW_TUNGSTEN = registerItem("raw_tungsten",
            new Item(new FabricItemSettings()));
    // 钨粒
    public static final Item TUNGSTEN_NUGGET = registerItem("tungsten_nugget",
            new Item(new FabricItemSettings()));
    // 钨丝
    public static final Item TUNGSTEN_WIRE = registerItem("tungsten_wire",
            new Item(new FabricItemSettings()));
    //硅
    // 粗硅
    public static final Item RAW_SILICON = registerItem("raw_silicon",
            new Item(new FabricItemSettings()));
    // 碳硅混合物
    public static final Item CARBON_SILICON_MIXTURE = registerItem("carbon_silicon_mixture",
            new Item(new FabricItemSettings()));
    //铝
    // 铝锭
    public static final Item ALUMINIUM_INGOT = registerItem("aluminium_ingot",
            new Item(new FabricItemSettings()));
    // 粗铝
    public static final Item RAW_ALUMINIUM = registerItem("raw_aluminium",
            new Item(new FabricItemSettings()));
    // 铝粒
    public static final Item ALUMINIUM_NUGGET = registerItem("aluminium_nugget",
            new Item(new FabricItemSettings ()));
    //铌
    // 铌锭
    public static final Item NIOBIUM_INGOT = registerItem("niobium_ingot",
            new Item(new FabricItemSettings()));
    // 粗铌
    public static final Item RAW_NIOBIUM = registerItem("raw_niobium",
            new Item(new FabricItemSettings()));
    // 铌粒
    public static final Item NIOBIUM_NUGGET = registerItem("niobium_nugget",
            new Item(new FabricItemSettings()));
    //元素应用
    // 灯泡
    public static final Item LAMP_BULB = registerItem("lamp_bulb",
            new Item(new FabricItemSettings()));
    // 矿物探测器
    public static final Item MINERAL_DETECTOR = registerItem("mineral_detector",
            new Item(new FabricItemSettings().maxDamage(200)));

    //元素相关
    // 叶之粉尘
    public static final Item DUST_OF_LEAF = registerItem("dust_of_leaf",
            new Item(new FabricItemSettings().maxCount(16)));
    // 毒之粉尘
    public static final Item DUST_OF_POISON = registerItem("dust_of_poison",
            new Item(new FabricItemSettings().maxCount(16)));
    // 冰之粉尘
    public static final Item DUST_OF_ICE = registerItem("dust_of_ice",
            new Item(new FabricItemSettings().maxCount(16)));
    // 光之粉尘
    public static final Item DUST_OF_RAY = registerItem("dust_of_ray",
            new Item(new FabricItemSettings().maxCount(16)));
    // 电之粉尘
    public static final Item DUST_OF_ELECTRICITY = registerItem("dust_of_electricity",
            new Item(new FabricItemSettings().maxCount(16)));
    // 石之粉尘
    public static final Item DUST_OF_STONE = registerItem("dust_of_stone",
            new Item(new FabricItemSettings().maxCount(16)));
    // 林之粉尘
    public static final Item DUST_OF_FOREST = registerItem("dust_of_forest",
            new Item(new FabricItemSettings().maxCount(16)));

    //货币
    // 玄星
    public static final Item DAZZLING_STAR = registerItem("dazzling_star",
            new Item(new FabricItemSettings()));

    //星能
    // 罐装星能
    public static final Item STAR_ENERGY_JAR = registerItem("star_energy_jar",
            new Item(new FabricItemSettings().maxCount(1)));

    //集成卡（IntegrationCardItem：可装备到集成卡槽，死亡保留）
    // 集成卡-双子
    public static final Item INTEGRATED_CARD_GEMINI = registerItem("integrated_card_gemini",
            new IntegrationCardItem(new FabricItemSettings().maxCount(1)));
    // 集成卡-天蝎
    public static final Item INTEGRATED_CARD_SCORPIO = registerItem("integrated_card_scorpio",
            new IntegrationCardItem(new FabricItemSettings().maxCount(1)));
    // 集成卡-船底
    public static final Item INTEGRATED_CARD_SERPENT = registerItem("integrated_card_serpent",
            new IntegrationCardItem(new FabricItemSettings().maxCount(1)));
    // 集成卡-巨蛇
    public static final Item INTEGRATED_CARD_CARINA = registerItem("integrated_card_carina",
            new IntegrationCardItem(new FabricItemSettings().maxCount(1)));
    // 集成卡-南冕
    public static final Item INTEGRATED_CARD_CORONA_AUSTRALIS = registerItem("integrated_card_corona_australis",
            new IntegrationCardItem(new FabricItemSettings().maxCount(1)));

    //集成器
    // 勾刀刃-鲸落
    public static final Item HOOK_BLADE_WHALE_LANDING = registerItem("hook_blade_whale_landing",
            new Item(new FabricItemSettings()));

    //锍镀匿葬
    // 集成器：锍曲弓（BowItem 变种，星能驱动）
    public static final Item INTEGRATOR_SULFUR_BOW = registerItem("integrator_sulfur_bow",
            new SulfurBowItem(new FabricItemSettings().maxDamage(0).maxCount(1)));
    // 锍曲弓之方
    public static final Item SULFUR_BOW_BLUEPRINT = registerItem("sulfur_bow_blueprint",
            new Item(new FabricItemSettings().maxCount(1)));
    // 残缺的锍曲弓之方
    public static final Item DAMAGED_SULFUR_BOW_BLUEPRINT = registerItem("damaged_sulfur_bow_blueprint",
            new DamagedSulfurBowBlueprintItem(new FabricItemSettings().maxCount(1)));
    // 显星体-属性（8 种，对应 8 个细分元素）
    public static final Item MANIFEST_STAR_POISON = registerItem("manifest_star_poison",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_ICE = registerItem("manifest_star_ice",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_RAY = registerItem("manifest_star_ray",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_ELECTRICITY = registerItem("manifest_star_electricity",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_STONE = registerItem("manifest_star_stone",
            new ManifestStarItem(new FabricItemSettings()));
    // 显星体-金
    public static final Item MANIFEST_STAR_METAL = registerItem("manifest_star_metal",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_FOREST = registerItem("manifest_star_forest",
            new ManifestStarItem(new FabricItemSettings()));
    public static final Item MANIFEST_STAR_LEAF = registerItem("manifest_star_leaf",
            new ManifestStarItem(new FabricItemSettings()));
    // 显星体载体
    public static final Item MANIFEST_STAR_CARRIER = registerItem("manifest_star_carrier",
            new Item(new FabricItemSettings().maxCount(1)));
    // 聚星石
    public static final Item STARCLUSTER_STONE = registerItem("starcluster_stone",
            new Item(new FabricItemSettings()));
    // 土相粉晶
    public static final Item EARTH_PHASE_DUST_CRYSTAL = registerItem("earth_phase_dust_crystal",
            new Item(new FabricItemSettings().maxCount(16)));
    // 水相粉晶
    public static final Item WATER_PHASE_DUST_CRYSTAL = registerItem("water_phase_dust_crystal",
            new Item(new FabricItemSettings().maxCount(16)));
    // 火相粉晶
    public static final Item FIRE_PHASE_DUST_CRYSTAL = registerItem("fire_phase_dust_crystal",
            new Item(new FabricItemSettings().maxCount(16)));
    // 木相粉晶
    public static final Item WOOD_PHASE_DUST_CRYSTAL = registerItem("wood_phase_dust_crystal",
            new Item(new FabricItemSettings().maxCount(16)));
    // 金枚
    public static final Item METAL_COIN = registerItem("metal_coin",
            new Item(new FabricItemSettings()));
    // 弹性合金
    public static final Item ELASTIC_ALLOY = registerItem("elastic_alloy",
            new Item(new FabricItemSettings()));
    // 钨基致密合金
    public static final Item TUNGSTEN_DENSE_ALLOY = registerItem("tungsten_dense_alloy",
            new Item(new FabricItemSettings()));
    // 弹簧
    public static final Item SPRING = registerItem("spring",
            new Item(new FabricItemSettings()));
    // 金之粉尘（统一命名为 dust_of_metal）
    public static final Item DUST_OF_METAL = registerItem("dust_of_metal",
            new Item(new FabricItemSettings().maxCount(16)));
    // 汇能核心模块
    public static final Item ENERGY_CORE_MODULE = registerItem("energy_core_module",
            new Item(new FabricItemSettings()));
    // 储能电池
    public static final Item ENERGY_STORAGE_BATTERY = registerItem("energy_storage_battery",
            new Item(new FabricItemSettings()));
    // 聚能核心
    public static final Item ENERGY_GATHERING_CORE = registerItem("energy_gathering_core",
            new Item(new FabricItemSettings().maxCount(1)));
    // 修理用布（残缺的锍曲弓之方携带的修补材料）
    public static final Item REPAIR_CLOTH = registerItem("repair_cloth",
            new Item(new FabricItemSettings().maxCount(16)));
    // 修理用胶
    public static final Item REPAIR_GLUE = registerItem("repair_glue",
            new Item(new FabricItemSettings().maxCount(16)));
    // 修理用蜡
    public static final Item REPAIR_WAX = registerItem("repair_wax",
            new Item(new FabricItemSettings().maxCount(16)));
    // 锍金之冕（TrinketItem：可装备到冠冕槽；不可合成，产出方式待定，后续由自设计遗迹产出）
    public static final Item SULFUR_METAL_CROWN = registerItem("sulfur_metal_crown",
            new SulfurMetalCrownItem(new FabricItemSettings().maxCount(1)));
    // 沉土重金
    public static final Item SUNKEN_EARTH_HEAVY_METAL = registerItem("sunken_earth_heavy_metal",
            new Item(new FabricItemSettings()));
    // 强能药剂·兴奋型（A/B/C：I/II/III 级 [能量恢复效率暴增]，6 秒）
    public static final Item POTENT_ENERGY_POTION_EXCITATION_A = registerItem("potent_energy_potion_excitation_a",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SURGE, 0, 120));
    public static final Item POTENT_ENERGY_POTION_EXCITATION_B = registerItem("potent_energy_potion_excitation_b",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SURGE, 1, 120));
    public static final Item POTENT_ENERGY_POTION_EXCITATION_C = registerItem("potent_energy_potion_excitation_c",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SURGE, 2, 120));
    // 强能药剂·突破型（A/B/C：I/II/III 级 [能量恢复上限突破]，60 秒）
    public static final Item POTENT_ENERGY_POTION_BREAKTHROUGH_A = registerItem("potent_energy_potion_breakthrough_a",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_CAP_BREAKTHROUGH, 0, 1200));
    public static final Item POTENT_ENERGY_POTION_BREAKTHROUGH_B = registerItem("potent_energy_potion_breakthrough_b",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_CAP_BREAKTHROUGH, 1, 1200));
    public static final Item POTENT_ENERGY_POTION_BREAKTHROUGH_C = registerItem("potent_energy_potion_breakthrough_c",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_CAP_BREAKTHROUGH, 2, 1200));
    // 强能药剂·持续型（A/B/C：I/II/III 级 [能量恢复持续提升]，30/60/120 秒）
    public static final Item POTENT_ENERGY_POTION_SUSTAINED_A = registerItem("potent_energy_potion_sustained_a",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SUSTAINED, 0, 600));
    public static final Item POTENT_ENERGY_POTION_SUSTAINED_B = registerItem("potent_energy_potion_sustained_b",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SUSTAINED, 1, 1200));
    public static final Item POTENT_ENERGY_POTION_SUSTAINED_C = registerItem("potent_energy_potion_sustained_c",
            new EnergyPotionItem(new FabricItemSettings().maxCount(1), ModEffects.ENERGY_REGEN_SUSTAINED, 2, 2400));
    // 锍金之星
    public static final Item SULFUR_METAL_STAR = registerItem("sulfur_metal_star",
            new Item(new FabricItemSettings()));

    //物品栏
    // 元素
    public static final Item ELEMENT = registerItem("element",
            new Item(new FabricItemSettings()));
    // 集成
    public static final Item INTEGRATION = registerItem("integration",
            new Item(new FabricItemSettings()));
    // 杂物
    public static final Item MISC = registerItem("misc",
            new Item(new FabricItemSettings()));



    public static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM,new Identifier(InterstellarUniverseCraft.MOD_ID,name),item);
    }

    public static void registerModItems() {
        InterstellarUniverseCraft.LOGGER.debug("Registering mod items for" + InterstellarUniverseCraft.MOD_ID);
    }
}
