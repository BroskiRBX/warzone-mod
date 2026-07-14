package com.warzone.mod.entity.projectile;

import com.warzone.mod.registry.ModEntities;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import com.warzone.mod.registry.ModItems;

/**
 * Frag grenade with a 3-second fuse (60 ticks). Unlike the bullet/rocket,
 * this keeps gravity so it arcs like a real throw, and it does NOT detonate
 * on contact: hitting a block just kills its horizontal momentum so it
 * settles where it landed, then the fuse finishes.
 *
 * Damage model: the visual/terrain explosion is a small power-2 blast, and
 * the spec's "10 damage within 4 blocks" is applied manually so the numbers
 * are exact instead of relying on vanilla explosion falloff math.
 */
public class GrenadeEntity extends ThrownItemEntity {
    private static final int FUSE_TICKS = 60;      // 3 seconds
    private static final double DAMAGE_RADIUS = 4.0;
    private static final float ENTITY_DAMAGE = 10.0f;

    private int fuse = FUSE_TICKS;

    public GrenadeEntity(EntityType<? extends GrenadeEntity> type, World world) {
        super(type, world);
    }

    public GrenadeEntity(World world, LivingEntity owner) {
        super(ModEntities.GRENADE, owner, world);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FRAG_GRENADE; // renders as the grenade item in flight
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.getWorld().addParticle(ParticleTypes.SMOKE,
                    this.getX(), this.getY() + 0.2, this.getZ(), 0, 0.02, 0);
            return;
        }
        if (--this.fuse <= 0) {
            detonate();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        // Intentionally NOT calling the explode-on-hit pattern here.
        // Block hits: bleed off momentum so the grenade comes to rest.
        super.onCollision(hitResult);
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            this.setVelocity(this.getVelocity().multiply(0.25, -0.1, 0.25));
        }
    }

    private void detonate() {
        World world = this.getWorld();

        // Small explosion for the boom, particles, and light terrain scarring.
        // MOB source type means it still respects the mobGriefing gamerule.
        world.createExplosion(this, this.getX(), this.getY(), this.getZ(),
                2.0f, World.ExplosionSourceType.MOB);

        // Exact 10 damage to every living entity within 4 blocks.
        Box area = Box.of(this.getPos(), DAMAGE_RADIUS * 2, DAMAGE_RADIUS * 2, DAMAGE_RADIUS * 2);
        for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, area,
                e -> e.isAlive() && e.squaredDistanceTo(this) <= DAMAGE_RADIUS * DAMAGE_RADIUS)) {
            target.damage(this.getDamageSources().thrown(this, this.getOwner()), ENTITY_DAMAGE);
        }

        this.discard();
    }
}
