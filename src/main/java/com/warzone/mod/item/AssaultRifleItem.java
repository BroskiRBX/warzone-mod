package com.warzone.mod.item;

import com.warzone.mod.entity.projectile.BulletEntity;
import com.warzone.mod.registry.ModComponents;
import com.warzone.mod.registry.ModItems;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Rapid-fire rifle backed by a 20-round magazine stored in a data component
 * (ModComponents.AMMO) on the ItemStack itself, so every individual rifle
 * tracks its own ammo and it persists through saves and item frames.
 *
 * Controls:
 *  - Right click: fire one bullet (4 damage). 2-tick cooldown = ~10 rounds/sec
 *    when spam clicking, which feels "automatic" without needing a held-use loop.
 *  - Sneak + right click (or firing on empty): reload from Rifle Ammo items
 *    in the inventory, with a 1.5s cooldown to sell the reload animation feel.
 */
public class AssaultRifleItem extends Item {
    public static final int MAGAZINE_SIZE = 20;
    private static final float BULLET_DAMAGE = 4.0f;
    private static final float BULLET_SPEED = 3.0f;
    private static final int FIRE_COOLDOWN_TICKS = 2;
    private static final int RELOAD_COOLDOWN_TICKS = 30;

    public AssaultRifleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        int ammo = stack.getOrDefault(ModComponents.AMMO, 0);

        // Sneak-use always attempts a reload.
        if (player.isSneaking()) {
            return reload(world, player, stack);
        }

        if (ammo <= 0) {
            // Auto-reload attempt on dry fire; click sound if no ammo at all.
            TypedActionResult<ItemStack> result = reload(world, player, stack);
            if (result.getResult().isAccepted()) return result;
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.PLAYERS, 0.5f, 1.5f);
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient()) {
            BulletEntity bullet = new BulletEntity(world, player);
            bullet.setDamage(BULLET_DAMAGE);
            // Small divergence (1.0) gives a light spray pattern at range.
            bullet.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, BULLET_SPEED, 1.0f);
            world.spawnEntity(bullet);

            stack.set(ModComponents.AMMO, ammo - 1);
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.6f, 1.6f);
        player.getItemCooldownManager().set(this, FIRE_COOLDOWN_TICKS);
        return TypedActionResult.success(stack, world.isClient());
    }

    private TypedActionResult<ItemStack> reload(World world, PlayerEntity player, ItemStack stack) {
        int ammo = stack.getOrDefault(ModComponents.AMMO, 0);
        int needed = MAGAZINE_SIZE - ammo;
        if (needed <= 0) return TypedActionResult.fail(stack);

        if (!world.isClient()) {
            int loaded = 0;
            // Pull rounds from Rifle Ammo stacks anywhere in the inventory.
            // Creative mode reloads for free.
            if (player.isCreative()) {
                loaded = needed;
            } else {
                for (int slot = 0; slot < player.getInventory().size() && loaded < needed; slot++) {
                    ItemStack inv = player.getInventory().getStack(slot);
                    if (inv.isOf(ModItems.RIFLE_AMMO)) {
                        int take = Math.min(inv.getCount(), needed - loaded);
                        inv.decrement(take);
                        loaded += take;
                    }
                }
            }
            if (loaded <= 0) return TypedActionResult.fail(stack);

            stack.set(ModComponents.AMMO, ammo + loaded);
            world.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_CROSSBOW_LOADING_END.value(), SoundCategory.PLAYERS, 1.0f, 1.0f);
        }

        player.getItemCooldownManager().set(this, RELOAD_COOLDOWN_TICKS);
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        int ammo = stack.getOrDefault(ModComponents.AMMO, 0);
        tooltip.add(Text.literal("Ammo: " + ammo + " / " + MAGAZINE_SIZE));
        tooltip.add(Text.literal("Sneak + right click to reload"));
        super.appendTooltip(stack, context, tooltip, type);
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        return false;
    }
}
