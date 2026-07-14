package com.warzone.mod.condition;

import com.mojang.serialization.MapCodec;
import com.warzone.mod.WarzoneMod;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.registry.RegistryWrapper;

import org.jetbrains.annotations.Nullable;

/**
 * Fabric resource condition used in the three structure_set JSONs:
 *   "fabric:load_conditions": [{ "condition": "warzone_mod:structures_enabled" }]
 *
 * When structureGenerationEnabled is false in the config, the structure sets
 * are skipped at datapack load, so the structures never place. This is the
 * clean way to toggle data-driven worldgen from a runtime config without mixins.
 */
public class StructuresEnabledCondition implements ResourceCondition {
    public static final StructuresEnabledCondition INSTANCE = new StructuresEnabledCondition();

    public static final ResourceConditionType<StructuresEnabledCondition> TYPE =
            ResourceConditionType.create(WarzoneMod.id("structures_enabled"), MapCodec.unit(INSTANCE));

    @Override
    public ResourceConditionType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean test(@Nullable RegistryWrapper.WrapperLookup registryLookup) {
        return WarzoneMod.CONFIG == null || WarzoneMod.CONFIG.structureGenerationEnabled;
    }
}
