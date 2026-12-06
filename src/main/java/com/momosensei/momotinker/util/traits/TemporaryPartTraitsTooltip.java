package com.momosensei.momotinker.util.traits;

import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public final class TemporaryPartTraitsTooltip {
    private TemporaryPartTraitsTooltip() {}

    public static Component inactiveName(IToolStackView tool, ModifierEntry entry, RegistryAccess access) {
        return entry.getModifier().getDisplayName(tool, entry, access).copy()
                .withStyle(ChatFormatting.GRAY, ChatFormatting.STRIKETHROUGH);
    }
}
