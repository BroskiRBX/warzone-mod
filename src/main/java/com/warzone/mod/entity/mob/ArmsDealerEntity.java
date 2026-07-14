package com.warzone.mod.entity.mob;

import com.warzone.mod.registry.ModItems;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.TradedItem;
import net.minecraft.world.World;

/**
 * Passive trader that spawns inside Military Bases via the structure's
 * "spawn_overrides" (see worldgen/structure/military_base.json). It has no
 * natural biome spawn, so bases are the only place to find one.
 *
 * Extends MerchantEntity, the same base class as the Wandering Trader. That
 * class already owns the whole trading flow (screen handler, offer sync,
 * emerald counting); we only supply the offer list and the interact hook.
 *
 * Trades accept both emeralds and War Bonds, the mod's custom currency.
 */
public class ArmsDealerEntity extends MerchantEntity {

    public ArmsDealerEntity(EntityType<? extends MerchantEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createArmsDealerAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.5);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 0.8));
        // Vanilla merchant goals: face the customer, close shop if they walk off.
        this.goalSelector.add(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.add(2, new LookAtCustomerGoal(this));
        this.goalSelector.add(8, new WanderAroundFarGoal(this, 0.5));
        this.goalSelector.add(9, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (this.isAlive() && !this.hasCustomer() && !this.isBaby()) {
            if (!this.getWorld().isClient()) {
                this.setCustomer(player);
                this.sendOffers(player, this.getDisplayName(), 1);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return super.interactMob(player, hand);
    }

    @Override
    protected void fillRecipes() {
        TradeOfferList offers = this.getOffers();

        // (buy item, sell stack, max uses, merchant xp, price multiplier)
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 4),
                new ItemStack(ModItems.RIFLE_AMMO, 16), 16, 2, 0.05f));
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 8),
                new ItemStack(ModItems.ASSAULT_RIFLE), 3, 5, 0.05f));
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 6),
                new ItemStack(ModItems.FRAG_GRENADE, 2), 8, 3, 0.05f));
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 12),
                new ItemStack(ModItems.TACTICAL_KNIFE), 3, 4, 0.05f));
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 20),
                new ItemStack(ModItems.SNIPER_RIFLE), 2, 8, 0.05f));
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 26),
                new ItemStack(ModItems.RPG_LAUNCHER), 2, 10, 0.05f));

        // War Bond economy: buy bonds with emeralds, spend bonds on gear.
        offers.add(new TradeOffer(new TradedItem(Items.EMERALD, 1),
                new ItemStack(ModItems.WAR_BOND, 2), 32, 1, 0.05f));
        offers.add(new TradeOffer(new TradedItem(ModItems.WAR_BOND, 12),
                new ItemStack(ModItems.ASSAULT_RIFLE), 3, 5, 0.05f));
        offers.add(new TradeOffer(new TradedItem(ModItems.WAR_BOND, 48),
                new ItemStack(ModItems.TACTICAL_NUKE), 1, 20, 0.05f));
    }

    @Override
    protected void afterUsing(TradeOffer offer) {
        // Small XP orb + happy sound on every completed trade, like villagers.
        this.playSound(SoundEvents.ENTITY_VILLAGER_YES, 1.0f, 1.0f);
    }

    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null; // no breeding
    }

    @Override
    protected boolean isLeveledMerchant() {
        return false; // flat offer list, no villager-style level bar
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false; // persist inside the base like a named villager would
    }
}
