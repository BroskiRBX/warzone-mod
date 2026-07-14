package com.warzone.mod.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Hitscan sniper rifle: 14 damage, instant hit, 100 block range.
 *
 * Hitscan was chosen over a fast projectile on purpose. At sniper-relevant
 * speeds a projectile can tunnel through thin hitboxes between ticks; a
 * single raycast on the use tick is both cheaper and always accurate.
 *
 * Implementation detail: two raycasts are needed. First a block raycast
 * finds where the world stops the shot, then an entity raycast runs only up
 * to that point so you cannot shoot mobs through walls.
 */
public class SniperRifleItem extends Item {
    private static final float DAMAGE = 14.0f;
    private static final double RANGE = 100.0;
    private static final int COOLDOWN_TICKS = 30; // slow fire rate: 1.5s between shots

    public SniperRifleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (!world.isClient()) {
            Vec3d start = player.getCameraPosVec(1.0f);
            Vec3d direction = player.getRotationVec(1.0f);
            Vec3d end = start.add(direction.multiply(RANGE));

            // 1) Where does the world geometry stop the bullet?
            BlockHitResult blockHit = world.raycast(new RaycastContext(
                    start, end,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    player));
            Vec3d effectiveEnd = blockHit.getPos();

            // 2) Any entity along the line before that block?
            Box searchBox = player.getBoundingBox()
                    .stretch(direction.multiply(RANGE)).expand(1.0);
            EntityHitResult entityHit = ProjectileUtil.raycast(player, start, effectiveEnd,
                    searchBox,
                    e -> e.isAlive() && !e.isSpectator() && e != player && e.canHit(),
                    RANGE * RANGE);

            if (entityHit != null) {
                Entity target = entityHit.getEntity();
                target.damage(player.getDamageSources().playerAttack(player), DAMAGE);
                if (target instanceof LivingEntity living) {
                    // Extra knockback sells the heavy round.
                    living.takeKnockback(0.6, -direction.x, -direction.z);
                }
                effectiveEnd = entityHit.getPos();
            }

            // Tracer particles along the shot line for visual feedback.
            if (world instanceof ServerWorld serverWorld) {
                double distance = start.distanceTo(effectiveEnd);
                for (double d = 1.0; d < distance; d += 2.0) {
                    Vec3d p = start.add(direction.multiply(d));
                    serverWorld.spawnParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
            }
        }

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.3f, 2.0f);
        player.getItemCooldownManager().set(this, COOLDOWN_TICKS);
        return TypedActionResult.success(stack, world.isClient());
    }
}
