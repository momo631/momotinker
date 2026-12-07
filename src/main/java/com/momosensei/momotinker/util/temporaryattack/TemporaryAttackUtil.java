package com.momosensei.momotinker.util.temporaryattack;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.materials.IMaterialRegistry;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.*;

public final class TemporaryAttackUtil {
    private static final ThreadLocal<Set<UUID>> ACTIVE_ATTACKERS = ThreadLocal.withInitial(HashSet::new);

    private TemporaryAttackUtil() {
    }

    public static boolean isTemporaryAttack(Player player) {
        Set<UUID> active = ACTIVE_ATTACKERS.get();
        boolean result = active.contains(player.getUUID());
        if (active.isEmpty()) {
            ACTIVE_ATTACKERS.remove();
        }
        return result;
    }

    public static ToolStack copyTool(IToolStackView original) {
        Objects.requireNonNull(original, "original");
        if (original instanceof ToolStack tool) {
            return tool.copy();
        }
        throw new IllegalArgumentException("A ToolStack is required to copy the complete tool NBT");
    }

    public static ToolStack copyWithRandomMaterialTraits(IToolStackView original, RandomSource random) {
        ToolStack temporary = copyTool(original);
        addRandomMaterialTraits(temporary, random);
        return temporary;
    }

    public static List<ModifierEntry> addRandomMaterialTraits(ToolStack temporary, RandomSource random) {
        return addRandomMaterialTraits(temporary, random, TemporaryAttackOptions.DEFAULT);
    }

    public static List<ModifierEntry> addRandomMaterialTraits(ToolStack temporary, RandomSource random,
                                                             TemporaryAttackOptions options) {
        List<ModifierEntry> selected = selectRandomMaterialTraits(temporary, random, options);
        addModifiers(temporary, selected);
        return selected;
    }

    static List<ModifierEntry> selectRandomMaterialTraits(ToolStack temporary, RandomSource random,
                                                         TemporaryAttackOptions options) {
        Objects.requireNonNull(random, "random");
        Objects.requireNonNull(options, "options");
        if (options.materialCount() == 0) {
            return List.of();
        }
        List<MaterialStatsId> parts = ToolMaterialHook.stats(temporary.getDefinition());
        if (parts.isEmpty()) {
            return List.of();
        }
        IMaterialRegistry registry = MaterialRegistry.getInstance();
        List<List<ModifierEntry>> candidates = new ArrayList<>();
        for (IMaterial material : registry.getVisibleMaterials()) {
            if (options.materialTiers() != null && !options.materialTiers().contains(material.getTier())) {
                continue;
            }
            List<ModifierEntry> traits = new ArrayList<>();
            for (MaterialStatsId statType : parts) {
                if (registry.getMaterialStats(material.getIdentifier(), statType).isEmpty()) {
                    continue;
                }
                traits.addAll(registry.getTraits(material.getIdentifier(), statType));
            }
            if (!traits.isEmpty()) {
                candidates.add(traits);
            }
        }
        if (candidates.isEmpty()) {
            return List.of();
        }
        List<ModifierEntry> selected = new ArrayList<>();
        for (int i = 0; i < options.materialCount(); i++) {
            selected.addAll(candidates.get(random.nextInt(candidates.size())));
        }
        return List.copyOf(selected);
    }

    static void addModifiers(ToolStack temporary, List<ModifierEntry> additions) {
        if (additions.isEmpty()) {
            return;
        }
        ModifierNBT.Builder builder = ModifierNBT.builder();
        for (ModifierEntry entry : temporary.getUpgrades().getModifiers()) {
            builder.add(entry);
        }
        for (ModifierEntry entry : additions) {
            builder.add(entry);
        }
        temporary.setUpgrades(builder.build());
    }
}
