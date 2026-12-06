package dev.modding.enragedlostsoul.entity.client;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client renderer for Enraged Lost Soul using the vanilla Vex model and textures.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class EnragedLostSoulRenderer extends VexRenderer {
    private static final ResourceLocation VEX_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/entity/illager/vex.png");
    private static final ResourceLocation VEX_CHARGING_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/entity/illager/vex_charging.png");

    public EnragedLostSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Vex entity) {
        return entity.isCharging() ? VEX_CHARGING_LOCATION : VEX_LOCATION;
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ENRAGED_LOST_SOUL.get(), EnragedLostSoulRenderer::new);
    }
}
