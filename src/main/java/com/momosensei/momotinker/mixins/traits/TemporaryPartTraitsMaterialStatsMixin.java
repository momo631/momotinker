package com.momosensei.momotinker.mixins.traits;

import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.material.MaterialStatsModule;
import slimeknights.tconstruct.library.tools.helper.ModifierBuilder;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;

import java.util.List;

@Mixin(value = MaterialStatsModule.class, remap = false)
public abstract class TemporaryPartTraitsMaterialStatsMixin {
    @Shadow @Final private List<MaterialStatsId> statTypes;

    @Inject(method = "addTraits", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void momotinker$partLevels(ToolDefinition definition, MaterialNBT materials,
                                      ModifierBuilder builder, CallbackInfo ci) {
        if (!TemporaryPartTraits.isCollectingOverrides()) {
            return;
        }
        int max = Math.min(materials.size(), statTypes.size());
        for (int i = 0; i < max; i++) {
            TemporaryPartTraits.addPartTraits(builder,
                MaterialRegistry.getInstance().getTraits(materials.get(i).getId(), statTypes.get(i)), i);
        }
        ci.cancel();
    }
}
