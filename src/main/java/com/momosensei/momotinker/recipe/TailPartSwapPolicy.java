package com.momosensei.momotinker.recipe;

import com.momosensei.momotinker.register.MomotinkerTools;
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Set;

public final class TailPartSwapPolicy {
    private static final Set<Item> TOOLS = Set.of(
            MomotinkerTools.laevateinn.get()
    );

    private TailPartSwapPolicy() {}

    public static boolean appliesTo(IToolStackView tool) {
        return tool!=null && TOOLS.contains(tool.getItem());
    }

    public static int partIndex(int partCount, int inputSlot) {
        if (inputSlot < 0 || inputSlot >= 5 || inputSlot >= partCount) {
            return -1;
        }
        return partCount - 1 - inputSlot;
    }
}
