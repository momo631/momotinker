package com.momosensei.momotinker.renderer;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.Objects;
import java.util.function.Function;

/** 客户端彩虹字体；每个调用方可以创建独立的效果配置。 */
public class RainbowFont extends Font {
    /**
     * 时间参数以毫秒为单位；波动/缩放速度为弧度每毫秒，颜色速度为色相圈数每毫秒。
     * 相邻字符的 waveFrequency、sizePhaseStep 为弧度，rainbowOffsetFactor 为色相圈数。
     */
    public record Settings(float waveAmplitude, float waveSpeed, float waveFrequency,
                           float colorCycleSpeed, float charSpacing, float rainbowOffsetFactor,
                           float saturation, float brightness, float sizeOscillationAmplitude,
                           float sizeOscillationSpeed, float baseScale, float sizePhaseStep) {
        public static final Settings DEFAULT = new Settings(
                0f, 0f, 0f, 0.00008f, 1f, 0.01f,
                0.9f, 0.75f, 0f, 0f, 1f, 0.3f);

        public Settings {
            for (float value : new float[]{waveAmplitude, waveSpeed, waveFrequency, colorCycleSpeed,
                    charSpacing, rainbowOffsetFactor, saturation, brightness, sizeOscillationAmplitude,
                    sizeOscillationSpeed, baseScale, sizePhaseStep}) {
                if (!Float.isFinite(value)) {
                    throw new IllegalArgumentException("RainbowFont settings must be finite");
                }
            }
            if (saturation < 0 || saturation > 1 || brightness < 0 || brightness > 1) {
                throw new IllegalArgumentException("Saturation and brightness must be in [0, 1]");
            }
            if (charSpacing <= 0 || baseScale <= 0 || sizeOscillationAmplitude < 0
                    || sizeOscillationAmplitude >= baseScale) {
                throw new IllegalArgumentException("Spacing and all animated scales must be positive");
            }
        }
    }

    private final Settings settings;

    public RainbowFont(Function<ResourceLocation, FontSet> fontGetter, boolean filter, Settings settings) {
        super(fontGetter, filter);
        this.settings = Objects.requireNonNull(settings, "settings");
    }

    public RainbowFont(Function<ResourceLocation, FontSet> fontGetter, boolean filter) {
        this(fontGetter, filter, Settings.DEFAULT);
    }

    /** 仅在客户端调用。保留无参入口以兼容原有调用方。 */
    public static RainbowFont getFont() {
        return getFont(Settings.DEFAULT);
    }

    public static RainbowFont getFont(Settings settings) {
        return new RainbowFont(Minecraft.getInstance().font.fonts, false, settings);
    }

    public Settings getSettings() {
        return settings;
    }

    @Override
    public int drawInBatch(@NotNull FormattedCharSequence text, float x, float y, int rgb,
                           boolean dropShadow, @NotNull Matrix4f matrix,
                           @NotNull MultiBufferSource buffer, @NotNull DisplayMode displayMode,
                           int backgroundColor, int packedLightCoords) {
        long time = Util.getMillis();
        double baseHue = time * (double) settings.colorCycleSpeed();
        double waveTime = time * (double) settings.waveSpeed();
        float[] cursor = {x};
        int[] charIndex = {0};
        text.accept((index, style, codePoint) -> {
            int i = charIndex[0]++;
            float waveOffset = (float) Math.sin(waveTime + i * (double) settings.waveFrequency())
                    * settings.waveAmplitude();
            double hue = baseHue + i * (double) settings.rainbowOffsetFactor();
            float wrappedHue = (float) (hue - Math.floor(hue));
            int color = (rgb & 0xFF000000) | (Color.HSBtoRGB(wrappedHue,
                    settings.saturation(), settings.brightness()) & 0x00FFFFFF);
            float scale = settings.baseScale() + (float) Math.sin(
                    time * (double) settings.sizeOscillationSpeed() + i * (double) settings.sizePhaseStep())
                    * settings.sizeOscillationAmplitude();

            // 保留字体、粗体、斜体等样式，并按 Unicode 码点绘制，避免拆开代理对。
            FormattedCharSequence glyph = sink -> sink.accept(0, style.withColor(color & 0x00FFFFFF), codePoint);
            Matrix4f transformed = new Matrix4f(matrix)
                    .translate(cursor[0], y + waveOffset, 0)
                    .scale(scale, scale, 1f);
            super.drawInBatch(glyph, 0, 0, color, dropShadow, transformed, buffer,
                    displayMode, backgroundColor, packedLightCoords);
            cursor[0] += super.width(glyph) * settings.charSpacing() * scale;
            return true;
        });
        return (int) cursor[0];
    }

    @Override
    public int drawInBatch(@NotNull String text, float x, float y, int color,
                           boolean dropShadow, @NotNull Matrix4f matrix,
                           @NotNull MultiBufferSource buffer, @NotNull DisplayMode displayMode,
                           int backgroundColor, int packedLightCoords) {
        return drawInBatch(Component.literal(text).getVisualOrderText(), x, y, color, dropShadow,
                matrix, buffer, displayMode, backgroundColor, packedLightCoords);
    }
}
