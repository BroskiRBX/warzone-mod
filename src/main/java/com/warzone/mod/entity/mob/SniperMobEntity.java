package com.warzone.mod.entity.mob;

import com.warzone.mod.entity.projectile.BulletEntity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Glass-cannon marksman. Named SniperMobEntity to avoid confusion with the
 * SniperRifleItem class.
 *
 * The flee behavior is priority 1, ABOVE the attack goal on priority 2. Goal
 * selector priorities mean FleeEntityGoal preempts shooting whenever a player
 * is inside 5 blocks, which produces the exact "kite away, then re-engage at
 * range" behavior the spec asks for without any custom goal code.
 */
public class SniperMobEntity extends HostileEntity implements RangedAttackMob {

    public SniperMobEntity(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSniperAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0); // spot players far away
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        // Panic-run when a player closes to 5 blocks; sprints at 1.4x.
        this.goalSelector.add(1, new FleeEntityGoal<>(this, PlayerEntity.class, 5.0f, 1.0, 1.4));
        // Slow, painful shots: one every 3 seconds, out to 40 blocks.
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.0, 60, 40.0f));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        BulletEntity bullet = new BulletEntity(this.getWorld(), this);
        bullet.setDamage(10.0f); // high damage, but slow projectile speed below

        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.5) - bullet.getY();
        double dz = target.getZ() - this.getZ();
        // Speed 1.6 is deliberately slow for a "sniper": at long range the
        // player can see the tracer and sidestep, which keeps it dodgeable.
        bullet.setVelocity(dx, dy, dz, 1.6f, 1.0f);

        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.HOSTILE, 1.0f, 0.5f);
        this.getWorld().spawnEntity(bullet);
    }
}
