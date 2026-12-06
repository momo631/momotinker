package com.momosensei.momotinker.mixins.traits;

import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import com.momosensei.momotinker.util.traits.TemporaryPartTraitsTooltip;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

@Mixin(value = TooltipUtil.class, remap = false)
public abstract class TemporaryPartTraitsTooltipMixin {
    @Redirect(method = "addModifierNames", at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;getModifierList()Ljava/util/List;"),
            remap = false, require = 1)
    private static List<ModifierEntry> momotinker$displayModifiers(IToolStackView tool) {
        return TemporaryPartTraits.getDisplayModifiers(tool);
    }

    @Redirect(method = "addModifierNames", at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/library/modifiers/Modifier;getDisplayName(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lslimeknights/tconstruct/library/modifiers/ModifierEntry;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/network/chat/Component;"),
            remap = false, require = 1)
    private static Component momotinker$inactiveName(Modifier modifier, IToolStackView tool,
                                                     ModifierEntry entry, RegistryAccess access
    ) {
        if (tool.getModifierLevel(entry.getId()) <= 0) {
            return TemporaryPartTraitsTooltip.inactiveName(tool, entry, access);
        }
        return modifier.getDisplayName(tool, entry, access);
    }
}
