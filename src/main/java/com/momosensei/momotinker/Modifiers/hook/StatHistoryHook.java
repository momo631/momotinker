package com.momosensei.momotinker.Modifiers.hook;

import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

public interface StatHistoryHook {
    default ResourceLocation getHistoryKey() { return null; }

    default void onStatsBuilt(IToolStackView tool, ModifierEntry modifier) {}

    record AllMerger(Collection<StatHistoryHook> modules) implements StatHistoryHook {
        @Override
        public ResourceLocation getHistoryKey() {
            for (StatHistoryHook m : modules) {
                ResourceLocation key = m.getHistoryKey();
                if (key != null) return key;
            }
            return null;
        }

        @Override
        public void onStatsBuilt(IToolStackView tool, ModifierEntry modifier) {
            modules.forEach(m -> m.onStatsBuilt(tool, modifier));
        }
    }
}
