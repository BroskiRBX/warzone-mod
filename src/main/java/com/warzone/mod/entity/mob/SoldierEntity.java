package com.warzone.mod.entity.mob;

import com.warzone.mod.entity.projectile.BulletEntity;
import com.warzone.mod.registry.ModItems;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;

/**
 * Hostile Soldier. Extends ZombieEntity as the spec asks: that gives us
 * humanoid pathfinding, door-breaking hooks, and the biped animation set for
 * free. We then REPLACE the zombie's melee brain with a ranged one.
 *
 * initGoals deliberately does NOT call super.initGoals(): the zombie version
 * installs ZombieAttackGoal (melee rush) plus villager/turtle targeting, none
 * of which fit a rifleman. We rebuild the goal list from scratch with
 * ProjectileAttackGoal, which handles strafing and line-of-sight for us and
 * calls shootAt() on the RangedAttackMob interface when it wants a shot.
 */
public class SoldierEntity extends ZombieEntity implements RangedAttackMob {

    public SoldierEntity(EntityType<? extends ZombieEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createSoldierAttributes() {
        return ZombieEntity.createZombieAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        // Intentionally no super call, see class javadoc.
        this.goalSelector.add(1, new SwimGoal(this));
        // speed 1.0, shoot every 30 ticks, max engagement range 16 blocks
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.0, 30, 16.0f));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void initEquipment(Random random, LocalDifficulty localDifficulty) {
        // Full iron kit plus a rifle in hand. Drop chances are zeroed so the
        // gear is cosmetic/armor-only; actual drops come from the loot table
        // (data/warzone_mod/loot_table/entities/soldier.json).
        this.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        this.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        this.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        this.equipStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(ModItems.ASSAULT_RIFLE));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setEquipmentDropChance(slot, 0.0f);
        }
    }

    @Override
    protected boolean burnsInDaylight() {
        return false; // soldiers patrol in daytime, unlike their zombie parent
    }

    @Override
    public boolean canBreakDoors() {
        return false;
    }

    @Override
    protected boolean canConvertInWater() {
        return false; // no drowned conversion
    }

    /**
     * RangedAttackMob hook, called by ProjectileAttackGoal.
     * Aim math: offset the target point to chest height, then hand the
     * direction to setVelocity. Bullets have no gravity so no drop
     * compensation is needed.
     */
    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        BulletEntity bullet = new BulletEntity(this.getWorld(), this);
        bullet.setDamage(4.0f);

        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.5) - bullet.getY();
        double dz = target.getZ() - this.getZ();
        // divergence 6.0 = soldiers miss sometimes; keeps early game fair
        bullet.setVelocity(dx, dy, dz, 2.5f, 6.0f);

        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 0.6f, 1.6f);
        this.getWorld().spawnEntity(bullet);
    }
}
