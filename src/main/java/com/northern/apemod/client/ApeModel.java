package com.northern.apemod.client;

import com.northern.apemod.ApeMod;
import com.northern.apemod.entity.ApeEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class ApeModel extends GeoModel<ApeEntity> {
    @Override
    public Identifier getModelResource(ApeEntity entity) {
        return Identifier.of(ApeMod.MOD_ID, "geo/ape.geo.json");
    }

    @Override
    public Identifier getTextureResource(ApeEntity entity) {
        return Identifier.of(ApeMod.MOD_ID, "textures/entity/ape.png");
    }

    @Override
    public Identifier getAnimationResource(ApeEntity entity) {
        return Identifier.of(ApeMod.MOD_ID, "animations/ape.animation.json");
    }
}
