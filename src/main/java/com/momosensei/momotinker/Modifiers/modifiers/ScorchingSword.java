package com.momosensei.momotinker.Modifiers.modifiers;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolMaterialHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nonnull;
import java.util.List;


public class ScorchingSword extends momomodifier {
    public ScorchingSword() {
    }
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.scorching_sword");
    }

    @Override
    public @NotNull List<ModifierEntry> displayModifiers(ModifierEntry entry) {
        return List.of(new ModifierEntry(MomotinkerModifiers.legendary_sword.getId(), 1));
    }

    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.legendary_sword.getId()) > 0 ){
            return requirementsError(modifier);
        }
        return null;
    }
    @Override
    public float getRepairFactor(IToolStackView tool, ModifierEntry entry, float factor) {
        return factor * 0.5f;
    }
    @Override
    public float getMeleeDamage(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity living =context.getLivingTarget();
        if (living!=null&&context.getAttacker() instanceof Player player){
            if (living.isOnFire()){
                living.invulnerableTime=0;
                living.hurt(player.level.damageSources().onFire(), damage * 0.2f * modifier.getLevel());
                living.invulnerableTime=0;
            }
            living.setRemainingFireTicks(60 + modifier.getLevel() * 20);
        }
        return damage;
    }
    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifierEntry, @org.jetbrains.annotations.Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (modifierEntry.getLevel() >= 5 && tool.isBroken() && ToolMaterialHook.stats(tool.getDefinition()).size() == 5 && tool.getMaterials().size() == 5) {
            tooltip.add(Component.translatable("modifier.momotinker.tooltip.scorching_sword1").withStyle(ChatFormatting.GRAY));
        }
    }
}