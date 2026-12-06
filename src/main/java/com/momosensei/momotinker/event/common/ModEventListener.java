package com.momosensei.momotinker.event.common;


import com.momosensei.momotinker.capability.ender.EnderProvider;
import com.momosensei.momotinker.gui.hud.*;
import com.momosensei.momotinker.gui.overlay.MomotinkerOverlay;
import com.momosensei.momotinker.register.MomotinkerEntities;
import com.momosensei.momotinker.renderer.*;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;


@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD,modid = "momotinker")
public class ModEventListener {

    @SubscribeEvent
    public static void registerCapability(RegisterCapabilitiesEvent event) {
        event.register(EnderProvider.class);
    }

    @SubscribeEvent
    public static void registerOverlay(RegisterGuiOverlaysEvent event) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "ender", MomotinkerOverlay::render);
            event.registerAboveAll( "censored_hud", CensoredHUD.CENSORED);
            event.registerAboveAll( "tools_time_hud", ToolsTimeHUD.TOOS_TIME_HUD);
            event.registerAboveAll( "nyarlathotep_phase_hud", NyarlathotepHUD.Nyarlathotep_Phase_HUD);
            event.registerAboveAll( "nyarlathotep_progress_hud", NyarlathotepHUD.Nyarlathotep_Progress_HUD);
            event.registerAboveAll( "nyarlathotep_cooldown_hud", NyarlathotepHUD.Nyarlathotep_Cooldown_HUD);
            event.registerAboveAll( "incarnon_off_hud", IncarnonHUD.INCARNON_OFF_HUD);
            event.registerAboveAll( "incarnon_on_hud", IncarnonHUD.INCARNON_ON_HUD);
            event.registerAboveAll( "laevateinn_stage_hud", LaevateinnHUD.Laevateinn_stage_HUD);
            event.registerAboveAll( "laevateinn_charging_hud", LaevateinnHUD.Laevateinn_charging_HUD);

        }
    }
    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MomotinkerEntities.trigger_slash.get(), NoopRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.spear_entity.get(), SpearEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.cleanse_entity.get(), CleanseEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.ray_entity.get(), NoopRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.meteor_entity.get(), MeteorEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.starfall_entity.get(), StarfallEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.pull_a_entity.get(), PullAEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.pull_b_entity.get(), PullBEntityRenderer::new);
        event.registerEntityRenderer(MomotinkerEntities.nyarlathotep_entity.get(), NyarlathotepRenderer::new);

    }
}
