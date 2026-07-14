package com.warzone.mod.item;

import com.warzone.mod.entity.projectile.GrenadeEntity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Throwable grenade. The fuse, arc, and area damage all live in
 * GrenadeEntity; this item just consumes one from the stack and lobs it.
 */
public class FragGrenadeItem extends Item {
    private static final float THROW_SPEED = 1.1f;
    private static final int COOLDOWN_TICKS = 20;

    public FragGrenadeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS, 0.8f, 0.7f);

        if (!world.isClient()) {
            GrenadeEntity grenade = new GrenadeEntity(world, player);
            grenade.setItem(stack);
            // Slight upward pitch bias so throws arc naturally with gravity.
            grenade.setVelocity(player, player.getPitch() - 5.0f, player.getYaw(), 0.0f, THROW_SPEED, 1.0f);
            world.spawnEntity(grenade);
        }

        if (!player.isCreative()) {
            stack.decrement(1);
        }
        player.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        return TypedActionResult.success(stack, world.isClient());
    }
}
