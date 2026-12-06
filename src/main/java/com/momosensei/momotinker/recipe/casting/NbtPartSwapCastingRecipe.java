package com.momosensei.momotinker.recipe.casting;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import slimeknights.mantle.data.loadable.common.IngredientLoadable;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.DoubleLoadable;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.primitive.ResourceLocationLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.recipe.helper.TypeAwareRecipeSerializer;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.casting.AbstractCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.DisplayCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.recipe.casting.IDisplayableCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialFluidRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.PartSwapCastingRecipe;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class NbtPartSwapCastingRecipe extends PartSwapCastingRecipe {
    public static final RecordLoadable<NbtPartSwapCastingRecipe> CONDITIONAL_LOADER = RecordLoadable.create(
        LoadableRecipeSerializer.TYPED_SERIALIZER.requiredField(),
        ContextKey.ID.requiredField(), LoadableRecipeSerializer.RECIPE_GROUP,
        IngredientLoadable.ALLOW_EMPTY.requiredField("tools", AbstractCastingRecipe::getCast),
        ITEM_COST_FIELD,
        IntLoadable.FROM_ZERO.requiredField("index", r -> r.partIndex),
        MATERIALS_FIELD,
        ResourceLocationLoadable.DEFAULT.requiredField("nbt_key", r -> r.nbtKey),
        DoubleLoadable.ANY.requiredField("nbt_value", r -> r.requiredValue),
        DoubleLoadable.min(Double.MIN_VALUE).defaultField("time_multiplier", 1.0, r -> r.timeMultiplier),
        NbtPartSwapCastingRecipe::new);

    private final int partIndex;
    private final ResourceLocation nbtKey;
    private final double requiredValue;
    private final double timeMultiplier;
    private List<IDisplayableCastingRecipe> scaledRecipes;

    public NbtPartSwapCastingRecipe(TypeAwareRecipeSerializer<?> serializer, ResourceLocation id,
                                   String group, Ingredient tools, int itemCost, int partIndex,
                                   IJsonPredicate<MaterialVariantId> materials,
                                   ResourceLocation nbtKey, double requiredValue, double timeMultiplier) {
        super(serializer, id, group, tools, itemCost, partIndex, materials);
        if (partIndex < 0 || !Double.isFinite(requiredValue)) {
            throw new IllegalArgumentException("Index must be nonnegative and nbt_value must be finite");
        }
        this.partIndex = partIndex;
        this.nbtKey = nbtKey;
        if (!Double.isFinite(timeMultiplier) || timeMultiplier <= 0) {
            throw new IllegalArgumentException("time_multiplier must be finite and positive");
        }
        this.requiredValue = requiredValue;
        this.timeMultiplier = timeMultiplier;
    }

    private int scaleCoolingTime(int coolingTime) {
        return (int) Math.max(1, Math.ceil(coolingTime * timeMultiplier));
    }

    @Override
    public int getCoolingTime(ICastingContainer inv) {
        return scaleCoolingTime(super.getCoolingTime(inv));
    }

    @Override
    public List<IDisplayableCastingRecipe> getRecipes(RegistryAccess access) {
        if (scaledRecipes == null) {
            scaledRecipes = super.getRecipes(access).stream()
                .<IDisplayableCastingRecipe>map(recipe -> new DisplayCastingRecipe(
                    recipe.getRecipeId(), getType(), recipe.getCastItems(), recipe.getFluids(),
                    recipe.getOutputs(), scaleCoolingTime(recipe.getCoolingTime()), recipe.isConsumed()))
                .toList();
        }
        return scaledRecipes;
    }

    private boolean validIndex(ItemStack stack, IModifiable item) {
        return partIndex < ToolMaterialHook.stats(item.getToolDefinition()).size()
            && partIndex < ToolStack.from(stack).getMaterials().size();
    }

    private boolean meetsCondition(ICastingContainer inv) {
        ItemStack stack = inv.getStack();
        if (stack.isEmpty() || !getCast().test(stack)
                || !(stack.getItem() instanceof IModifiable item) || !validIndex(stack, item)) {
            return false;
        }
        var data = ToolStack.from(stack).getPersistentData();
        return data.contains(nbtKey, Tag.TAG_ANY_NUMERIC)
            && data.get(nbtKey, CompoundTag::getDouble) == requiredValue;
    }

    @Override
    public boolean matches(ICastingContainer inv, Level level) {
        return meetsCondition(inv) && super.matches(inv, level);
    }

    @Override
    protected MaterialFluidRecipe getFluidRecipe(ICastingContainer inv, IModifiable item) {
        if (!validIndex(inv.getStack(), item)) {
            return MaterialFluidRecipe.EMPTY;
        }
        return super.getFluidRecipe(inv, item);
    }

    @Override
    public ItemStack assemble(ICastingContainer inv, RegistryAccess access) {
        if (!meetsCondition(inv) || !super.canPartSwap(inv)) {
            return ItemStack.EMPTY;
        }
        return super.assemble(inv, access);
    }
}
