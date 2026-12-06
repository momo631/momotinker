package com.momosensei.momotinker.mixins.traits;

import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import com.momosensei.momotinker.util.traits.TemporaryPartTraitsTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tables.client.inventory.ToolTableScreen;
import slimeknights.tconstruct.tables.client.inventory.module.InfoPanelScreen;

import java.util.List;

@Mixin(value = ToolTableScreen.class, remap = false)
public abstract class TemporaryPartTraitsPanelMixin {
    @Redirect(method = "updateModifierPanel", at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/tables/client/inventory/module/InfoPanelScreen;setText(Ljava/util/List;Ljava/util/List;)V"),
            remap = false, require = 1)
    private void momotinker$showInactiveTraits(InfoPanelScreen<?, ?> panel, List<Component> names,
                                               List<Component> descriptions, ToolStack tool) {
        if (!Screen.hasShiftDown() || Screen.hasControlDown()) {
            RegistryAccess access = Minecraft.getInstance().level == null
                    ? null : Minecraft.getInstance().level.registryAccess();
            for (ModifierEntry entry : TemporaryPartTraits.getInactiveTraits(tool)) {
                if (entry.getModifier().shouldDisplay(true)) {
                    names.add(TemporaryPartTraitsTooltip.inactiveName(tool, entry, access));
                    descriptions.add(Component.translatable("recipe.momotinker.modifier.temporarily_invalid")
                            .append(Component.literal("\n"))
                            .append(entry.getModifier().getDescription(tool, entry)));
                }
            }
        }
        panel.setText(names, descriptions);
    }
}
