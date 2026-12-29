package com.aftermath;

import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = Aftermath.ID, dist = Dist.CLIENT)
public class AftermathClient {
    public AftermathClient(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(ModEntities.NORMAL_ZOMBIE.get(), ctx -> skin(ctx, "normal_zombie"));
            event.registerEntityRenderer(ModEntities.SHADOW_ZOMBIE.get(), ctx -> skin(ctx, "shadow_zombie"));
        });
    }

    private static ZombieRenderer skin(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx, String name) {
        Identifier texture = Identifier.fromNamespaceAndPath(Aftermath.ID, "textures/entity/" + name + ".png");
        return new ZombieRenderer(ctx) {
            @Override
            public Identifier getTextureLocation(ZombieRenderState state) {
                return texture;
            }
        };
    }
}
