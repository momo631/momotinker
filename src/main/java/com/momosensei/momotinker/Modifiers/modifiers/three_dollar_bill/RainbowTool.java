package com.momosensei.momotinker.Modifiers.modifiers.three_dollar_bill;

import com.momosensei.momotinker.Modifiers.hook.TemporaryAttackModifierHook;
import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerHook;
import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackCache;
import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

import javax.annotation.Nullable;


public class RainbowTool extends momomodifier implements TemporaryAttackModifierHook {
    public RainbowTool() {
    }
    public static final ResourceLocation rainbow_tool_time = Momotinker.getResource("rainbow_tool_time");

    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, MomotinkerHook.TEMPORARY_ATTACK);
    }

    @Override
    public TemporaryAttackOptions getTemporaryAttackOptions(IToolStackView tool, ModifierEntry modifier, Player player) {
        return new TemporaryAttackOptions(null, modifier.getLevel(), false, false, rainbow_tool_time);
    }
    @Override
    public @Nullable Component onRemoved(IToolStackView iToolStackView, Modifier modifier) {
        iToolStackView.getPersistentData().remove(rainbow_tool_time);
        TemporaryAttackCache.clear(iToolStackView.getPersistentData(), modifier.getId());
        return null;
    }
    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide) return;
        ModDataNBT data = tool.getPersistentData();
        int remaining = data.getInt(rainbow_tool_time);
        if (remaining <= 1) {
            TemporaryAttackCache.clear(data, modifier.getId());
            data.putInt(rainbow_tool_time, 140);
        } else {
            data.putInt(rainbow_tool_time, remaining - 1);
        }
    }
}