package com.warzone.mod.registry;

import com.warzone.mod.WarzoneMod;
import com.warzone.mod.item.AssaultRifleItem;
import com.warzone.mod.item.FragGrenadeItem;
import com.warzone.mod.item.RpgLauncherItem;
import com.warzone.mod.item.SniperRifleItem;
import com.warzone.mod.item.TacticalNukeItem;

import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Rarity;

public class ModItems {
    // ---- ammo / currency ----
    public static final Item RIFLE_AMMO = register("rifle_ammo",
            new Item(new Item.Settings().maxCount(64)));
    public static final Item WAR_BOND = register("war_bond",
            new Item(new Item.Settings().maxCount(64)));

    // ---- weapons ----
    public static final Item ASSAULT_RIFLE = register("assault_rifle",
            new AssaultRifleItem(new Item.Settings().maxCount(1)
                    // New rifles ship with a full 20-round magazine.
                    .component(ModComponents.AMMO, AssaultRifleItem.MAGAZINE_SIZE)));

    public static final Item SNIPER_RIFLE = register("sniper_rifle",
            new SniperRifleItem(new Item.Settings().maxCount(1)));

    public static final Item RPG_LAUNCHER = register("rpg_launcher",
            new RpgLauncherItem(new Item.Settings().maxCount(1)));

    public static final Item FRAG_GRENADE = register("frag_grenade",
            new FragGrenadeItem(new Item.Settings().maxCount(16)));

    // Tactical Knife: plain SwordItem. createAttributeModifiers computes the
    // final attack damage as (material base + bonus + 1). Iron base is 2, so a
    // bonus of 3 lands at 6 total damage. Attack speed -1.0 is much faster
    // than a sword's -2.4.
    public static final Item TACTICAL_KNIFE = register("tactical_knife",
            new SwordItem(ToolMaterials.IRON, new Item.Settings()
                    .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 3, -1.0f))));

    public static final Item TACTICAL_NUKE = register("tactical_nuke",
            new TacticalNukeItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));

    // ---- spawn eggs (handy for testing; also fit the creative tab) ----
    public static final Item SOLDIER_SPAWN_EGG = register("soldier_spawn_egg",
            new SpawnEggItem(ModEntities.SOLDIER, 0x4B5320, 0x2F3317, new Item.Settings()));
    public static final Item HEAVY_GUNNER_SPAWN_EGG = register("heavy_gunner_spawn_egg",
            new SpawnEggItem(ModEntities.HEAVY_GUNNER, 0x3B3B3B, 0x8B0000, new Item.Settings()));
    public static final Item SNIPER_SPAWN_EGG = register("sniper_spawn_egg",
            new SpawnEggItem(ModEntities.SNIPER, 0x556B2F, 0xC0C0C0, new Item.Settings()));
    public static final Item ARMS_DEALER_SPAWN_EGG = register("arms_dealer_spawn_egg",
            new SpawnEggItem(ModEntities.ARMS_DEALER, 0x6B4423, 0x00A36C, new Item.Settings()));

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, WarzoneMod.id(name), item);
    }

    public static void register() {
        // Forces static init; must run AFTER ModEntities.register() because
        // the spawn eggs reference entity type statics.
    }
}
