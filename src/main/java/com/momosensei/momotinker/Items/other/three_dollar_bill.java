package com.momosensei.momotinker.Items.other;


import com.momosensei.momotinker.data.StageMeteor;
import com.momosensei.momotinker.register.MomotinkerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class three_dollar_bill extends Item {
    public three_dollar_bill(Properties properties) {
        super(properties);
    }
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> list, @NotNull TooltipFlag flag) {
        boolean config = MomotinkerConfig.special_acquisition.get();
        boolean configa = MomotinkerConfig.three_dollar_bill.get();
        if (Screen.hasShiftDown()&&config&&configa) {
            if (StageMeteor.getStageFloat()==1) {
                list.add(Component.translatable("item.momotinker.tooltip.three_dollar_bill2").withStyle(ChatFormatting.LIGHT_PURPLE));
            }else {
                list.add(Component.translatable("item.momotinker.tooltip.stage_meteor").withStyle(ChatFormatting.GOLD));
            }
        }else {
            list.add(Component.translatable("item.momotinker.tooltip.three_dollar_bill1").withStyle(ChatFormatting.LIGHT_PURPLE));
            if (config&&configa) {
                list.add(Component.translatable("item.momotinker.tooltip.special_acquisition").withStyle(ChatFormatting.GRAY));
            }
        }
        super.appendHoverText(stack, level, list, flag);
    }

}