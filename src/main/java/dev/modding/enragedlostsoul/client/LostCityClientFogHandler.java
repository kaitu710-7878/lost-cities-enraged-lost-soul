package dev.modding.enragedlostsoul.client;

import dev.modding.enragedlostsoul.EnragedLostSoulMod;
import dev.modding.enragedlostsoul.util.LostCityDimensionHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Renders dense fog (thicker than the Nether) and keeps thunderstorm visuals inside The Lost Cities dimension.
 */
@Mod.EventBusSubscriber(modid = EnragedLostSoulMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LostCityClientFogHandler {
    private LostCityClientFogHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && LostCityDimensionHelper.isLostCity(mc.level)) {
            mc.level.getLevelData().setRaining(true);
            mc.level.setRainLevel(1.0F);
            mc.level.setThunderLevel(1.0F);
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !LostCityDimensionHelper.isLostCity(mc.level)) {
            return;
        }
        if (event.getMode() == FogRenderer.FogMode.FOG_SKY) {
            event.setNearPlaneDistance(0.0F);
            event.setFarPlaneDistance(18.0F);
        } else {
            event.setNearPlaneDistance(0.5F);
            event.setFarPlaneDistance(26.0F);
        }
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !LostCityDimensionHelper.isLostCity(mc.level)) {
            return;
        }
        event.setRed(0.05F);
        event.setGreen(0.04F);
        event.setBlue(0.08F);
    }
}
