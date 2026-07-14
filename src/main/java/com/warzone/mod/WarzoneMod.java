package com.warzone.mod;

import com.warzone.mod.condition.StructuresEnabledCondition;
import com.warzone.mod.config.WarzoneConfig;
import com.warzone.mod.nuke.NukeManager;
import com.warzone.mod.registry.ModComponents;
import com.warzone.mod.registry.ModEntities;
import com.warzone.mod.registry.ModItemGroups;
import com.warzone.mod.registry.ModItems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WarzoneMod implements ModInitializer {
    public static final String MOD_ID = "warzone_mod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Loaded once at startup from config/warzone_mod.json (see WarzoneConfig).
    public static WarzoneConfig CONFIG;

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Config must load first: entity spawn weights and the structure
        // resource condition both read from it during registration.
        CONFIG = WarzoneConfig.load();

        // Registration order matters: entities before items, because the
        // spawn egg items in ModItems reference ModEntities statics.
        ModComponents.register();
        ModEntities.register();
        ModItems.register();
        ModItemGroups.register();

        // Custom Fabric resource condition that gates the three
        // structure_set JSONs behind config.structureGenerationEnabled.
        // Must be registered before datapacks load (i.e. before world creation),
        // which is guaranteed here since mod init runs first.
        ResourceConditions.register(StructuresEnabledCondition.TYPE);

        // Server tick handler that runs pending nuke countdowns.
        NukeManager.init();

        LOGGER.info("Warzone Mod initialized. Structures enabled: {}", CONFIG.structureGenerationEnabled);
    }
}
