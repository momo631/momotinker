package com.momosensei.momotinker.Items.other;


import com.momosensei.momotinker.renderer.RainbowFont;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class core_of_felony extends Item {
    public core_of_felony(Properties properties) {
        super(properties.fireResistant().stacksTo(16));
    }
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
//        list.add(Component.literal(RainbowText.makeColour2(Component.translatable("item.momotinker.tooltip.core_of_felony1").withStyle(ChatFormatting.ITALIC).getString())));
//        list.add(Component.literal(RainbowText.makeColour2(Component.translatable("item.momotinker.tooltip.core_of_felony2").withStyle(ChatFormatting.ITALIC).getString())));
//        list.add(Component.literal(RainbowText.makeColour2(Component.translatable("item.momotinker.tooltip.special_acquisition").getString())));
        list.add((Component.translatable("item.momotinker.tooltip.core_of_felony1")));
        list.add((Component.translatable("item.momotinker.tooltip.core_of_felony2")));
    }

    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // 本物品独立填写效果参数；字体延迟到首次使用时创建，避免客户端初始化时 font 尚未就绪。
        RainbowFont.Settings fontSettings = new RainbowFont.Settings(
                0f,        // waveAmplitude：上下波动幅度（像素）
                0f,        // waveSpeed：上下波动速度（弧度/毫秒）
                0f,        // waveFrequency：相邻字符的波动相位差
                0.00008f,  // colorCycleSpeed：色相循环速度（圈/毫秒）
                1.0f,      // charSpacing：字符间距倍率
                0.01f,     // rainbowOffsetFactor：相邻字符的色相差
                0.9f,      // saturation：饱和度 [0, 1]
                0.75f,     // brightness：亮度 [0, 1]
                0f,        // sizeOscillationAmplitude：缩放波动幅度
                0f,        // sizeOscillationSpeed：缩放波动速度（弧度/毫秒）
                1.0f,      // baseScale：基础缩放倍率
                0.3f       // sizePhaseStep：相邻字符的缩放相位差
        );
        consumer.accept(new IClientItemExtensions() {
            private Font rainbowFont;

            @Override
            public @NotNull Font getFont(ItemStack stack, IClientItemExtensions.FontContext context) {
                if (rainbowFont == null) {
                    rainbowFont = RainbowFont.getFont(fontSettings);
                }
                return rainbowFont;
            }
        });
    }
}