package com.momosensei.momotinker.Modifiers.modifiers.tools.abilities;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;


public class BottomRoad extends momomodifier {
    public BottomRoad() {
    }
    public static final ResourceLocation bottom_road_list = Momotinker.getResource("bottom_road_list");
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(bottom_road_list);
        return null;
    }
    @Nullable
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.bottom_road");
    }
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.bottom_no_road.getId())==0){
            return null;
        }
        return requirementsError(modifier);
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.DURABILITY.multiply(builder,0.75);
        ToolStats.ATTACK_SPEED.multiply(builder,0.75);
        ToolStats.ATTACK_DAMAGE.multiply(builder,0.75);
        ToolStats.ACCURACY.multiply(builder,0.75);
        ToolStats.DRAW_SPEED.multiply(builder,0.75);
        ToolStats.VELOCITY.multiply(builder,0.75);
        ToolStats.MINING_SPEED.multiply(builder,0.75);
        ToolStats.ARMOR.multiply(builder,0.75);
        ToolStats.ARMOR_TOUGHNESS.multiply(builder,0.75);
        ToolStats.PROJECTILE_DAMAGE.multiply(builder,0.75);
        ToolStats.KNOCKBACK_RESISTANCE.multiply(builder,0.75);
        ToolStats.BLOCK_AMOUNT.multiply(builder,0.75);
        ToolStats.BLOCK_ANGLE.multiply(builder,0.75);
    }
    @Override
    public ResourceLocation getHistoryKey() {
        return bottom_road_list;
    }
    @Override
    public void onStatsBuilt(IToolStackView tool, ModifierEntry modifier) {
        CompoundTag currentStats = tool.getStats().serializeToNBT();
        CompoundTag history = tool.getPersistentData().getCompound(bottom_road_list);

        boolean updated = false;
        for (String key : currentStats.getAllKeys()) {
            if (!currentStats.contains(key, Tag.TAG_ANY_NUMERIC)) continue;

            double current = currentStats.getDouble(key);
            double historyMax = history.getDouble(key);

            if (current > historyMax) {
                history.putDouble(key, current);
                updated = true;
            }
        }

        if (updated) {
            tool.getPersistentData().put(bottom_road_list, history);
        }
    }
}