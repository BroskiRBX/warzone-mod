package com.warzone.mod.registry;

import com.warzone.mod.WarzoneMod;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public class ModItemGroups {
    public static final ItemGroup WARZONE = Registry.register(
            Registries.ITEM_GROUP,
            WarzoneMod.id("warzone"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModItems.ASSAULT_RIFLE))
                    .displayName(Text.translatable("itemGroup.warzone_mod.warzone"))
                    .entries((context, entries) -> {
                        entries.add(ModItems.ASSAULT_RIFLE);
                        entries.add(ModItems.SNIPER_RIFLE);
                        entries.add(ModItems.RPG_LAUNCHER);
                        entries.add(ModItems.FRAG_GRENADE);
                        entries.add(ModItems.TACTICAL_KNIFE);
                        entries.add(ModItems.TACTICAL_NUKE);
                        entries.add(ModItems.RIFLE_AMMO);
                        entries.add(ModItems.WAR_BOND);
                        entries.add(ModItems.SOLDIER_SPAWN_EGG);
                        entries.add(ModItems.HEAVY_GUNNER_SPAWN_EGG);
                        entries.add(ModItems.SNIPER_SPAWN_EGG);
                        entries.add(ModItems.ARMS_DEALER_SPAWN_EGG);
                    })
                    .build());

    public static void register() {
        // Static init above registers the tab.
    }
}
