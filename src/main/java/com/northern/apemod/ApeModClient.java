package com.northern.apemod;

import com.northern.apemod.client.ApeModel;
import com.northern.apemod.client.ApeRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import software.bernie.geckolib.GeckoLib;

public class ApeModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ApeMod.APE, ApeRenderer::new);
    }
}
