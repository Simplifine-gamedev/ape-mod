package com.northern.apemod.client;

import com.northern.apemod.entity.ApeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ApeRenderer extends GeoEntityRenderer<ApeEntity> {
    public ApeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new ApeModel());
    }
}
