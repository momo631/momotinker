package com.momosensei.momotinker.Modifiers.modifiers.dragon_mithril;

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

import javax.annotation.Nonnull;


public class DragonMasonry extends momomodifier {
    public DragonMasonry() {
    }
    public static final ResourceLocation dragon_masonry_int = Momotinker.getResource("dragon_masonry_int");
    public static final ResourceLocation dragon_masonry_max_int = Momotinker.getResource("dragon_masonry_max_int");
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(dragon_masonry_int);
        tool.getPersistentData().remove(dragon_masonry_max_int);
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
        if (maxValue > data.getInt(dragon_masonry_max_int)) {
            data.putInt(dragon_masonry_max_int, maxValue);
        }
        data.putInt(dragon_masonry_int, data.getInt(dragon_masonry_max_int) - tool.getVolatileData().getSlots(SlotType.UPGRADE));
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        volatileData.setSlots(SlotType.UPGRADE, volatileData.getSlots(SlotType.UPGRADE) / 2);
    }
    @Override
    public float getMeleeDamage(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity living =context.getLivingTarget();
        if (living instanceof Monster monster){
            monster.addEffect(new MobEffectInstance(MomotinkerEffects.Stiffening.get(), 10, 19));
            return damage * (1f + tool.getPersistentData().getInt(dragon_masonry_int)*0.2f);
        }else return damage * (1f + tool.getPersistentData().getInt(dragon_masonry_int)*0.1f);
    }
}