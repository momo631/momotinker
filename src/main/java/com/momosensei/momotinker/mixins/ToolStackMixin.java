package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.Modifiers.hook.SlotTrackerHook;
import com.momosensei.momotinker.data.SlotTrackerState;
import com.momosensei.momotinker.register.MomotinkerHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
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
            SlotTrackerHook hook = entry.getHook(MomotinkerHook.SLOT_TRACKER);
            if (hook != MomotinkerHook.SLOT_TRACKER.getDefaultInstance() && hook.getTrackedSlot() != null) {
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
            SlotTrackerHook hook = entry.getHook(MomotinkerHook.SLOT_TRACKER);
            if (hook == MomotinkerHook.SLOT_TRACKER.getDefaultInstance()) continue;
            SlotType slot = hook.getTrackedSlot();
            if (slot == null) continue;
            int max = maxMap.getOrDefault(slot, 0);
            hook.onRebuildEnd(self, entry, max);
        }
        SlotTrackerState.TRACKING.remove();
        SlotTrackerState.MAX_BY_SLOT.remove();
    }

    @Inject(method = "rebuildStats", at = @At("RETURN"), remap = false)
    private void onRebuildEnd(CallbackInfo ci) {
        ToolStack self = (ToolStack)(Object)this;

        if (FINAL_REBUILD_DONE.get()) {
            FINAL_REBUILD_DONE.remove();
            return;
        }

        boolean hasTracker = false;
        for (ModifierEntry entry : self.getModifierList()) {
            SlotTrackerHook hook = entry.getHook(MomotinkerHook.SLOT_TRACKER);
            if (hook != MomotinkerHook.SLOT_TRACKER.getDefaultInstance()
                    && hook.getTrackedSlot() != null) {
                hasTracker = true;
                break;
            }
        }
        if (!hasTracker) return;
        FINAL_REBUILD_DONE.set(true);
        self.rebuildStats();
    }
}