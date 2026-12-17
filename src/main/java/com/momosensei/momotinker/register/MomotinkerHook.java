package com.momosensei.momotinker.register;

import com.momosensei.momotinker.Modifiers.hook.SlotTrackerHook;
import com.momosensei.momotinker.Modifiers.hook.SweepAttackModifierHook;
import com.momosensei.momotinker.Modifiers.hook.TemporaryAttackModifierHook;
import com.momosensei.momotinker.Momotinker;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.module.ModuleHook;

public class MomotinkerHook {
    public static final ModuleHook<SweepAttackModifierHook> SWEEP_ATTACK = ModifierHooks.register(Momotinker.getResource("sweep_attack"), SweepAttackModifierHook.class, SweepAttackModifierHook.AllMerger::new, new SweepAttackModifierHook(){});
    public static final ModuleHook<TemporaryAttackModifierHook> TEMPORARY_ATTACK = ModifierHooks.register(Momotinker.getResource("temporary_attack"), TemporaryAttackModifierHook.class, TemporaryAttackModifierHook.FirstMerger::new, new TemporaryAttackModifierHook() {});
    public static final ModuleHook<SlotTrackerHook> SLOT_TRACKER = ModifierHooks.register(Momotinker.getResource("slot_tracker"), SlotTrackerHook.class, SlotTrackerHook.AllMerger::new, new SlotTrackerHook() {});

}
