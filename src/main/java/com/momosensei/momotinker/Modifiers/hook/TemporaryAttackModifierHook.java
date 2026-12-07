package com.momosensei.momotinker.Modifiers.hook;

import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackOptions;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.Collection;

public interface TemporaryAttackModifierHook {
    @Nullable
    default TemporaryAttackOptions getTemporaryAttackOptions(IToolStackView tool, ModifierEntry modifier, Player player) {
        return null;
    }

    record FirstMerger(Collection<TemporaryAttackModifierHook> modules) implements TemporaryAttackModifierHook {
        @Override
        public TemporaryAttackOptions getTemporaryAttackOptions(IToolStackView tool, ModifierEntry modifier, Player player) {
            for (TemporaryAttackModifierHook module : modules) {
                TemporaryAttackOptions options = module.getTemporaryAttackOptions(tool, modifier, player);
                if (options != null) {
                    return options;
                }
            }
            return null;
        }
    }
}
