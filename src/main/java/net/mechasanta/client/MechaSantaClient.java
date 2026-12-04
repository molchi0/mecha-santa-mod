package net.mechasanta.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.mechasanta.registry.ModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class MechaSantaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.MECHA_SANTA, MechaSantaRenderer::new);
        // Пули и ракеты рисуются как предметы mecha_bullet и mecha_rocket.
        EntityRendererRegistry.register(ModEntities.MECHA_BULLET, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.MECHA_ROCKET, ThrownItemRenderer::new);
    }
}
