package com.warzone.mod.entity.projectile;

import com.warzone.mod.WarzoneMod;
import com.warzone.mod.registry.ModEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * RPG rocket. Flies flat (no gravity) with a flame trail and explodes on the
 * first thing it touches.
 *
 * Terrain destruction: we pass ExplosionSourceType.MOB to createExplosion,
 * which is exactly the category vanilla uses for creeper blasts. That makes
 * the explosion automatically respect the mobGriefing gamerule: blocks break
 * when mobGriefing is true, and only entity damage applies when it is false.
 * No manual gamerule check needed.
 */
public class RocketEntity extends ThrownItemEntity {
    private float explosionPower;

    public RocketEntity(EntityType<? extends RocketEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.explosionPower = (float) WarzoneMod.CONFIG.rpgBlastRadius;
    }

    public RocketEntity(World world, LivingEntity owner) {
        super(ModEntities.ROCKET, owner, world);
        this.setNoGravity(true);
        this.explosionPower = (float) WarzoneMod.CONFIG.rpgBlastRadius;
    }

    /** Lets the Heavy Gunner fire weaker rockets than the player's RPG. */
    public void setExplosionPower(float power) {
        this.explosionPower = power;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.getWorld().addParticle(ParticleTypes.FLAME,
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            this.getWorld().addParticle(ParticleTypes.SMOKE,
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        } else if (this.age > 200) {
            explode(); // self-destruct after 10 seconds of flight
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient()) {
            explode();
        }
    }

    private void explode() {
        this.getWorld().createExplosion(this,
                this.getX(), this.getY(), this.getZ(),
                this.explosionPower,
                World.ExplosionSourceType.MOB); // respects mobGriefing
        this.discard();
    }
}
