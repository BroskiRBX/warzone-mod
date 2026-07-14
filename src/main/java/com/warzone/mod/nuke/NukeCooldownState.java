package com.warzone.mod.nuke;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player nuke cooldown storage. This is the "player NBT data" from the
 * spec, implemented the modern Fabric-friendly way: a PersistentState saved
 * with the overworld (data/warzone_nuke_cooldowns.dat). Writing directly to
 * PlayerEntity NBT would need a mixin; PersistentState gets identical
 * durability (survives relog AND server restart) with zero mixins.
 *
 * Stored value = world time (in ticks) at which the player may fire again.
 */
public class NukeCooldownState extends PersistentState {
    private static final String KEY = "warzone_nuke_cooldowns";

    private final Map<UUID, Long> readyTimes = new HashMap<>();

    public static final PersistentState.Type<NukeCooldownState> TYPE =
            new PersistentState.Type<>(NukeCooldownState::new, NukeCooldownState::fromNbt, null);

    public static NukeCooldownState get(ServerWorld world) {
        // Always store on the overworld so the cooldown is global across dimensions.
        return world.getServer().getOverworld()
                .getPersistentStateManager()
                .getOrCreate(TYPE, KEY);
    }

    public long getReadyTime(UUID player) {
        return this.readyTimes.getOrDefault(player, 0L);
    }

    public void setReadyTime(UUID player, long tick) {
        this.readyTimes.put(player, tick);
        this.markDirty(); // tells Minecraft this state needs re-saving
    }

    public static NukeCooldownState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NukeCooldownState state = new NukeCooldownState();
        NbtCompound map = nbt.getCompound("ReadyTimes");
        for (String key : map.getKeys()) {
            state.readyTimes.put(UUID.fromString(key), map.getLong(key));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound map = new NbtCompound();
        for (Map.Entry<UUID, Long> entry : this.readyTimes.entrySet()) {
            map.putLong(entry.getKey().toString(), entry.getValue());
        }
        nbt.put("ReadyTimes", map);
        return nbt;
    }
}
