package com.momosensei.momotinker.util.traits;

import com.momosensei.momotinker.Momotinker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.build.ToolTraitHook;
import slimeknights.tconstruct.library.tools.helper.ModifierBuilder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.*;


public final class TemporaryPartTraits {
    private static final ResourceLocation LEVELS = Momotinker.getResource("temporary_part_trait_levels");
    private static final ResourceLocation TRAITS = Momotinker.getResource("temporary_part_trait_entries");
    private static final ThreadLocal<Context> ACTIVE = new ThreadLocal<>();

    private record Context(int[] partLevels, CompoundTag traits, TraitLevelFunction function, double value) {}

    private TemporaryPartTraits() {}

    @FunctionalInterface
    public interface TraitLevelFunction {
        int getLevel(double nbtValue, int partIndex, ModifierEntry originalTrait);
    }

    public static boolean update(ToolStack tool, ResourceLocation valueKey, TraitLevelFunction function) {
        Objects.requireNonNull(tool, "tool");
        Objects.requireNonNull(valueKey, "valueKey");
        Objects.requireNonNull(function, "function");
        double value = tool.getPersistentData().get(valueKey, CompoundTag::getDouble);
        CompoundTag entries = new CompoundTag();
        inContext(new Context(new int[0], entries, function, value), () ->
            tool.getDefinitionData().getHook(ToolHooks.TOOL_TRAITS)
                .addTraits(tool.getDefinition(), tool.getMaterials(), ModifierNBT.builder()));
        if (entries.isEmpty()) {
            return clear(tool);
        }
        if (!tool.getPersistentData().contains(LEVELS)
                && entries.equals(tool.getPersistentData().get(TRAITS, CompoundTag::getCompound))) {
            return false;
        }
        tool.getPersistentData().remove(LEVELS);
        tool.getPersistentData().put(TRAITS, entries);
        tool.rebuildStats();
        return true;
    }

    public static boolean clear(ToolStack tool) {
        Objects.requireNonNull(tool, "tool");
        if (!tool.getPersistentData().contains(LEVELS) && !tool.getPersistentData().contains(TRAITS)) {
            return false;
        }
        tool.getPersistentData().remove(LEVELS);
        tool.getPersistentData().remove(TRAITS);
        tool.rebuildStats();
        return true;
    }

    private static void inContext(Context context, Runnable action) {
        Context previous = ACTIVE.get();
        try {
            if (context == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(context);
            }
            action.run();
        } finally {
            if (previous == null) {
                ACTIVE.remove();
            } else {
                ACTIVE.set(previous);
            }
        }
    }

    public static void collect(ToolStack tool, ToolTraitHook hook, ToolDefinition definition,
                               MaterialNBT materials, ModifierBuilder builder) {
        int[] levels = tool.getPersistentData().get(LEVELS, CompoundTag::getIntArray);
        CompoundTag traits = tool.getPersistentData().get(TRAITS, CompoundTag::getCompound);
        Context context = levels.length == 0 && traits.isEmpty()
            ? null : new Context(levels, traits, null, 0);
        inContext(context, () -> hook.addTraits(definition, materials, builder));
    }

    public static List<ModifierEntry> getInactiveTraits(IToolStackView tool) {
        int[] levels = tool.getPersistentData().get(LEVELS, CompoundTag::getIntArray);
        CompoundTag traits = tool.getPersistentData().get(TRAITS, CompoundTag::getCompound);
        if (Arrays.stream(levels).noneMatch(level -> level == 0) && traits.isEmpty()) {
            return List.of();
        }
        ModifierNBT.Builder original = ModifierNBT.builder();
        inContext(null, () -> tool.getDefinitionData().getHook(ToolHooks.TOOL_TRAITS)
            .addTraits(tool.getDefinition(), tool.getMaterials(), original));
        List<ModifierEntry> inactive = new ArrayList<>();
        for (ModifierEntry entry : original.build().getModifiers()) {
            if (tool.getModifierLevel(entry.getId()) <= 0) {
                inactive.add(entry);
            }
        }
        return inactive;
    }

    public static List<ModifierEntry> getDisplayModifiers(IToolStackView tool) {
        List<ModifierEntry> inactive = getInactiveTraits(tool);
        if (inactive.isEmpty()) {
            return tool.getModifierList();
        }
        ModifierNBT.Builder baseline = ModifierNBT.builder();
        baseline.add(tool.getUpgrades());
        inContext(null, () -> tool.getDefinitionData().getHook(ToolHooks.TOOL_TRAITS)
            .addTraits(tool.getDefinition(), tool.getMaterials(), baseline));
        Map<ModifierId, Integer> ranks = new HashMap<>();
        List<ModifierEntry> original = baseline.build().getModifiers();
        for (int i = 0; i < original.size(); i++) {
            ranks.put(original.get(i).getId(), i);
        }
        List<ModifierEntry> display = new ArrayList<>(tool.getModifierList());
        for (ModifierEntry entry : inactive) {
            int priority = entry.getModifier().getPriority();
            int rank = ranks.getOrDefault(entry.getId(), Integer.MAX_VALUE);
            int insertAt = display.size();
            for (int i = 0; i < display.size(); i++) {
                ModifierEntry other = display.get(i);
                int otherPriority = other.getModifier().getPriority();
                Integer otherRank = ranks.get(other.getId());
                if (otherPriority < priority
                        || (otherPriority == priority && otherRank != null && otherRank > rank)) {
                    insertAt = i;
                    break;
                }
            }
            display.add(insertAt, entry);
        }
        return display;
    }

    public static boolean isCollectingOverrides() {
        return ACTIVE.get() != null;
    }

    private static void saveLevel(CompoundTag entries, int partIndex, ModifierEntry trait, int level) {
        String partKey = Integer.toString(partIndex);
        String traitKey = trait.getId().toString();
        CompoundTag part = entries.getCompound(partKey);
        CompoundTag byOriginalLevel = part.getCompound(traitKey);
        byOriginalLevel.putInt(Integer.toString(trait.getLevel()), level);
        part.put(traitKey, byOriginalLevel);
        entries.put(partKey, part);
    }

    public static void addPartTraits(ModifierBuilder builder, List<ModifierEntry> traits, int partIndex) {
        Context context = ACTIVE.get();
        for (ModifierEntry trait : traits) {
            int level = -1;
            if (context != null) {
                if (context.function() != null) {
                    level = Math.max(-1, context.function().getLevel(context.value(), partIndex, trait));
                    if (level >= 0 && level != trait.getLevel()) {
                        saveLevel(context.traits(), partIndex, trait, level);
                    }
                } else {
                    if (partIndex >= 0 && partIndex < context.partLevels().length) {
                        level = context.partLevels()[partIndex];
                    }
                    CompoundTag byOriginalLevel = context.traits()
                        .getCompound(Integer.toString(partIndex)).getCompound(trait.getId().toString());
                    String sourceLevel = Integer.toString(trait.getLevel());
                    if (byOriginalLevel.contains(sourceLevel, Tag.TAG_INT)) {
                        level = byOriginalLevel.getInt(sourceLevel);
                    }
                }
            }
            if (level < 0) {
                builder.add(trait);
            } else if (level > 0) {
                builder.add(trait.withLevel(level));
            }
        }
    }
}
