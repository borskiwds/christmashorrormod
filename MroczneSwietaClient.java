package pl.mroczneswieta.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import pl.mroczneswieta.registry.ModEntities;

public class MroczneSwietaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.KRAMPUS, KrampusRenderer::new);
    }
}
