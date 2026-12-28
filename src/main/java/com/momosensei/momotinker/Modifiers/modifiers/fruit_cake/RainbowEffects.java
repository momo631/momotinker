package com.momosensei.momotinker.Modifiers.modifiers.fruit_cake;

import com.momosensei.momotinker.Modifiers.hook.TemporaryAttackModifierHook;
import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.register.MomotinkerHook;
import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackOptions;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;


public class RainbowEffects extends momomodifier implements TemporaryAttackModifierHook {
    public RainbowEffects() {
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, MomotinkerHook.TEMPORARY_ATTACK);
    }

    @Override
    public TemporaryAttackOptions getTemporaryAttackOptions(IToolStackView tool, ModifierEntry modifier, Player player) {
        return new TemporaryAttackOptions(null, modifier.getLevel(), false, false);
    }

}