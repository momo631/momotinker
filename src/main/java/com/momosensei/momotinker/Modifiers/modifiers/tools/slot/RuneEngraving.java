package com.momosensei.momotinker.Modifiers.modifiers.tools.slot;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.register.MomotinkerItem;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierTraitHook;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;


public class RuneEngraving extends momomodifier {
    public RuneEngraving() {
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.DURABILITY.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.ATTACK_SPEED.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.ATTACK_DAMAGE.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.ACCURACY.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.DRAW_SPEED.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.VELOCITY.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.MINING_SPEED.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.ARMOR.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.ARMOR_TOUGHNESS.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.PROJECTILE_DAMAGE.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.KNOCKBACK_RESISTANCE.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.BLOCK_AMOUNT.multiply(builder,Math.pow(0.75,modifier.getLevel()));
        ToolStats.BLOCK_ANGLE.multiply(builder,Math.pow(0.75,modifier.getLevel()));
    }
    @Override
    public int getPriority() {
        return 1;
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        if (isRuneTool(context)) {
            volatileData.addSlots(SlotType.UPGRADE, modifier.getLevel() * 2);
            volatileData.addSlots(SlotType.ABILITY, modifier.getLevel() * 2);
            volatileData.addSlots(SlotType.DEFENSE, modifier.getLevel() * 2);
            for (ModifierEntry entry : context.getModifierList()) {
                if (entry.getModifier() != modifier.getModifier()) {
                    entry.getHook(ModifierHooks.VOLATILE_DATA).addVolatileData(context, modifier, volatileData);
                }
            }
        } else {
            volatileData.addSlots(SlotType.UPGRADE, modifier.getLevel());
            volatileData.addSlots(SlotType.ABILITY, modifier.getLevel());
            volatileData.addSlots(SlotType.DEFENSE, modifier.getLevel());
        }
    }
    private boolean isRuneTool(IToolContext tool) {
        ResourceLocation titan_steel = MomotinkerItem.titan_steel.getId();
        ResourceLocation dragon_mithril = MomotinkerItem.dragon_mithril.getId();
        MaterialNBT materials = tool.getMaterials();
        boolean a = false;
        boolean b = false;
        boolean c = false;
        for (int i = 0; i < materials.size(); i++) {
            MaterialVariant variant = materials.get(i);
            ResourceLocation r = variant.getVariant().getId();
            if (r.equals(titan_steel)) {
                a = true;
            }
            if (r.equals(dragon_mithril)) {
                b = true;
            }
        }
        if (tool.getModifierLevel(MomotinkerModifiers.rune_engraving.getId())>=3){
            c = true;
        }
        return a && b && c;
    }
    @Override
    public void addTraits(IToolContext context, ModifierEntry modifier, ModifierTraitHook.TraitBuilder builder, boolean firstEncounter) {
        if (isDamascusTool(context)) {
            for (ModifierEntry entry : context.getModifierList()) {
                if (entry.getModifier() != modifier.getModifier() && firstEncounter) {
                    builder.add(entry.getId(), 2);
                }
            }
        }
    }
    private boolean isDamascusTool(IToolContext tool) {
        ResourceLocation titan_steel = MomotinkerItem.titan_steel.getId();
        ResourceLocation dragon_mithril = MomotinkerItem.dragon_mithril.getId();
        MaterialNBT materials = tool.getMaterials();
        int a = 0;
            for (int i = 0; i < materials.size() - 1; i++) {
                ResourceLocation r1 = materials.get(i).getVariant().getId();
                ResourceLocation r2 = materials.get(i + 1).getVariant().getId();
                if ((r1.equals(titan_steel) && r2.equals(dragon_mithril))
                        || (r1.equals(dragon_mithril) && r2.equals(titan_steel))) {
                    a += 1;
                }
            }
        return a >= 2 && tool.getModifierLevel(MomotinkerModifiers.rune_engraving.getId())>=5;
    }
    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifierEntry, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (isRuneTool(tool)) {
            tooltip.add(Component.translatable("modifier.momotinker.tooltip.rune_engraving1").withStyle(ChatFormatting.BLUE));
        }
        if (isDamascusTool(tool)) {
            tooltip.add(Component.translatable("modifier.momotinker.tooltip.rune_engraving2").withStyle(ChatFormatting.AQUA));
        }
    }
}