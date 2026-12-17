package com.momosensei.momotinker.data;

import slimeknights.tconstruct.library.tools.SlotType;

import java.util.HashMap;
import java.util.Map;

public class SlotTrackerState {
    public static final ThreadLocal<Map<SlotType, Integer>> MAX_BY_SLOT = ThreadLocal.withInitial(HashMap::new);
    public static final ThreadLocal<Boolean> TRACKING = ThreadLocal.withInitial(() -> false);

}
