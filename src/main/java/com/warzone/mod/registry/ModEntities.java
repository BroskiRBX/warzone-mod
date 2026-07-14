package com.warzone.mod.registry;

import com.warzone.mod.WarzoneMod;
import com.warzone.mod.entity.mob.ArmsDealerEntity;
import com.warzone.mod.entity.mob.HeavyGunnerEntity;
import com.warzone.mod.entity.mob.SniperMobEntity;
import com.warzone.mod.entity.mob.SoldierEntity;
import com.warzone.mod.entity.projectile.BulletEntity;
import com.warzone.mod.entity.projectile.GrenadeEntity;
import com.warzone.mod.entity.projectile.RocketEntity;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;

public class ModEntities {
    // NOTE: in 1.21.1 EntityType.Builder#build() takes no arguments.
    // (1.21.2+ changed this to take a RegistryKey; adjust if you ever port.)

    public static final EntityType<BulletEntity> BULLET = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("bullet"),
            EntityType.Builder.<BulletEntity>create(BulletEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .maxTrackingRange(64).trackingTickInterval(2) // fast projectile: sync often
                    .build());

    public static final EntityType<RocketEntity> ROCKET = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("rocket"),
            EntityType.Builder.<RocketEntity>create(RocketEntity::new, SpawnGroup.MISC)
                    .dimensions(0.35f, 0.35f)
                    .maxTrackingRange(64).trackingTickInterval(2)
                    .build());

    public static final EntityType<GrenadeEntity> GRENADE = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("grenade"),
            EntityType.Builder.<GrenadeEntity>create(GrenadeEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25f, 0.25f)
                    .maxTrackingRange(64).trackingTickInterval(4)
                    .build());

    public static final EntityType<SoldierEntity> SOLDIER = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("soldier"),
            EntityType.Builder.create(SoldierEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .build());

    public static final EntityType<HeavyGunnerEntity> HEAVY_GUNNER = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("heavy_gunner"),
            EntityType.Builder.create(HeavyGunnerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.7f, 1.99f)
                    .build());

    public static final EntityType<SniperMobEntity> SNIPER = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("sniper"),
            EntityType.Builder.create(SniperMobEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 1.95f)
                    .build());

    public static final EntityType<ArmsDealerEntity> ARMS_DEALER = Registry.register(
            Registries.ENTITY_TYPE, WarzoneMod.id("arms_dealer"),
            EntityType.Builder.create(ArmsDealerEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.95f)
                    .build());

    public static void register() {
        // Attributes must be registered for every living entity type or the
        // game crashes the moment one spawns.
        FabricDefaultAttributeRegistry.register(SOLDIER, SoldierEntity.createSoldierAttributes());
        FabricDefaultAttributeRegistry.register(HEAVY_GUNNER, HeavyGunnerEntity.createHeavyGunnerAttributes());
        FabricDefaultAttributeRegistry.register(SNIPER, SniperMobEntity.createSniperAttributes());
        FabricDefaultAttributeRegistry.register(ARMS_DEALER, ArmsDealerEntity.createArmsDealerAttributes());

        // Standard hostile spawn rules: on solid ground, only in darkness.
        SpawnRestriction.register(SOLDIER, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        SpawnRestriction.register(HEAVY_GUNNER, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        SpawnRestriction.register(SNIPER, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark);
        SpawnRestriction.register(ARMS_DEALER, SpawnLocationTypes.ON_GROUND,
                Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MobEntity::canMobSpawn);

        // Natural spawning across the Overworld. Soldier weight comes from
        // the config; the specialists are rarer fixed weights.
        int soldierWeight = WarzoneMod.CONFIG.soldierSpawnWeight;
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER, SOLDIER, soldierWeight, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER, HEAVY_GUNNER, Math.max(1, soldierWeight / 4), 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(),
                SpawnGroup.MONSTER, SNIPER, Math.max(1, soldierWeight / 3), 1, 2);
        // Arms Dealer intentionally has no natural biome spawn: it spawns via
        // the "spawn_overrides" block in the military_base structure JSON.
    }
}
