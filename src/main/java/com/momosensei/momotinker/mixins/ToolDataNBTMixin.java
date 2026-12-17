package com.momosensei.momotinker.mixins;

import com.momosensei.momotinker.data.SlotTrackerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;

import java.util.Map;

@Mixin(ToolDataNBT.class)
public class ToolDataNBTMixin {

    @Inject(method = "setSlots", at = @At("HEAD"), remap = false)
    private void onSetSlots(SlotType type, int value, CallbackInfo ci) {
        if (!SlotTrackerState.TRACKING.get()) return;

        ModDataNBT self = (ModDataNBT)(Object)this;
        int before = self.getSlots(type);

        Map<SlotType, Integer> maxMap = SlotTrackerState.MAX_BY_SLOT.get();
        int currentMax = maxMap.getOrDefault(type, 0);
        if (before > currentMax) {
            maxMap.put(type, before);
        }

        if (value > before && value > currentMax) {
            maxMap.put(type, value);
        }
    }
}
