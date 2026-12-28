package com.momosensei.momotinker.Modifiers.hook;

import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Collection;

public interface SlotRebuildHook {
    default SlotType getTrackedSlot(){ return null;}

    default void onRebuildEnd(IToolStackView tool, ModifierEntry modifier, int maxValue){};

    record AllMerger(Collection<SlotRebuildHook> modules) implements SlotRebuildHook {
        @Override
        public SlotType getTrackedSlot() {
            for (SlotRebuildHook m : modules) {
                SlotType s = m.getTrackedSlot();
                if (s != null) return s;
            }
            return null;
        }

        @Override
        public void onRebuildEnd(IToolStackView tool, ModifierEntry modifier, int maxValue) {
            modules.forEach(m -> m.onRebuildEnd(tool, modifier, maxValue));
        }
    }
}