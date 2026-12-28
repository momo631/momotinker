package com.momosensei.momotinker.Modifiers.modifiers.tools.abilities;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import com.momosensei.momotinker.util.ChunkLoadManager;
import com.momosensei.momotinker.util.PenetratingDamage;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;


public class SurviveDesperate extends momomodifier {
    public SurviveDesperate() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingTickEvent);
        MinecraftForge.EVENT_BUS.addListener(this::onWorldTick);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLoggedOut);
    }
    public static final String time = Momotinker.getResource("survive_desperate_time").toString();
    public static final String goal = Momotinker.getResource("survive_desperate_goal").toString();
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Nullable
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.survive_desperate");
    }
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.survive_chance.getId())==0){
            return null;
        }
        return requirementsError(modifier);
    }
    private static void bindGoal(LivingEntity target, Player player) {
        player.getPersistentData().putUUID(goal, target.getUUID());
        ChunkLoadManager.startForceLoadingForEntity(target, target.level().dimension());
    }

    private static LivingEntity getGoalTarget(Player player) {
        CompoundTag nbt = player.getPersistentData();
        if (player.level() instanceof ServerLevel serverLevel && nbt.hasUUID(goal)) {
            Entity entity = serverLevel.getEntity(nbt.getUUID(goal));
            if (entity instanceof LivingEntity living) {
                return living;
            }
        }
        return null;
    }

    private static void clearPlayerState(Player player) {
        CompoundTag tag = player.getPersistentData();
        LivingEntity target = getGoalTarget(player);
        if (target != null) {
            ChunkLoadManager.stopForceLoadingForEntity(target, target.level().dimension());
        }
        tag.putInt(time, 0);
        tag.remove(goal);
    }

    private static void showCountdown(Player player, int ticks) {
        int seconds = (ticks + 19) / 20;
        Component text = Component.translatable("modifier.momotinker.tooltip.survive_desperate1").append(seconds + "s").withStyle(ChatFormatting.GRAY);
        player.displayClientMessage(text, true);
    }

    @Override
    public void OnLivingHurt(LivingHurtEvent event) {
        LivingEntity a = event.getEntity();
        Entity b = event.getSource().getEntity();
        if (a instanceof Player player
                && b != a
                && b instanceof LivingEntity attacker
                && getAllModifierlevel(player, MomotinkerModifiers.survive_desperate.getId()) > 0
                && event.getAmount() >= player.getHealth()) {

            event.setAmount(0);
            player.setHealth(1);

            CompoundTag tag = player.getPersistentData();
            if (tag.getInt(time) == 0 && !tag.hasUUID(goal)) {
                tag.putInt(time, 320);
                bindGoal(attacker, player);
            }
        }
    }

    @Override
    public void OnEntityDeath(LivingDeathEvent event) {
        LivingEntity a = event.getEntity();
        if (event.isCanceled()) return;
        if (!(a.level() instanceof ServerLevel serverLevel)) return;

        if (a instanceof Player player) {
            clearPlayerState(player);
        }

        for (Player player : serverLevel.players()) {
            CompoundTag tag = player.getPersistentData();
            if (tag.hasUUID(goal) && tag.getUUID(goal).equals(a.getUUID())) {
                tag.putInt(time, 0);
                tag.remove(goal);
            }
        }
        ChunkLoadManager.stopForceLoadingForEntity(a, a.level().dimension());
    }

    private void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            clearPlayerState(event.getEntity());
        }
    }

    private void onLivingTickEvent(LivingEvent.LivingTickEvent event) {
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

        LivingEntity target = getGoalTarget(player);
        if (i == 0 && tag.hasUUID(goal) && target != null && target.isAlive()) {
            PenetratingDamage.reflectionPenetratingDamage(player, player, player.getMaxHealth() * 2f);
            clearPlayerState(player);
        }
    }

    private void onWorldTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide) return;
        if (!(event.level instanceof ServerLevel level)) return;

        for (Player player : level.players()) {
            CompoundTag tag = player.getPersistentData();
            if (tag.getInt(time) <= 0 || !tag.hasUUID(goal)) continue;
            if (getGoalTarget(player) == null) {
                Entity raw = level.getEntity(tag.getUUID(goal));
                if (raw instanceof LivingEntity living) {
                    ChunkLoadManager.startForceLoadingForEntity(living, living.level().dimension());
                }
            }
        }
    }
}