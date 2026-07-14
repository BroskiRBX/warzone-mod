package com.warzone.mod.item;

import com.warzone.mod.WarzoneMod;
import com.warzone.mod.nuke.NukeCooldownState;
import com.warzone.mod.nuke.NukeManager;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Rare endgame item. Activation flow:
 *  1. Check the per-player 10 minute cooldown. Cooldowns are stored in a
 *     PersistentState keyed by player UUID, so they survive relogs AND
 *     server restarts (a plain in-memory map or the vanilla item cooldown
 *     manager would reset on restart).
 *  2. Broadcast a red warning to every player on the server.
 *  3. Hand the detonation to NukeManager, which counts down on server ticks
 *     and fires the blast at the activation position (not the player's
 *     current position, so you can activate and run).
 */
public class TacticalNukeItem extends Item {
    private static final long COOLDOWN_TICKS = 20L * 60L * 10L; // 10 minutes

    public TacticalNukeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world.isClient() || !(world instanceof ServerWorld serverWorld)) {
            return TypedActionResult.success(stack, world.isClient());
        }

        NukeCooldownState state = NukeCooldownState.get(serverWorld);
        long now = serverWorld.getTime();
        long readyAt = state.getReadyTime(player.getUuid());

        if (now < readyAt) {
            long secondsLeft = (readyAt - now) / 20L;
            player.sendMessage(Text.literal("Tactical Nuke on cooldown: " + secondsLeft + "s remaining")
                    .formatted(Formatting.YELLOW), true);
            return TypedActionResult.fail(stack);
        }

        // Arm it.
        state.setReadyTime(player.getUuid(), now + COOLDOWN_TICKS);

        int countdown = WarzoneMod.CONFIG.nukeCountdownSeconds;
        serverWorld.getServer().getPlayerManager().broadcast(
                Text.literal("[WARZONE] " + player.getName().getString()
                                + " has activated a TACTICAL NUKE! Detonation in " + countdown + " seconds!")
                        .formatted(Formatting.RED, Formatting.BOLD),
                false);

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 2.0f, 0.5f);

        NukeManager.schedule(serverWorld, player.getBlockPos(), countdown * 20);

        if (!player.isCreative()) {
            stack.decrement(1);
        }
        return TypedActionResult.success(stack, false);
    }
}
