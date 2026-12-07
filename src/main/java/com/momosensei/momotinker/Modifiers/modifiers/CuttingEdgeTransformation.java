package com.momosensei.momotinker.Modifiers.modifiers;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import com.momosensei.momotinker.util.traits.TemporaryPartTraits;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.List;


public class CuttingEdgeTransformation extends momomodifier {
    public CuttingEdgeTransformation() {
    }
    public static final ResourceLocation cutting_edge_stage = Momotinker.getResource("cutting_edge_stage");
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(cutting_edge_stage);
        if (tool instanceof ToolStack toolStack) {
            TemporaryPartTraits.clear(toolStack);
        }
        return null;
    }
    @Nullable
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.cutting_edge_transformation");
    }
    @Override
    public @NotNull List<ModifierEntry> displayModifiers(ModifierEntry entry) {
        return List.of(new ModifierEntry(MomotinkerModifiers.extreme_transformation.getId(),1));
    }
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.extreme_transformation.getId())>0){
            return requirementsError(modifier);
        }
        if((tool.getPersistentData().getInt(cutting_edge_stage)+1) >= ToolMaterialHook.stats(tool.getDefinition()).size()){
            return Component.translatable("recipe.momotinker.modifier.too_few_parts");
        }
        int partCount = ToolMaterialHook.stats(tool.getDefinition()).size();
        int stage = Math.max(0, Math.min(modifier.getLevel(), partCount - 1));
        tool.getPersistentData().putInt(cutting_edge_stage, stage);

        TemporaryPartTraits.update(
                (ToolStack) tool,
                cutting_edge_stage,
                (value, partIndex, originalTrait) -> {
                    int currentStage = (int) value;
                    if (currentStage == 0) {
                        return -1;
                    }
                    if (partIndex == 0) {
                        return originalTrait.getLevel() + currentStage;
                    }
                    if (partIndex + 1 > partCount - currentStage) {
                        return Math.max(originalTrait.getLevel()-1,0);
                    }
                    return -1;
                }
        );
        return null;
    }
}