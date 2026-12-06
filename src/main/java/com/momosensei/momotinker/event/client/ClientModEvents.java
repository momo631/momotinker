package com.momosensei.momotinker.event.client;

import com.momosensei.momotinker.Items.model.OverlayToolModel;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.gui.screen.IncarnonScreen;
import com.momosensei.momotinker.key.key;
import com.momosensei.momotinker.particle.SlashStrikeParticle;
import com.momosensei.momotinker.particle.SlashTrailParticle;
import com.momosensei.momotinker.register.MomotinkerMenus;
import com.momosensei.momotinker.register.MomotinkerParticles;
import com.momosensei.momotinker.register.MomotinkerTools;
import com.momosensei.momotinker.test.testa.model.JsonMeshLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import slimeknights.tconstruct.library.client.model.TinkerItemProperties;
import slimeknights.tconstruct.library.client.model.tools.ToolModel;

import static com.momosensei.momotinker.register.MomotinkerTools.*;

@Mod.EventBusSubscriber(modid = Momotinker.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,  value = {Dist.CLIENT})
public class ClientModEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(MomotinkerMenus.Incarnon_menu.get(), IncarnonScreen::new);
//            MenuScreens.register(MomotinkerMenus.special_tinker_station.get(), STinkerStationScreen::new);

            TinkerItemProperties.registerBrokenProperty(vacancy_blade.get());
            TinkerItemProperties.registerBrokenProperty(divine_punishment_spear.get());
            TinkerItemProperties.registerBrokenProperty(entropy_burning_cube.get());
            TinkerItemProperties.registerBrokenProperty(entropy_burning_cannon.get());
            TinkerItemProperties.registerBrokenProperty(entropy_burning_riding_spear.get());
            TinkerItemProperties.registerBrokenProperty(entropy_burning_sword.get());
            TinkerItemProperties.registerBrokenProperty(eclipse_container.get());
            TinkerItemProperties.registerBrokenProperty(moon_lock.get());
            TinkerItemProperties.registerBrokenProperty(coronal_key.get());
            TinkerItemProperties.registerBrokenProperty(pocket_watch.get());
            TinkerItemProperties.registerBrokenProperty(chain_sword.get());
            TinkerItemProperties.registerBrokenProperty(pneumatic_sword.get());
            TinkerItemProperties.registerBrokenProperty(gungnir.get());
            TinkerItemProperties.registerBrokenProperty(laevateinn.get());

            TinkerItemProperties.registerToolProperties(vacancy_blade.get());
            TinkerItemProperties.registerToolProperties(divine_punishment_spear.get());
            TinkerItemProperties.registerToolProperties(entropy_burning_cube.get());
            TinkerItemProperties.registerToolProperties(entropy_burning_riding_spear.get());
            TinkerItemProperties.registerToolProperties(entropy_burning_cannon.get());
            TinkerItemProperties.registerToolProperties(moon_lock.get());
            TinkerItemProperties.registerToolProperties(coronal_key.get());
            TinkerItemProperties.registerToolProperties(eclipse_container.get());
            TinkerItemProperties.registerToolProperties(pocket_watch.get());
            TinkerItemProperties.registerToolProperties(chain_sword.get());
            TinkerItemProperties.registerToolProperties(pneumatic_sword.get());
            TinkerItemProperties.registerToolProperties(gungnir.get());
            TinkerItemProperties.registerToolProperties(laevateinn.get());
            //   TinkerItemProperties.registerToolProperties(aa.get());
        });
    }
    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(key.KeyBinding.KEY);
        event.register(key.KeyBinding.KEYA);
    }
    @SubscribeEvent
    static void setupClient(final FMLClientSetupEvent event) {
        JsonMeshLoader.LoadOtherModel();
    }

    @SubscribeEvent
    public static void onRegisterProviders(RegisterParticleProvidersEvent event) {
        event.registerSpecial(MomotinkerParticles.SLASH_STRIKE_TYPE.get(), new SlashStrikeParticle.Provider());
        event.registerSpecial(MomotinkerParticles.SLASH_TRAIL_TYPE.get(), new SlashTrailParticle.Provider());
    }
    @SubscribeEvent
    public static void loaders(ModelEvent.RegisterGeometryLoaders e) {
        e.register("overlay_tool", OverlayToolModel.LOADER);
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item e) {
        e.register(ToolModel.COLOR_HANDLER, MomotinkerTools.laevateinn);
    }
//    @SubscribeEvent
//    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
//        BlockEntityRendererProvider<TableBlockEntity> tableRenderer = InventoryBlockEntityRenderer::new;
//        event.registerBlockEntityRenderer(MomotinkerBlock.special_tinker_station, tableRenderer);
//    }
}
