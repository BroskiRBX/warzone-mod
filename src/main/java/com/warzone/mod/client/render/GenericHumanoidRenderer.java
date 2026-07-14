package com.warzone.mod.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/**
 * One reusable renderer for every humanoid mob in the mod: vanilla player
 * (biped) model + a per-mob 64x64 skin texture, exactly the "basic humanoid
 * player-like model" the spec asks for.
 *
 * BipedEntityRenderer's own constructor already wires up held-item and head
 * feature renderers, so rifles render in hand for free. The only feature we
 * add manually is ArmorFeatureRenderer so the Soldier's iron kit shows.
 */
@Environment(EnvType.CLIENT)
public class GenericHumanoidRenderer<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
    private final Identifier texture;

    public GenericHumanoidRenderer(EntityRendererFactory.Context ctx, Identifier texture) {
        super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.5f);
        this.texture = texture;

        this.addFeature(new ArmorFeatureRenderer<>(this,
                new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)),
                new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)),
                ctx.getModelManager()));
    }

    @Override
    public Identifier getTexture(T entity) {
        return this.texture;
    }
}
