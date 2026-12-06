package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.register.MomotinkerTools;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import slimeknights.tconstruct.library.recipe.casting.IDisplayableCastingRecipe;
import slimeknights.tconstruct.plugin.jei.casting.AbstractCastingCategory;

import java.util.List;
import java.util.Set;

@Mixin(value = AbstractCastingCategory.class, remap = false)
public abstract class ToolCastingFluidLookupMixin {
    @Redirect(
        method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lslimeknights/tconstruct/library/recipe/casting/IDisplayableCastingRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
        at = @At(value = "INVOKE", target = "Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;addInputSlot(II)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;"),
        remap = false,
        require = 1,
        allow = 1
    )
    private IRecipeSlotBuilder momotinker$fluidDisplayOnly(
            IRecipeLayoutBuilder builder, int x, int y,
            IRecipeLayoutBuilder layout, IDisplayableCastingRecipe recipe, IFocusGroup focuses) {
        Set<Item> itemOnlyCastingTools = Set.of(MomotinkerTools.laevateinn.get());
        if (momotinker$onlySelectedTools(recipe.getCastItems(), itemOnlyCastingTools)
                && momotinker$onlySelectedTools(recipe.getOutputs(), itemOnlyCastingTools)) {
            return builder.addSlot(RecipeIngredientRole.RENDER_ONLY, x, y);
        }
        return builder.addInputSlot(x, y);
    }

    @Unique
    private static boolean momotinker$onlySelectedTools(List<ItemStack> stacks, Set<Item> tools) {
        if (stacks.isEmpty()) {
            return false;
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty() || !tools.contains(stack.getItem())) {
                return false;
            }
        }
        return true;
    }
}
