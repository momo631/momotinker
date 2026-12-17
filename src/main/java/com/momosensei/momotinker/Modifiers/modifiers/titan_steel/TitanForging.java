package com.momosensei.momotinker.Modifiers.modifiers.titan_steel;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;


public class TitanForging extends momomodifier {
    public TitanForging() {
    }
    public static final ResourceLocation titan_forging_int = Momotinker.getResource("titan_forging_int");
    public static final ResourceLocation titan_forging_max_int = Momotinker.getResource("titan_forging_max_int");
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(titan_forging_int);
        tool.getPersistentData().remove(titan_forging_max_int);
        return null;
    }
    @Override
    public int getPriority() {
        return 0;
    }
    @Override
    public SlotType getTrackedSlot() {
        return SlotType.UPGRADE;
    }
    @Override
    public void onRebuildEnd(IToolStackView tool, ModifierEntry modifier, int maxValue) {
        ModDataNBT data = tool.getPersistentData();
        if (maxValue > data.getInt(titan_forging_max_int)) {
            data.putInt(titan_forging_max_int, maxValue);
        }
        data.putInt(titan_forging_int, data.getInt(titan_forging_max_int) - tool.getVolatileData().getSlots(SlotType.UPGRADE));
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        volatileData.setSlots(SlotType.UPGRADE,volatileData.getSlots(SlotType.UPGRADE) / 2);
    }
    @Override
    public float getMeleeDamage(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity living =context.getLivingTarget();
        if (living instanceof Monster monster){
            monster.addEffect(new MobEffectInstance(MomotinkerEffects.GravityIncreases.get(), 60, 0));
            return damage * (1f + tool.getPersistentData().getInt(titan_forging_int)*0.1f);
        }
        return damage;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ModDataNBT data = (ModDataNBT) context.getPersistentData();
        int a = data.getInt(titan_forging_int);
        if (a > 0) {
            ToolStats.DURABILITY.multiply(builder, Math.pow(1.1, a));
            ToolStats.ATTACK_SPEED.multiply(builder, Math.pow(1.1, a));
            ToolStats.ATTACK_DAMAGE.multiply(builder, Math.pow(1.1, a));
            ToolStats.ACCURACY.multiply(builder, Math.pow(1.1, a));
            ToolStats.DRAW_SPEED.multiply(builder, Math.pow(1.1, a));
            ToolStats.VELOCITY.multiply(builder, Math.pow(1.1, a));
            ToolStats.MINING_SPEED.multiply(builder, Math.pow(1.1, a));
            ToolStats.ARMOR.multiply(builder, Math.pow(1.1, a));
            ToolStats.ARMOR_TOUGHNESS.multiply(builder, Math.pow(1.1, a));
            ToolStats.PROJECTILE_DAMAGE.multiply(builder, Math.pow(1.1, a));
            ToolStats.KNOCKBACK_RESISTANCE.multiply(builder, Math.pow(1.1, a));
            ToolStats.BLOCK_AMOUNT.multiply(builder, Math.pow(1.1, a));
            ToolStats.BLOCK_ANGLE.multiply(builder, Math.pow(1.1, a));
        }
    }
}