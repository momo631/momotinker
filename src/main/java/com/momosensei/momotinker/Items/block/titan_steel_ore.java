package com.momosensei.momotinker.Items.block;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class titan_steel_ore extends BlockItem {
    public titan_steel_ore(Block block, Properties properties) {
        super(block, properties);
    }
    @Override
    public boolean isFireResistant() {
        return true;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, Level world, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        list.add(Component.translatable("item.momotinker.tooltip.titan_steel2").withStyle(ChatFormatting.DARK_RED));
        super.appendHoverText(itemstack, world, list, flag);
    }

}
