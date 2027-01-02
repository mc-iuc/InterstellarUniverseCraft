package name.interstellar_universe_craft.screen;

import name.interstellar_universe_craft.InterstellarUniverseCraft;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreenHandlers {
    public static final ScreenHandlerType<StarGazingTableScreenHandler> STAR_GAZING_TABLE = Registry.register(
            Registries.SCREEN_HANDLER,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "star_gazing_table"),
            new ExtendedScreenHandlerType<>(StarGazingTableScreenHandler::new));

    public static final ScreenHandlerType<StarStorageTableScreenHandler> STAR_STORAGE_TABLE = Registry.register(
            Registries.SCREEN_HANDLER,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "star_storage_table"),
            new ExtendedScreenHandlerType<>(StarStorageTableScreenHandler::new));

    public static final ScreenHandlerType<ScrollRepairTableScreenHandler> SCROLL_REPAIR_TABLE = Registry.register(
            Registries.SCREEN_HANDLER,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "scroll_repair_table"),
            new ExtendedScreenHandlerType<>(ScrollRepairTableScreenHandler::new));

    public static final ScreenHandlerType<IntegrationForgeTableScreenHandler> INTEGRATION_FORGE_TABLE = Registry.register(
            Registries.SCREEN_HANDLER,
            new Identifier(InterstellarUniverseCraft.MOD_ID, "integration_forge_table"),
            new ExtendedScreenHandlerType<>(IntegrationForgeTableScreenHandler::new));

    public static void registerScreenHandlers() {
        InterstellarUniverseCraft.LOGGER.info("Registering screen handlers for " + InterstellarUniverseCraft.MOD_ID);
    }
}
