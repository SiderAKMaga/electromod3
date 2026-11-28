package com.electromod.client;

import com.electromod.CockroachEntity;
import com.electromod.ElectroMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.SilverfishEntityModel;
import net.minecraft.util.Identifier;

public class CockroachRenderer extends MobEntityRenderer<CockroachEntity, SilverfishEntityModel<CockroachEntity>> {
    private static final Identifier TEXTURE = Identifier.of(ElectroMod.MOD_ID, "textures/entity/cockroach.png");

    public CockroachRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new SilverfishEntityModel<>(ctx.getPart(EntityModelLayers.SILVERFISH)), 0.3F);
    }

    @Override
    public Identifier getTexture(CockroachEntity entity) {
        return TEXTURE;
    }
}
