package com.momosensei.momotinker.mixins.traits;

import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.build.ToolTraitHook;
import slimeknights.tconstruct.library.tools.helper.ModifierBuilder;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(value = ToolStack.class, remap = false)
public abstract class TemporaryPartTraitsToolStackMixin {
    @Redirect(method = "rebuildStats", at = @At(value = "INVOKE", target =
        "Lslimeknights/tconstruct/library/tools/definition/module/build/ToolTraitHook;addTraits(Lslimeknights/tconstruct/library/tools/definition/ToolDefinition;Lslimeknights/tconstruct/library/tools/nbt/MaterialNBT;Lslimeknights/tconstruct/library/tools/helper/ModifierBuilder;)V"),
        remap = false, require = 1)
    private void momotinker$collectPartTraits(ToolTraitHook hook, ToolDefinition definition,
                                              MaterialNBT materials, ModifierBuilder builder) {
        TemporaryPartTraits.collect((ToolStack) (Object) this, hook, definition, materials, builder);
    }
}
