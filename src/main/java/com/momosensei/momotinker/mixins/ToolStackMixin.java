package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.Modifiers.hook.SlotRebuildHook;
import com.momosensei.momotinker.Modifiers.hook.StatHistoryHook;
import com.momosensei.momotinker.data.SlotTrackerState;
import com.momosensei.momotinker.register.MomotinkerHook;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.StatsNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.HashMap;
import java.util.Map;

@Mixin(ToolStack.class)
public class ToolStackMixin {
    @Unique
    private static final ThreadLocal<Boolean> FINAL_REBUILD_DONE = ThreadLocal.withInitial(() -> false);
    @Inject(method = "rebuildStats", at = @At("HEAD"), remap = false)
    private void onRebuildStart(CallbackInfo ci) {
        ToolStack self = (ToolStack)(Object)this;
        boolean found = false;
        for (ModifierEntry entry : self.getModifierList()) {
            SlotRebuildHook hook = entry.getHook(MomotinkerHook.SLOT_REBUILD);
            if (hook != MomotinkerHook.SLOT_REBUILD.getDefaultInstance() && hook.getTrackedSlot() != null) {
                found = true;
                break;
            }
        }
        SlotTrackerState.TRACKING.set(found);
        if (found) {
            SlotTrackerState.MAX_BY_SLOT.set(new HashMap<>());
        }
    }

    @Inject(
            method = "rebuildStats",
            at = @At(
                    value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/tools/nbt/ToolStack;setVolatileModData(Lslimeknights/tconstruct/library/tools/nbt/ToolDataNBT;)V",
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void afterSetVolatileModData(CallbackInfo ci) {
        if (!SlotTrackerState.TRACKING.get()) return;
        ToolStack self = (ToolStack)(Object)this;
        Map<SlotType, Integer> maxMap = SlotTrackerState.MAX_BY_SLOT.get();
        for (ModifierEntry entry : self.getModifierList()) {
            SlotRebuildHook hook = entry.getHook(MomotinkerHook.SLOT_REBUILD);
            if (hook == MomotinkerHook.SLOT_REBUILD.getDefaultInstance()) continue;
            SlotType slot = hook.getTrackedSlot();
            if (slot == null) continue;
            int max = maxMap.getOrDefault(slot, 0);
            hook.onRebuildEnd(self, entry, max);
        }
        SlotTrackerState.TRACKING.remove();
        SlotTrackerState.MAX_BY_SLOT.remove();
    }
    @ModifyArg(
            method = "rebuildStats",
            at = @At(value = "INVOKE",
                    target = "Lslimeknights/tconstruct/library/tools/nbt/ToolStack;setStats(Lslimeknights/tconstruct/library/tools/nbt/StatsNBT;)V"),
            index = 0,
            remap = false
    )
    private StatsNBT enforceHistoryMax(StatsNBT proposed) {
        ToolStack self = (ToolStack)(Object)this;
        CompoundTag proposedTag = proposed.serializeToNBT();

        for (ModifierEntry entry : self.getModifierList()) {
            StatHistoryHook hook = entry.getHook(MomotinkerHook.STAT_HISTORY);
            if (hook == MomotinkerHook.STAT_HISTORY.getDefaultInstance()
                    || hook.getHistoryKey() == null) continue;

            CompoundTag history = self.getPersistentData().getCompound(hook.getHistoryKey());
            if (history.isEmpty()) continue;

            for (String key : proposedTag.getAllKeys()) {
                if (!proposedTag.contains(key, Tag.TAG_ANY_NUMERIC)) continue;
                if (!history.contains(key, Tag.TAG_ANY_NUMERIC)) continue;

                double historyMax = history.getDouble(key);
                if (proposedTag.getDouble(key) < historyMax) {
                    proposedTag.putDouble(key, historyMax);
                }
            }
        }

        return StatsNBT.readFromNBT(proposedTag);
    }
    @Inject(method = "rebuildStats", at = @At("RETURN"), remap = false)
    private void onRebuildEnd(CallbackInfo ci) {
        ToolStack self = (ToolStack)(Object)this;

        if (FINAL_REBUILD_DONE.get()) {
            FINAL_REBUILD_DONE.remove();
            return;
        }
        boolean hasAnyTracker = false;
        for (ModifierEntry entry : self.getModifierList()) {
            if (entry.getHook(MomotinkerHook.SLOT_REBUILD) != MomotinkerHook.SLOT_REBUILD.getDefaultInstance()
                    || (entry.getHook(MomotinkerHook.STAT_HISTORY) != MomotinkerHook.STAT_HISTORY.getDefaultInstance()
                    && entry.getHook(MomotinkerHook.STAT_HISTORY).getHistoryKey() != null)) {
                hasAnyTracker = true;
                break;
            }
        }
        if (!hasAnyTracker) return;
        for (ModifierEntry entry : self.getModifierList()) {
            StatHistoryHook hook = entry.getHook(MomotinkerHook.STAT_HISTORY);
            if (hook != MomotinkerHook.STAT_HISTORY.getDefaultInstance()
                    && hook.getHistoryKey() != null) {
                hook.onStatsBuilt(self, entry);
            }
        }
        FINAL_REBUILD_DONE.set(true);
        self.rebuildStats();
    }
}