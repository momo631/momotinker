package com.momosensei.momotinker.mixins;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;
import slimeknights.mantle.util.ItemLayerPixels;

@Mixin(value = MantleItemLayerModel.class, remap = false)
public abstract class LaevateinnLayerLightMixin {

    @ModifyVariable(method = "getQuadsForSprite(IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/math/Transformation;ILslimeknights/mantle/util/ItemLayerPixels;)Ljava/util/List;",
            at = @At("HEAD"), argsOnly = true, index = 4)
    private static int momotinker$layerLight(int original, int color, int tintIndex, TextureAtlasSprite sprite,
                                             Transformation transform, int emissivity, ItemLayerPixels pixels) {
        ResourceLocation id = sprite.contents().name();
        if (!id.getNamespace().equals("momotinker") || !id.getPath().startsWith("item/tool/laevateinn/")) {
            return original;
        }
        String layer = id.getPath().substring("item/tool/laevateinn/".length());
        if (layer.startsWith("large/")) layer = layer.substring("large/".length());
        if (layer.equals("charge_3/chain")) return 15;
        if (layer.startsWith("charge_1/") || layer.startsWith("charge_2/")) {
            layer = layer.substring(layer.indexOf('/') + 1);
        }
        return momotinker$isPartTexture(layer, "part_1") || momotinker$isPartTexture(layer, "broken_part") ? 15 : original;
    }

    @Unique
    private static boolean momotinker$isPartTexture(String layer, String part) {
        return layer.equals(part) || layer.startsWith(part + "_");
    }
}
