package com.momosensei.momotinker.mixins.traits;

import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.material.MaterialTraitsModule;
import slimeknights.tconstruct.library.tools.helper.ModifierBuilder;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;

@Mixin(value = MaterialTraitsModule.class, remap = false)
public abstract class TemporaryPartTraitsMaterialModuleMixin {
    @Shadow @Final private int materialIndex;
    @Shadow @Final private static MaterialStatsId MISSING;

    @Shadow
    private MaterialStatsId getStatType(ToolDefinition definition) {
        throw new AssertionError("Mixin shadow");
    }

    @Inject(method = "addTraits", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void momotinker$partLevels(ToolDefinition definition, MaterialNBT materials,
                                      ModifierBuilder builder, CallbackInfo ci) {
        if (!TemporaryPartTraits.isCollectingOverrides()) {
            return;
        }
        MaterialVariant material = materials.get(materialIndex);
        if (!material.isUnknown()) {
            MaterialStatsId stats = getStatType(definition);
            if (!MISSING.equals(stats)) {
                TemporaryPartTraits.addPartTraits(builder,
                    MaterialRegistry.getInstance().getTraits(material.getId(), stats), materialIndex);
            }
        }
        ci.cancel();
    }
}
