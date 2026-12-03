package com.momosensei.momotinker.gui.hud;


import com.mojang.blaze3d.systems.RenderSystem;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.gui.hudhelder.LaevateinnDrawTime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

import static com.momosensei.momotinker.register.MomotinkerTools.laevateinn;

public class LaevateinnHUD {
    public static ResourceLocation stage1 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/right/1.png");
    public static ResourceLocation stage2 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/right/2.png");
    public static ResourceLocation stage3 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/right/3.png");
    public static ResourceLocation stage4 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/right/4.png");
    public static List<ResourceLocation> stage = List.of(stage1,stage2,stage3,stage4);

    public static ResourceLocation charging1 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/1.png");
    public static ResourceLocation charging2 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/2.png");
    public static ResourceLocation charging3 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/3.png");
    public static ResourceLocation charging4 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/4.png");
    public static ResourceLocation charging5 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/5.png");
    public static ResourceLocation charging6 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/6.png");
    public static ResourceLocation charging7 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/7.png");
    public static ResourceLocation charging8 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/8.png");
    public static ResourceLocation charging9 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/9.png");
    public static ResourceLocation charging10 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/10.png");
    public static ResourceLocation charging11 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/11.png");
    public static ResourceLocation charging12 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left/12.png");
    public static List<ResourceLocation> charging = List.of(charging1,charging2,charging3,charging4,charging5,charging6,charging7,charging8,charging9,charging10,charging11,charging12);

    public static ResourceLocation charging_usage1 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/1.png");
    public static ResourceLocation charging_usage2 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/2.png");
    public static ResourceLocation charging_usage3 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/3.png");
    public static ResourceLocation charging_usage4 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/4.png");
    public static ResourceLocation charging_usage5 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/5.png");
    public static ResourceLocation charging_usage6 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/6.png");
    public static ResourceLocation charging_usage7 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/7.png");
    public static ResourceLocation charging_usage8 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/8.png");
    public static ResourceLocation charging_usage9 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/9.png");
    public static ResourceLocation charging_usage10 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/10.png");
    public static ResourceLocation charging_usage11 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/11.png");
    public static ResourceLocation charging_usage12 = new ResourceLocation(Momotinker.MOD_ID,"/textures/gui/overlay/laevateinn/left_2/12.png");
    public static List<ResourceLocation> charging_usage = List.of(charging_usage1,charging_usage2,charging_usage3,charging_usage4,charging_usage5,charging_usage6,charging_usage7,charging_usage8,charging_usage9,charging_usage10,charging_usage11,charging_usage12);

    public static IGuiOverlay Laevateinn_stage_HUD = ((gui, poseStack, partialTick, width, height) -> {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        if (!(player.getItemBySlot(EquipmentSlot.MAINHAND).is(laevateinn.get()))) {
            return;
        }
        if (ToolStack.from(player.getMainHandItem()).isBroken()) {
            return;
        }
        float stage_perc = LaevateinnDrawTime.getStagePercentage();

        int stage_amount = Mth.clamp((int) (stage_perc * 3), 0, 3);

        int x = width / 2;
        int y = height / 2;

        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, stage.get(stage_amount));
        poseStack.blit(stage.get(stage_amount),x+5, y-17, 0, 0, 32, 32, 32, 32);

    });

    public static IGuiOverlay Laevateinn_charging_HUD = ((gui, poseStack, partialTick, width, height) -> {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        if (!(player.getItemBySlot(EquipmentSlot.MAINHAND).is(laevateinn.get()))) {
            return;
        }
        if (ToolStack.from(player.getMainHandItem()).isBroken()) {
            return;
        }

        float charging_perc = LaevateinnDrawTime.getChargingPercentage();
        boolean is_charging_usage = LaevateinnDrawTime.getChargingUsageBoolean();
        int charging_amount = Mth.clamp((int) (charging_perc * 11), 0, 11);

        ResourceLocation texture;
        if (is_charging_usage){
            texture = charging_usage.get(charging_amount);
        } else {
            texture = charging.get(charging_amount);
        }
        int x = width / 2;
        int y = height / 2;

        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, texture);
        poseStack.blit(texture, x-39, y - 17, 0, 0, 32, 32, 32, 32);

    });
}
