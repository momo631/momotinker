package com.momosensei.momotinker.Modifiers.modifiers.tools.abilities;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import com.momosensei.momotinker.util.PenetratingDamage;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;


public class SurviveChance extends momomodifier {
    public SurviveChance() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingTick);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLoggedOut);
    }
    public static final String time = Momotinker.getResource("survive_chance_time").toString();
    public static final String goal = Momotinker.getResource("survive_chance_goal").toString();
    public static final String frequency = Momotinker.getResource("survive_chance_frequency").toString();
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Nullable
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.survive_chance");
    }
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.survive_desperate.getId())==0){
            return null;
        }
        return requirementsError(modifier);
    }
    
    private static void trigger(Player player, CompoundTag tag) {
        tag.putInt(time, 160);
        tag.putFloat(goal, (float) (player.getMaxHealth() * Math.pow(2, tag.getInt(frequency))));
    }

    private static void finish(CompoundTag tag) {
        tag.putInt(time, 0);
        tag.putFloat(goal, 0);
        tag.putInt(frequency, tag.getInt(frequency) + 1);
    }

    private static void clearAll(CompoundTag tag) {
        tag.remove(time);
        tag.remove(goal);
        tag.remove(frequency);
    }

    private static boolean hasModifier(Player player) {
        return getAllModifierlevel(player, MomotinkerModifiers.survive_chance.getId()) > 0;
    }

    private static void showCountdown(Player player, int ticks) {
        int seconds = (ticks + 19) / 20;
        Component text = Component.translatable("modifier.momotinker.tooltip.survive_chance1").append(seconds + "s").withStyle(ChatFormatting.GRAY);
        player.displayClientMessage(text, true);
    }

    @Override
    public void OnLivingHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        Entity source = event.getSource().getEntity();

        if (victim instanceof Player player
                && source != victim
                && hasModifier(player)
                && event.getAmount() >= player.getHealth()) {

            event.setAmount(0);
            player.setHealth(1);

            CompoundTag tag = player.getPersistentData();
            if (tag.getInt(time) == 0 && tag.getFloat(goal) == 0) {
                trigger(player, tag);
            }
            return;
        }

        if (source instanceof Player player
                && source != victim
                && hasModifier(player)) {

            CompoundTag tag = player.getPersistentData();
            if (tag.getInt(time) == 0 || event.getAmount() == 0) {
                return;
            }
            float remain = tag.getFloat(goal) - event.getAmount();
            if (remain <= 0) {
                finish(tag);
            } else {
                tag.putFloat(goal, remain);
            }
        }
    }

    @Override
    public void OnEntityDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        if (event.getEntity() instanceof Player player) {
            clearAll(player.getPersistentData());
        }
    }

    private void onPlayerLoggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            clearAll(event.getEntity().getPersistentData());
        }
    }

    private void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Player player)) return;

        CompoundTag tag = player.getPersistentData();
        int i = tag.getInt(time);

        if (i > 0) {
            showCountdown(player, i);
        }

        if (i > 0) {
            tag.putInt(time, i - 1);
        } else if (i < 0) {
            tag.putInt(time, 0);
        }

        if (i == 0 && tag.getFloat(goal) > 0) {
            PenetratingDamage.reflectionPenetratingDamage(player, player, tag.getFloat(goal));
            finish(tag);
        }
    }
}