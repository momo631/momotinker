package com.momosensei.momotinker.Items.other;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class scorching_fragments extends Item {
    public scorching_fragments(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, List<Component> list, @NotNull TooltipFlag flag) {
        list.add((Component.translatable("item.momotinker.tooltip.scorching_fragments1")).withStyle(ChatFormatting.GOLD));
        list.add((Component.translatable("item.momotinker.tooltip.scorching_fragments2")).withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, level, list, flag);
    }
}