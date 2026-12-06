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

/** Temporary overrides of material-part contributions, not upgrades or fixed tool traits. */
public final class TemporaryPartTraits {
    private static final ResourceLocation LEVELS = Momotinker.getResource("temporary_part_trait_levels");
    private static final ResourceLocation TRAITS = Momotinker.getResource("temporary_part_trait_entries");
    private static final ThreadLocal<Context> ACTIVE = new ThreadLocal<>();

    private record Context(int[] partLevels, CompoundTag traits, TraitLevelFunction function, double value) {}

    private TemporaryPartTraits() {}

    @FunctionalInterface
    public interface TraitLevelFunction {
        /**
         * originalTrait is this material part's ORIGINAL contribution, before merging or overrides.
         * -1 = original, 0 = no contribution, >0 = target level.
         * This function should be pure: do not mutate/rebuild the tool inside it.
         */
        int getLevel(double nbtValue, int partIndex, ModifierEntry originalTrait);
    }

    /**
     * Per-trait form, e.g. (value, index, original) -> original.getLevel() * 2.
     * Reads original material contributions via the same modules that normally build the tool.
     * Saves calculated results, not the callback; results survive ordinary rebuilds and NBT sync.
     * Call again when input NBT/materials change. Repeated calls never compound the multiplier.
     * Same-level and -1 results need no override. This replaces any previous per-part policy.
     */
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

    /** Restore CURRENT materials/upgrades. Stop update(), or return -1, to keep it restored. */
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

    /** Internal Mixin bridge, scoped only around tool trait collection. */
    public static void collect(ToolStack tool, ToolTraitHook hook, ToolDefinition definition,
                               MaterialNBT materials, ModifierBuilder builder) {
        int[] levels = tool.getPersistentData().get(LEVELS, CompoundTag::getIntArray);
        CompoundTag traits = tool.getPersistentData().get(TRAITS, CompoundTag::getCompound);
        Context context = levels.length == 0 && traits.isEmpty()
            ? null : new Context(levels, traits, null, 0);
        inContext(context, () -> hook.addTraits(definition, materials, builder));
    }

    /** Display-only: original traits with NO remaining contribution, including from upgrades. */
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

    /**
     * Display-only list. Keeps active entries/order intact and inserts disabled material traits
     * using vanilla TCon priority and original upgrades-before-traits tie ordering.
     * Never installs this list on the tool or runs modifier rebuild hooks.
     */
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

    /** Store by part, modifier ID AND source level (different modules may contribute the same ID). */
    private static void saveLevel(CompoundTag entries, int partIndex, ModifierEntry trait, int level) {
        String partKey = Integer.toString(partIndex);
        String traitKey = trait.getId().toString();
        CompoundTag part = entries.getCompound(partKey);
        CompoundTag byOriginalLevel = part.getCompound(traitKey);
        byOriginalLevel.putInt(Integer.toString(trait.getLevel()), level);
        part.put(traitKey, byOriginalLevel);
        entries.put(partKey, part);
    }

    /** Internal bridge used only by the two standard material trait modules. */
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
