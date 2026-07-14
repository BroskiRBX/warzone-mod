package com.warzone.mod.nuke;

import com.warzone.mod.WarzoneMod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Runs scheduled nuke detonations on the server tick loop.
 *
 * Why a tick handler instead of a thread or scheduler: everything that
 * touches the world MUST happen on the server thread, and END_SERVER_TICK is
 * the simplest safe place to count down and then call createExplosion.
 *
 * Pending nukes are intentionally NOT persisted: if the server stops during
 * the 5-second countdown the blast is simply lost, which is a much better
 * failure mode than a surprise explosion on next boot.
 */
public class NukeManager {
    private record PendingNuke(ServerWorld world, BlockPos pos, int[] ticksLeft) {}

    private static final List<PendingNuke> PENDING = new ArrayList<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING.isEmpty()) return;
            Iterator<PendingNuke> it = PENDING.iterator();
            while (it.hasNext()) {
                PendingNuke nuke = it.next();
                nuke.ticksLeft()[0]--;

                // Ominous ticking once per second during the countdown.
                if (nuke.ticksLeft()[0] > 0 && nuke.ticksLeft()[0] % 20 == 0) {
                    nuke.world().playSound(null, nuke.pos(),
                            SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), SoundCategory.MASTER, 3.0f, 0.5f);
                }

                if (nuke.ticksLeft()[0] <= 0) {
                    detonate(nuke.world(), nuke.pos());
                    it.remove();
                }
            }
        });
    }

    public static void schedule(ServerWorld world, BlockPos pos, int delayTicks) {
        PENDING.add(new PendingNuke(world, pos, new int[]{delayTicks}));
    }

    private static void detonate(ServerWorld world, BlockPos pos) {
        float power = (float) WarzoneMod.CONFIG.nukeDamageRadius;
        // One giant explosion (createFire = true for the scorched look).
        // MOB source type: even the nuke respects mobGriefing, so admins can
        // fully disable terrain destruction server-wide with one gamerule.
        world.createExplosion(null,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                power, true, World.ExplosionSourceType.MOB);
    }
}
