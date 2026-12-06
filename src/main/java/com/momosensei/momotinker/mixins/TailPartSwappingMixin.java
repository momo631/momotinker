package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.recipe.TailPartSwapPolicy;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.mantle.recipe.ingredient.SizedIngredient;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialCastingLookup;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.building.MaterialSwappingRecipe;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.tables.recipe.TinkerStationPartSwapping;

import java.util.List;

@Mixin(value = TinkerStationPartSwapping.class, remap = false)
public abstract class TailPartSwappingMixin extends MaterialSwappingRecipe {
    protected TailPartSwappingMixin(ResourceLocation id, Ingredient tools, int maxStackSize,
                                    List<SizedIngredient> extraRequirements) {
        super(id, tools, maxStackSize, extraRequirements);
    }

    @Inject(
        method = "getValidatedResult(Lslimeknights/tconstruct/library/recipe/tinkerstation/ITinkerStationContainer;Lnet/minecraft/core/RegistryAccess;)Lslimeknights/tconstruct/library/recipe/RecipeResult;",
        at = @At("HEAD"), cancellable = true, remap = false, require = 1
    )
    private void momotinker$swapTailPart(ITinkerStationContainer inv, RegistryAccess access,
                                       CallbackInfoReturnable<RecipeResult<LazyToolStack>> cir) {
        if (!TailPartSwapPolicy.appliesTo(inv.getTinkerable())) {
            return;
        }

        if (inv.getInputCount() < 5) {
            cir.setReturnValue(RecipeResult.failure(Component.translatable(
                "recipe.momotinker.part_swapping.too_few_slots")));
            return;
        }

        List<IToolPart> parts = ToolPartsHook.parts(inv.getTinkerable().getDefinition());
        for (int slot = 0; slot < inv.getInputCount(); slot++) {
            ItemStack input = inv.getInput(slot);
            if (input.isEmpty() || !(input.getItem() instanceof IToolPart part)) {
                continue;
            }

            if (slot >= 5) {
                cir.setReturnValue(RecipeResult.failure(Component.translatable(
                    "recipe.momotinker.part_swapping.slot_position_error")));
                return;
            }

            int index = TailPartSwapPolicy.partIndex(parts.size(), slot);
            if (index < 0 || parts.get(index) != part) {
                index = -1;
                for (int candidate = parts.size() - 1;
                     candidate >= Math.max(0, parts.size() - 5); candidate--) {
                    if (parts.get(candidate) == part) {
                        index = candidate;
                        break;
                    }
                }
            }
            if (index < 0) {
                cir.setReturnValue(RecipeResult.failure(Component.translatable(
                    "recipe.momotinker.part_swapping.parts_error")));
                return;
            }

            MaterialVariantId material = part.getMaterial(input);
            if (material.equals(MaterialId.UNKNOWN)) {
                cir.setReturnValue(INVALID_MATERIAL);
                return;
            }

            cir.setReturnValue(swapMaterial(inv, material, index, MaterialCastingLookup.getItemCost(part)));
            return;
        }

        cir.setReturnValue(RecipeResult.pass());
    }
}
