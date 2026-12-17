package com.momosensei.momotinker.Modifiers.modifiers.titan_steel;

import com.momosensei.momotinker.Modifiers.momomodifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;


public class SecretOfGround extends momomodifier {
    public SecretOfGround() {
    }
    @Override
    public int getPriority() {
        return 2;
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        volatileData.setSlots(SlotType.ABILITY, (int) Math.floor(Math.pow(0.8,modifier.getLevel())*volatileData.getSlots(SlotType.ABILITY)));
        volatileData.addSlots(SlotType.DEFENSE, modifier.getLevel() * 2);
        volatileData.addSlots(SlotType.UPGRADE, modifier.getLevel() * 2);
    }
}