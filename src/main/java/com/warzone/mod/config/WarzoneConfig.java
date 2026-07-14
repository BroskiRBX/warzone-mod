package com.warzone.mod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.warzone.mod.WarzoneMod;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple Gson-backed config stored at config/warzone_mod.json.
 * Missing file: defaults are written out. Missing keys in an existing
 * file: Gson leaves the field at its default, so upgrades are painless.
 */
public class WarzoneConfig {
    public double nukeDamageRadius = 30.0;
    public int nukeCountdownSeconds = 5;
    public int soldierSpawnWeight = 20;
    public boolean structureGenerationEnabled = true;

    // Extra knob mentioned in the RPG spec: blast radius, default 5 blocks.
    public double rpgBlastRadius = 5.0;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static WarzoneConfig load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("warzone_mod.json");
        WarzoneConfig config = new WarzoneConfig();
        try {
            if (Files.exists(path)) {
                config = GSON.fromJson(Files.readString(path), WarzoneConfig.class);
                if (config == null) config = new WarzoneConfig();
            }
            // Always rewrite so newly added keys show up for the user.
            Files.writeString(path, GSON.toJson(config));
        } catch (IOException e) {
            WarzoneMod.LOGGER.error("Failed to read/write warzone_mod.json, using defaults", e);
        }
        return config;
    }
}
