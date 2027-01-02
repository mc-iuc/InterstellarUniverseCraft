package name.interstellar_universe_craft;

//import name.interstellar_universe_craft.recipe.ModRecipes;
import name.interstellar_universe_craft.block.ModBlocks;
import name.interstellar_universe_craft.block.entity.ModBlockEntities;
import name.interstellar_universe_craft.effect.ModEffects;
import name.interstellar_universe_craft.element.ElementPanelNetworking;
import name.interstellar_universe_craft.enchantment.ModEnchantments;
import name.interstellar_universe_craft.entity.ModEntities;
import name.interstellar_universe_craft.integration.IntegrationNetworking;
import name.interstellar_universe_craft.integration.ModIntegrators;
import name.interstellar_universe_craft.item.ModItemGroups;
import name.interstellar_universe_craft.item.ModItems;
import name.interstellar_universe_craft.particle.ModParticles;
import name.interstellar_universe_craft.screen.ModScreenHandlers;
import name.interstellar_universe_craft.villager.ModVillagers;
import name.interstellar_universe_craft.worldgen.ModWorldGen;
import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InterstellarUniverseCraft implements ModInitializer {
	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final String MOD_ID = "interstellar-universe-craft";
    public static final Logger LOGGER = LoggerFactory.getLogger("interstellar-universe-craft");

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Hoshino Is The Best!");
		ModItemGroups.registerModItemGroup();
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModBlockEntities.registerBlockEntities();
		ModScreenHandlers.registerScreenHandlers();
		ModVillagers.registerVillagers();
		ModVillagers.registerTrades();
		ModWorldGen.registerWorldGen();
		ModEffects.registerEffects();
		ModEnchantments.registerEnchantments();
		ModParticles.registerParticles();
		ModEntities.registerModEntities();
		ModIntegrators.registerIntegrators();
		IntegrationNetworking.registerServerReceiver();
		ElementPanelNetworking.registerServerReceiver();
		//ModRecipes.registerRecipes();
	}
}