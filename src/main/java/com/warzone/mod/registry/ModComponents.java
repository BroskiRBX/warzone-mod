package com.warzone.mod.registry;

import com.mojang.serialization.Codec;
import com.warzone.mod.WarzoneMod;

import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * 1.20.5+ replaced ItemStack NBT with data components, so the assault
 * rifle's magazine count lives in a custom Integer component instead of NBT.
 * Codec handles disk/JSON serialization, PacketCodec handles network sync.
 */
public class ModComponents {
    public static final ComponentType<Integer> AMMO = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            WarzoneMod.id("ammo"),
            ComponentType.<Integer>builder()
                    .codec(Codec.INT)
                    .packetCodec(PacketCodecs.VAR_INT)
                    .build());

    public static void register() {
        // Static init above does the work; this exists to force class load
        // at a predictable point during mod initialization.
    }
}
