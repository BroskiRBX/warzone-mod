package com.warzone.mod.item;

import com.warzone.mod.entity.projectile.RocketEntity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Fires a RocketEntity that detonates on impact. The blast radius comes from
 * config (rpgBlastRadius, default 5) and terrain damage respects the
 * mobGriefing gamerule via ExplosionSourceType.MOB inside RocketEntity.
 */
public class RpgLauncherItem extends Item {
    private static final float ROCKET_SPEED = 1.8f;
    private static final int COOLDOWN_TICKS = 40; // 2 seconds between rockets

    public RpgLauncherItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (!world.isClient()) {
            RocketEntity rocket = new RocketEntity(world, player);
            rocket.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, ROCKET_SPEED, 0.5f);
            world.spawnEntity(rocket);
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.0f, 0.6f);
        player.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        return TypedActionResult.success(stack, world.isClient());
    }
}
