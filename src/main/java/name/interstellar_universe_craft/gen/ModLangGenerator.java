package name.interstellar_universe_craft.gen;

import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.effect.ModEffects;
import name.interstellar_universe_craft.item.ModItemGroups;
import name.interstellar_universe_craft.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;

public class ModLangGenerator extends FabricLanguageProvider {
    public ModLangGenerator(FabricDataOutput dataOutput) {
        super(dataOutput,"en_us");
    }

    @Override
    public void generateTranslations(TranslationBuilder translationBuilder) {
        translationBuilder.add(ModItems.TUNGSTEN_INGOT,"Tungsten Ingot");
        translationBuilder.add(ModItems.TUNGSTEN_NUGGET,"Tungsten Nugget");
        translationBuilder.add(ModItems.RAW_TUNGSTEN,"Raw Tungsten");
        translationBuilder.add(ModBlocks.TUNGSTEN_BLOCK,"Tungsten Block");
        translationBuilder.add(ModBlocks.TUNGSTEN_ORE,"Tungsten Ore");
        translationBuilder.add(ModBlocks.DEEPSLATE_TUNGSTEN_ORE,"Deepslate Tungsten Ore");
        translationBuilder.add(ModItems.TUNGSTEN_WIRE,"Tungsten Wire");

        translationBuilder.add(ModItems.ALUMINIUM_INGOT,"Aluminium Ingot");
        translationBuilder.add(ModItems.ALUMINIUM_NUGGET,"Aluminium Nugget");
        translationBuilder.add(ModItems.RAW_ALUMINIUM,"Raw Aluminium");
        translationBuilder.add(ModBlocks.ALUMINIUM_BLOCK,"Aluminium Block");
        translationBuilder.add(ModBlocks.ALUMINIUM_ORE,"Aluminium Ore");
        translationBuilder.add(ModBlocks.DEEPSLATE_ALUMINIUM_ORE,"Deepslate Aluminium Ore");

        translationBuilder.add(ModItems.RAW_SILICON,"Raw Silicon");
        translationBuilder.add(ModItems.CARBON_SILICON_MIXTURE,"Carbon Silicon Mixture");

        translationBuilder.add(ModItems.NIOBIUM_INGOT,"Niobium Ingot");
        translationBuilder.add(ModItems.RAW_NIOBIUM,"Raw Niobium");
        translationBuilder.add(ModItems.NIOBIUM_NUGGET,"Niobium Nugget");

        translationBuilder.add(ModItems.LAMP_BULB,"Lamp Bulb");
        translationBuilder.add(ModItems.MINERAL_DETECTOR,"Mineral Detector");
        translationBuilder.add(ModBlocks.LAMP,"Lamp");

        translationBuilder.add(ModItems.ELEMENT,"Element");
        translationBuilder.add(ModItems.INTEGRATION,"Integration");
        translationBuilder.add(ModItems.MISC,"Miscellaneous");

        translationBuilder.add(ModItems.DUST_OF_LEAF,"Leaf Dust");
        translationBuilder.add(ModItems.DUST_OF_POISON,"Poison Dust");
        translationBuilder.add(ModItems.DUST_OF_ICE,"Ice Dust");
        translationBuilder.add(ModItems.DUST_OF_RAY,"Ray Dust");
        translationBuilder.add(ModItems.DUST_OF_ELECTRICITY,"Electricity Dust");
        translationBuilder.add(ModItems.DUST_OF_STONE,"Stone Dust");
        translationBuilder.add(ModItems.DUST_OF_FOREST,"Forest Dust");

        translationBuilder.add(ModItems.INTEGRATED_CARD_CARINA,"Integrated Card Carina");
        translationBuilder.add(ModItems.INTEGRATED_CARD_SCORPIO,"Integrated Card Scorpio");
        translationBuilder.add(ModItems.INTEGRATED_CARD_SERPENT,"Integrated Card Serpent");
        translationBuilder.add(ModItems.INTEGRATED_CARD_GEMINI,"Integrated Card Gemini");
        translationBuilder.add(ModItems.INTEGRATED_CARD_CORONA_AUSTRALIS,"Integrated Card Corona Australis");

        translationBuilder.add(ModBlocks.STAR_GAZING_TABLE,"Star Gazing Table");
        translationBuilder.add(ModBlocks.STAR_STORAGE_TABLE,"Star Storage Table");
        translationBuilder.add(ModBlocks.SCROLL_REPAIR_TABLE,"Scroll Repair Table");
        translationBuilder.add(ModBlocks.INTEGRATION_FORGE_TABLE,"Integration Forge Table");
        translationBuilder.add(ModBlocks.ENERGY_PIPE,"Energy Pipe");
        translationBuilder.add(ModBlocks.RITUAL_PEDESTAL,"Ritual Pedestal");
        translationBuilder.add(ModBlocks.PRISM,"Prism");
        translationBuilder.add(ModBlocks.RITUAL_INPUT_TABLE,"Ritual Input Table");

        translationBuilder.add("container.interstellar-universe-craft.star_gazing_table","Star Gazing Table");
        translationBuilder.add("container.interstellar-universe-craft.star_storage_table","Star Storage Table");
        translationBuilder.add("container.interstellar-universe-craft.scroll_repair_table","Scroll Repair Table");
        translationBuilder.add("container.interstellar-universe-craft.integration_forge_table","Integration Forge Table");
        translationBuilder.add("gui.interstellar-universe-craft.gazing.buffer","Starlight: %s / %s");
        translationBuilder.add("gui.interstellar-universe-craft.gazing.night","Collecting at night (1/s)");
        translationBuilder.add("gui.interstellar-universe-craft.gazing.day","Stopped during day");
        translationBuilder.add("gui.interstellar-universe-craft.storage.stored","Stored Starlight: %s / %s");
        translationBuilder.add("gui.interstellar-universe-craft.repair.progress","Repair progress: %s%%");
        translationBuilder.add("gui.interstellar-universe-craft.repair.idle","Insert a Damaged Sulfur Bow Blueprint to start");
        translationBuilder.add("gui.interstellar-universe-craft.repair.working","Repairing (20 Starlight/s)");
        translationBuilder.add("gui.interstellar-universe-craft.repair.no_energy","Not enough Starlight: connect a charged Star Storage Table or Star Gazing Table");
        translationBuilder.add("jei.interstellar-universe-craft.category.scroll_repair","Scroll Repair Table");
        translationBuilder.add("jei.interstellar-universe-craft.scroll_repair.starlight","Requires %s Starlight");
        translationBuilder.add("jei.interstellar-universe-craft.scroll_repair.time","Time: %s seconds");
        translationBuilder.add("jei.interstellar-universe-craft.category.integration_forge","Integration Forge Table");
        translationBuilder.add("jei.interstellar-universe-craft.integration_forge.starlight","Requires %s Starlight");
        translationBuilder.add("jei.interstellar-universe-craft.integration_forge.time","Time: %s seconds");
        translationBuilder.add("jei.interstellar-universe-craft.category.manifest_star_ritual","Manifest Star Ritual");
        translationBuilder.add("jei.interstellar-universe-craft.manifest_star_ritual.starlight","5 tables: %1$s Starlight each (%2$s total)");
        translationBuilder.add("jei.interstellar-universe-craft.manifest_star_ritual.probability","Probabilistic output; corner dusts weight primary");
        translationBuilder.add("jei.interstellar-universe-craft.manifest_star_ritual.note","Result: primary + 0–2 secondaries (tooltip)");
        translationBuilder.add("jei.interstellar-universe-craft.manifest_star_ritual.catalyst","Catalyst");
        translationBuilder.add("jei.interstellar-universe-craft.manifest_star_ritual.night","Night");

        translationBuilder.add(ModItems.DAZZLING_STAR,"Dazzling Star");
        translationBuilder.add(ModItems.STAR_ENERGY_JAR,"Star Energy Jar");

        translationBuilder.add(ModItems.HOOK_BLADE_WHALE_LANDING,"Hook Blade Whale Landing");

        translationBuilder.add(ModItemGroups.GROUPS_TAB_ELEMENT,"Element");
        translationBuilder.add(ModItemGroups.GROUPS_TAB_INTEGRATION,"Integration");
        translationBuilder.add(ModItemGroups.GROUPS_TAB_ENCHANTMENT,"Enchantment");
        translationBuilder.add(ModItemGroups.GROUPS_TAB_MISC,"Miscellaneous");

        translationBuilder.add("entity.minecraft.villager.star_hunter","Star Hunter");

        translationBuilder.add(ModEffects.METAL_BLASTING,"Metal Blasting");
        translationBuilder.add(ModEffects.ELEMENT_METAL,"[Element: Metal]");
        translationBuilder.add(ModEffects.SULFUR_METAL_BLASTING,"Sulfur Metal Blasting");
        translationBuilder.add(ModEffects.SULFUR_METAL_CROWN,"Sulfur Metal Crown");
        translationBuilder.add(ModEffects.ENERGY_REGEN_SURGE,"Energy Regen Surge");
        translationBuilder.add(ModEffects.ENERGY_CAP_BREAKTHROUGH,"Energy Cap Breakthrough");
        translationBuilder.add(ModEffects.ENERGY_REGEN_SUSTAINED,"Energy Regen Sustained");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_surge.1","Energy Regen Surge I");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_surge.2","Energy Regen Surge II");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_surge.3","Energy Regen Surge III");
        translationBuilder.add("effect.interstellar-universe-craft.energy_cap_breakthrough.1","Energy Cap Breakthrough I");
        translationBuilder.add("effect.interstellar-universe-craft.energy_cap_breakthrough.2","Energy Cap Breakthrough II");
        translationBuilder.add("effect.interstellar-universe-craft.energy_cap_breakthrough.3","Energy Cap Breakthrough III");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_sustained.1","Energy Regen Sustained I");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_sustained.2","Energy Regen Sustained II");
        translationBuilder.add("effect.interstellar-universe-craft.energy_regen_sustained.3","Energy Regen Sustained III");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.1","[Normal] Fire an arrow, Ste %1$s");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.hint","Hold W to view skill details");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.1","[Normal] Fire an arrow, Ste %1$s");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.2","[Skill] Charge up; fire %2$s rays within %1$ss");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.2_star_reform","[Skill] Charge up, single converged beam");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.simple.3","[Integration] Metal Blasting Domain");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.2","[Skill] Charge up; fire %2$s rays within %1$ss, hits apply [Element: Metal], Ste %3$s, Cd %4$ss");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3a","[Integration] Equip the Integration Card, then hold H to charge for %1$ss, costs %2$s Ste");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3b","  Opens a Metal Blasting Domain: radius %1$s blocks, lasts %2$ss");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3c","  Converts [Metal Blasting] into [Sulfur Metal Blasting] with Metal damage, periodically applies [Element: Metal]");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.3d","  [Skill] has no Cd inside; %1$ss cooldown after the domain ends");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.manifest_primary","Manifest Star Primary: %s");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.manifest_secondary","Manifest Star Secondary: -%s");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_reform_beam_convergence","Star Reform: Beam Convergence");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_time_reduction","Star Radiance: Time Reduction");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_all_damage","Star Radiance: Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_all_penetration","Star Radiance: Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_all_resistance","Star Radiance: Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_poison_damage","Star Radiance: ⌈Poison⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ice_damage","Star Radiance: ⌈Ice⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ray_damage","Star Radiance: ⌈Ray⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_electricity_damage","Star Radiance: ⌈Electricity⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_stone_damage","Star Radiance: ⌈Stone⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_metal_damage","Star Radiance: ⌈Metal⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_forest_damage","Star Radiance: ⌈Forest⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_leaf_damage","Star Radiance: ⌈Leaf⌋ Tempering");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_poison_penetration","Star Radiance: ⌈Poison⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ice_penetration","Star Radiance: ⌈Ice⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ray_penetration","Star Radiance: ⌈Ray⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_electricity_penetration","Star Radiance: ⌈Electricity⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_stone_penetration","Star Radiance: ⌈Stone⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_metal_penetration","Star Radiance: ⌈Metal⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_forest_penetration","Star Radiance: ⌈Forest⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_leaf_penetration","Star Radiance: ⌈Leaf⌋ Penetration");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_poison_resistance","Star Radiance: ⌈Poison⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ice_resistance","Star Radiance: ⌈Ice⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_ray_resistance","Star Radiance: ⌈Ray⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_electricity_resistance","Star Radiance: ⌈Electricity⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_stone_resistance","Star Radiance: ⌈Stone⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_metal_resistance","Star Radiance: ⌈Metal⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_forest_resistance","Star Radiance: ⌈Forest⌋ Warding");
        translationBuilder.add("enchantment.interstellar-universe-craft.star_radiance_leaf_resistance","Star Radiance: ⌈Leaf⌋ Warding");
        translationBuilder.add("tooltip.interstellar-universe-craft.integrator_sulfur_bow.2_star_reform","[Skill] Charge up, single converged beam, applies 3 [Element: Metal] stacks and triggers Metal Blasting on hit, Ste %1$s, Cd %2$ss");
        translationBuilder.add("tooltip.interstellar-universe-craft.star_reform_enchanted_book.note","Applies to [Sulfur Bow]");
        translationBuilder.add("tooltip.interstellar-universe-craft.star_radiance_enchanted_book.note","Applies to [Integrator]");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality","Quality: %s");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality.damaged","Damaged");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality.normal","Normal");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.quality.legendary","Legendary");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.slot","[Crown] Takes effect when equipped in the Crown slot");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.trigger","On hit, applies [Sulfur Metal Crown] to all other creatures within %1$s blocks for %2$ss (cooldown %3$ss)");
        translationBuilder.add("tooltip.interstellar-universe-craft.sulfur_metal_crown.debuff","[Sulfur Metal Crown]: target Metal Resistance −%s");
        translationBuilder.add("key.interstellar-universe-craft.charge_ste","Sulfur Bow Charge");
        translationBuilder.add("key.interstellar-universe-craft.integration","Integration Release");
        translationBuilder.add("key.category.interstellar-universe-craft","Interstellar Universe");
        translationBuilder.add("tooltip.interstellar-universe-craft.integration_card","Equip in the Integration Card slot, then hold the matching Integrator and press H to release Integration");
        translationBuilder.add("message.interstellar-universe-craft.integration.no_card","Requires the matching Integration Card equipped");
        translationBuilder.add("message.interstellar-universe-craft.integration.cooldown","Integration on cooldown: %s s");
        translationBuilder.add("message.interstellar-universe-craft.integration.casting","Casting");
        translationBuilder.add("message.interstellar-universe-craft.integration.placeholder","[Integration] Ultimate not implemented yet (placeholder)");
        translationBuilder.add("trinkets.slot.integration.card","Integration Card Slot");
        translationBuilder.add("trinkets.slot.crown.crown","Crown Slot");

        //锍镀匿葬
        translationBuilder.add(ModItems.INTEGRATOR_SULFUR_BOW,"Integrator: Sulfur Curved Bow");
        translationBuilder.add(ModItems.SULFUR_BOW_BLUEPRINT,"Sulfur Bow Blueprint");
        translationBuilder.add(ModItems.DAMAGED_SULFUR_BOW_BLUEPRINT,"Damaged Sulfur Bow Blueprint");
        translationBuilder.add(ModItems.REPAIR_CLOTH,"Repair Cloth");
        translationBuilder.add(ModItems.REPAIR_GLUE,"Repair Glue");
        translationBuilder.add(ModItems.REPAIR_WAX,"Repair Wax");
        translationBuilder.add("tooltip.interstellar-universe-craft.repair_material.cloth","Repair Cloth: %s");
        translationBuilder.add("tooltip.interstellar-universe-craft.repair_material.glue","Repair Glue: %s");
        translationBuilder.add("tooltip.interstellar-universe-craft.repair_material.wax","Repair Wax: %s");
        translationBuilder.add(ModItems.MANIFEST_STAR_POISON,"Manifest Star: Poison");
        translationBuilder.add(ModItems.MANIFEST_STAR_ICE,"Manifest Star: Ice");
        translationBuilder.add(ModItems.MANIFEST_STAR_RAY,"Manifest Star: Ray");
        translationBuilder.add(ModItems.MANIFEST_STAR_ELECTRICITY,"Manifest Star: Electricity");
        translationBuilder.add(ModItems.MANIFEST_STAR_STONE,"Manifest Star: Stone");
        translationBuilder.add(ModItems.MANIFEST_STAR_METAL,"Manifest Star: Metal");
        translationBuilder.add(ModItems.MANIFEST_STAR_FOREST,"Manifest Star: Forest");
        translationBuilder.add(ModItems.MANIFEST_STAR_LEAF,"Manifest Star: Leaf");
        translationBuilder.add(ModItems.MANIFEST_STAR_CARRIER,"Manifest Star Carrier");
        translationBuilder.add(ModItems.STARCLUSTER_STONE,"Starcluster Stone");
        translationBuilder.add(ModItems.EARTH_PHASE_DUST_CRYSTAL,"Earth-Phase Dust Crystal");
        translationBuilder.add(ModItems.WATER_PHASE_DUST_CRYSTAL,"Water-Phase Dust Crystal");
        translationBuilder.add(ModItems.FIRE_PHASE_DUST_CRYSTAL,"Fire-Phase Dust Crystal");
        translationBuilder.add(ModItems.WOOD_PHASE_DUST_CRYSTAL,"Wood-Phase Dust Crystal");
        translationBuilder.add(ModItems.METAL_COIN,"Metal Coin");
        translationBuilder.add(ModItems.ELASTIC_ALLOY,"Elastic Alloy");
        translationBuilder.add(ModItems.TUNGSTEN_DENSE_ALLOY,"Tungsten Dense Alloy");
        translationBuilder.add(ModItems.SPRING,"Spring");
        translationBuilder.add(ModItems.DUST_OF_METAL,"Metal Dust");
        translationBuilder.add(ModItems.ENERGY_CORE_MODULE,"Energy Convergence Core Module");
        translationBuilder.add(ModItems.ENERGY_STORAGE_BATTERY,"Energy Storage Battery");
        translationBuilder.add(ModItems.ENERGY_GATHERING_CORE,"Energy Gathering Core");
        translationBuilder.add(ModItems.SULFUR_METAL_CROWN,"Sulfur Metal Crown");
        translationBuilder.add("item.interstellar-universe-craft.sulfur_metal_crown.damaged","Damaged Sulfur Metal Crown");
        translationBuilder.add("item.interstellar-universe-craft.sulfur_metal_crown.normal","Sulfur Metal Crown");
        translationBuilder.add("item.interstellar-universe-craft.sulfur_metal_crown.legendary","Legendary Sulfur Metal Crown");
        translationBuilder.add(ModItems.SUNKEN_EARTH_HEAVY_METAL,"Sunken-Earth Heavy Metal");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_A,"Potent Energy Potion (Excitation A)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_B,"Potent Energy Potion (Excitation B)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_EXCITATION_C,"Potent Energy Potion (Excitation C)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_A,"Potent Energy Potion (Breakthrough A)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_B,"Potent Energy Potion (Breakthrough B)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_BREAKTHROUGH_C,"Potent Energy Potion (Breakthrough C)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_A,"Potent Energy Potion (Sustained A)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_B,"Potent Energy Potion (Sustained B)");
        translationBuilder.add(ModItems.POTENT_ENERGY_POTION_SUSTAINED_C,"Potent Energy Potion (Sustained C)");
        translationBuilder.add(ModItems.SULFUR_METAL_STAR,"Sulfur Metal Star");
    }
}
