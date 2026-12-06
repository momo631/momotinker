package com.momosensei.momotinker.recipe.casting;

import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import com.momosensei.momotinker.register.MomotinkerTools;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.primitive.DoubleLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.IJsonPredicate;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.mantle.recipe.helper.TypeAwareRecipeSerializer;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.casting.ICastingContainer;
import slimeknights.tconstruct.library.recipe.casting.material.AbstractMaterialCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialFluidRecipe;
import slimeknights.tconstruct.library.recipe.modifiers.adding.IDisplayModifierRecipe;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.*;

@Mod.EventBusSubscriber(modid = Momotinker.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class LaevateinnRebirthCastingRecipe extends AbstractMaterialCastingRecipe {
    public static final RecordLoadable<LaevateinnRebirthCastingRecipe> LOADER = RecordLoadable.create(
        LoadableRecipeSerializer.TYPED_SERIALIZER.requiredField(),
        ContextKey.ID.requiredField(), LoadableRecipeSerializer.RECIPE_GROUP,
        ITEM_COST_FIELD, MATERIALS_FIELD,
        DoubleLoadable.min(Double.MIN_VALUE).defaultField("time_multiplier", 1.0, r -> r.timeMultiplier),
        LaevateinnRebirthCastingRecipe::new);

    private final double timeMultiplier;

    public LaevateinnRebirthCastingRecipe(TypeAwareRecipeSerializer<?> serializer, ResourceLocation id,
                                         String group, int itemCost,
                                         IJsonPredicate<MaterialVariantId> materials, double timeMultiplier) {
        super(serializer, id, group, Ingredient.EMPTY, itemCost, true, false, materials);
        if (!Double.isFinite(timeMultiplier) || timeMultiplier <= 0) {
            throw new IllegalArgumentException("time_multiplier must be finite and positive");
        }
        this.timeMultiplier = timeMultiplier;
    }

    @Override
    public int getCoolingTime(ICastingContainer inv) {
        return (int) Math.max(1, Math.ceil(super.getCoolingTime(inv) * timeMultiplier));
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return new ItemStack(MomotinkerTools.laevateinn.get());
    }

    @SubscribeEvent
    public static void registerSerializer(RegisterEvent event) {
        event.register(Registries.RECIPE_SERIALIZER, helper -> helper.register(
            Momotinker.getResource("laevateinn_rebirth"),
            LoadableRecipeSerializer.of(LOADER, TinkerRecipeTypes.CASTING_TABLE)));
    }

    private boolean matchesTool(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || !(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        ToolStack tool = ToolStack.from(stack);
        return ToolMaterialHook.stats(tool.getDefinition()).size() == 5
            && tool.getMaterials().size() == 5
            && tool.isBroken()
            && tool.getModifierLevel(MomotinkerModifiers.scorching_sword.getId()) >= 5
            && ToolMaterialHook.stats(MomotinkerTools.laevateinn.get().getToolDefinition()).size() == 6;
    }

    @Override
    public boolean matches(ICastingContainer inv, Level level) {
        return matchesTool(inv.getStack()) && getFluidRecipe(inv) != MaterialFluidRecipe.EMPTY;
    }

    @Override
    public ItemStack assemble(ICastingContainer inv, RegistryAccess access) {
        if (!matchesTool(inv.getStack())) {
            return ItemStack.EMPTY;
        }
        MaterialFluidRecipe fluid = getFluidRecipe(inv);
        if (fluid == MaterialFluidRecipe.EMPTY) {
            return ItemStack.EMPTY;
        }
        ToolStack source = ToolStack.from(inv.getStack());
        MaterialNBT outputMaterials = MaterialNBT.builder()
            .add(fluid.getOutput())
            .addAll(source.getMaterials())
            .build();
        ToolStack result = ToolStack.createTool(MomotinkerTools.laevateinn.get(),
            MomotinkerTools.laevateinn.get().getToolDefinition(), outputMaterials);
        transferUpgrades(source, result);
        return result.createStack();
    }

    private static void transferUpgrades(ToolStack source, ToolStack result) {
        result.getPersistentData().copyFrom(source.getPersistentData().getCopy());
        Map<ModifierId, Boolean> applicable = getApplicableUpgrades(result.getItem());
        List<ModifierEntry> retained = new ArrayList<>();
        for (ModifierEntry entry : source.getUpgrades()) {
            if (!entry.matches(MomotinkerModifiers.scorching_sword.getId())
                && applicable.getOrDefault(entry.getId(), true)) {
                retained.add(entry);
            }
        }
        result.setUpgrades(new ModifierNBT(List.copyOf(retained)));

        boolean removed;
        do {
            Set<ModifierId> invalid = new HashSet<>();
            for (ModifierEntry upgrade : retained) {
                ModifierEntry effective = result.getModifier(upgrade.getId());
                if (effective.getHook(ModifierHooks.VALIDATE).validate(result, effective) != null
                    || upgrade.getHook(ModifierHooks.VALIDATE_UPGRADE).validate(result, upgrade) != null) {
                    invalid.add(upgrade.getId());
                }
            }
            removed = retained.removeIf(entry -> invalid.contains(entry.getId()));
            if (removed) {
                result.setUpgrades(new ModifierNBT(List.copyOf(retained)));
            }
        } while (removed);

        for (SlotType type : SlotType.getAllSlotTypes()) {
            result.getPersistentData().addSlots(type, source.getFreeSlots(type) - result.getFreeSlots(type));
        }
        result.setDamage(0);
    }

    private static Map<ModifierId, Boolean> getApplicableUpgrades(Item target) {
        Map<ModifierId, Boolean> applicable = new HashMap<>();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            for (IDisplayModifierRecipe recipe : RecipeHelper.getJEIRecipes(server.registryAccess(),
                server.getRecipeManager(), TinkerRecipeTypes.TINKER_STATION.get(), IDisplayModifierRecipe.class)) {
                boolean acceptsTool = recipe.getToolWithoutModifier().stream().anyMatch(stack -> stack.is(target));
                applicable.merge(recipe.getModifier().getId(), acceptsTool, Boolean::logicalOr);
            }
        }
        return applicable;
    }
}
