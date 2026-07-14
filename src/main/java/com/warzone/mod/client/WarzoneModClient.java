package com.warzone.mod.client;

import com.warzone.mod.WarzoneMod;
import com.warzone.mod.client.render.GenericHumanoidRenderer;
import com.warzone.mod.registry.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

@Environment(EnvType.CLIENT)
public class WarzoneModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Projectiles: FlyingItemEntityRenderer draws whatever ItemStack the
        // ThrownItemEntity carries (iron nugget bullet, fire charge rocket,
        // frag grenade item), so no custom projectile models are needed.
        EntityRendererRegistry.register(ModEntities.BULLET, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.ROCKET, FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(ModEntities.GRENADE, FlyingItemEntityRenderer::new);

        // Humanoid mobs all share one renderer class that reuses the vanilla
        // player (biped) model with a per-mob skin texture.
        // TEXTURES NEEDED: assets/warzone_mod/textures/entity/<name>.png,
        // standard 64x64 Minecraft skin layout. See the README in that folder.
        EntityRendererRegistry.register(ModEntities.SOLDIER,
                ctx -> new GenericHumanoidRenderer<>(ctx, WarzoneMod.id("textures/entity/soldier.png")));
        EntityRendererRegistry.register(ModEntities.HEAVY_GUNNER,
                ctx -> new GenericHumanoidRenderer<>(ctx, WarzoneMod.id("textures/entity/heavy_gunner.png")));
        EntityRendererRegistry.register(ModEntities.SNIPER,
                ctx -> new GenericHumanoidRenderer<>(ctx, WarzoneMod.id("textures/entity/sniper.png")));
        EntityRendererRegistry.register(ModEntities.ARMS_DEALER,
                ctx -> new GenericHumanoidRenderer<>(ctx, WarzoneMod.id("textures/entity/arms_dealer.png")));
    }
}
