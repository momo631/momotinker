package com.momosensei.momotinker.Modifiers.modifiers.titan_steel;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerEffects;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.*;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Collection;
import java.util.List;


public class TitanBlessing extends momomodifier {
    public TitanBlessing() {
        MinecraftForge.EVENT_BUS.addListener(this::MobEffectEvent);
    }
    public static final ResourceLocation titan_blessing_int = Momotinker.getResource("titan_blessing_int");
    public static final ResourceLocation titan_blessing_max_int = Momotinker.getResource("titan_blessing_max_int");
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(titan_blessing_int);
        tool.getPersistentData().remove(titan_blessing_max_int);
        return null;
    }
    @Override
    public int getPriority() {
        return 0;
    }
    @Override
    public SlotType getTrackedSlot() {
        return SlotType.DEFENSE;
    }
    @Override
    public void onRebuildEnd(IToolStackView tool, ModifierEntry modifier, int maxValue) {
        ModDataNBT data = tool.getPersistentData();
        if (maxValue > data.getInt(titan_blessing_max_int)) {
            data.putInt(titan_blessing_max_int, maxValue);
        }
        data.putInt(titan_blessing_int, data.getInt(titan_blessing_max_int) - tool.getVolatileData().getSlots(SlotType.DEFENSE));
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        volatileData.setSlots(SlotType.DEFENSE, volatileData.getSlots(SlotType.DEFENSE) / 2);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        ModDataNBT data = tool.getPersistentData();
        boolean a = false;
        if (entity instanceof Player player) {
            for (ItemStack stack1 : player.getInventory().armor) {
                if (stack1.getItem() instanceof ModifiableArmorItem && stack1 == stack) {
                    a = true;
                    List<Mob> ls0 = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(6));
                    for (Mob mob : ls0) {
                        if (mob != null) {
                            int duration = (mob instanceof Monster) ? 60: 20;
                            int amplifier = (mob instanceof Monster) ? 4: 0;
                            mob.addEffect(new MobEffectInstance(MomotinkerEffects.GravityIncreases.get(), duration, amplifier));
                        }
                    }
                }
            }
            if (a&&data.getInt(titan_blessing_int)>10) {
                Collection<MobEffectInstance> harmEffect = entity.getActiveEffects();
                for (int i = 0; i < harmEffect.size(); i++) {
                    MobEffectInstance effect = harmEffect.stream().toList().get(i);
                    MobEffect mobEffect = effect.getEffect();
                    if (mobEffect.getCategory() != MobEffectCategory.BENEFICIAL) {
                        entity.removeEffect(mobEffect);
                    }
                }
            }
        }
    }
    public void MobEffectEvent(MobEffectEvent.Applicable event) {
        LivingEntity living = event.getEntity();
        if (living instanceof Player player && getArmorModifierlevel(player, MomotinkerModifiers.titan_blessing.getId()) > 0) {
            for (ItemStack stack : player.getInventory().armor) {
                if (stack.getItem() instanceof ModifiableArmorItem) {
                    ToolStack tool = ToolStack.from(stack);
                    if (tool.getModifierLevel(MomotinkerModifiers.titan_blessing.getId())>0&&tool.getPersistentData().getInt(titan_blessing_int)>10) {
                        if (!event.getEffectInstance().getEffect().isBeneficial()) {
                            event.setResult(Event.Result.DENY);
                        }
                    }
                }
            }
        }
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ModDataNBT data = (ModDataNBT) context.getPersistentData();
        int a = data.getInt(titan_blessing_int);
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