package com.warzone.mod.entity.projectile;

import com.warzone.mod.registry.ModEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * Shared bullet projectile for the Assault Rifle, hostile Soldiers, and the
 * Sniper mob. Extends ThrownItemEntity (snowball-style) because it gives us
 * free position sync, owner tracking, and a renderable ItemStack, while
 * letting us override the hit behavior.
 *
 * Design choices:
 *  - No gravity: bullets fly flat, which reads as "gun" instead of "snowball".
 *  - Damage is a field so different shooters can tune it (rifle 4, sniper mob 10).
 *  - Bullets despawn after ~5 seconds so misses do not linger in the world.
 */
public class BulletEntity extends ThrownItemEntity {
    private float damage = 4.0f;

    public BulletEntity(EntityType<? extends BulletEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public BulletEntity(World world, LivingEntity owner) {
        super(ModEntities.BULLET, owner, world);
        this.setNoGravity(true);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        // Rendered stack. Iron nugget reads as a small metal slug and means
        // no extra texture work is needed for the projectile itself.
        return Items.IRON_NUGGET;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            // Faint smoke trail so shots are readable in a firefight.
            this.getWorld().addParticle(ParticleTypes.SMOKE,
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        } else if (this.age > 100) {
            this.discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        // "thrown" damage type attributes the kill to the owner, so player
        // kills count for stats/loot and mob kills anger correctly.
        hitResult.getEntity().damage(
                this.getDamageSources().thrown(this, this.getOwner()), this.damage);
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient()) {
            this.discard(); // stop on any block or entity hit
        }
    }
}
