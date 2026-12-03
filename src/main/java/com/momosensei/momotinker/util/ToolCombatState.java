package com.momosensei.momotinker.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public final class ToolCombatState {
    private final ResourceLocation key;
    private final int durationSeconds;

    public ToolCombatState(ResourceLocation key, int durationSeconds) {
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("durationSeconds must be positive");
        }
        this.key = key;
        this.durationSeconds = durationSeconds;
    }

    public static boolean onInventoryTick(IToolStackView tool, ResourceLocation timerKey,
                                          Entity entity, int durationSeconds) {
        if (!(entity instanceof ServerPlayer player)) return false;
        boolean held = isSameTool(player.getMainHandItem(), tool, timerKey)
                || isSameTool(player.getOffhandItem(), tool, timerKey);
        return new ToolCombatState(timerKey, durationSeconds)
                .tick(tool.getPersistentData(), entity.tickCount, held);
    }

    public static boolean onLivingHurt(LivingHurtEvent event, IToolStackView tool,
                                       ResourceLocation timerKey, int durationSeconds) {
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || event.getEntity().level().isClientSide) return false;
        ToolCombatState state = new ToolCombatState(timerKey, durationSeconds);
        boolean attackerRefreshed = state.refreshHands(attacker, tool);
        boolean victimRefreshed = state.refreshHands(event.getEntity(), tool);
        return attackerRefreshed || victimRefreshed;
    }

    private boolean refreshHands(Entity entity, IToolStackView tool) {
        if (!(entity instanceof Player player)) return false;
        boolean mainHandRefreshed = refreshStack(player.getMainHandItem(), tool);
        boolean offhandRefreshed = refreshStack(player.getOffhandItem(), tool);
        return mainHandRefreshed || offhandRefreshed;
    }

    private boolean refreshStack(ItemStack stack, IToolStackView tool) {
        if (stack.isEmpty() || !stack.is(tool.getItem())) return false;
        ToolStack.from(stack).getPersistentData().putInt(key, durationSeconds);
        return true;
    }

    private static boolean isSameTool(ItemStack stack, IToolStackView tool, ResourceLocation timerKey) {
        if (stack.isEmpty() || !stack.is(tool.getItem())) return false;
        ModDataNBT heldData = ToolStack.from(stack).getPersistentData();
        return heldData.get(timerKey, (heldTag, ignored) ->
                tool.getPersistentData().get(timerKey, (toolTag, name) -> heldTag == toolTag));
    }

    public boolean tick(ModDataNBT data, int holderTickCount) {
        return tick(data, holderTickCount, true);
    }

    public boolean tick(ModDataNBT data, int holderTickCount, boolean held) {
        int remaining = data.getInt(key);
        if (remaining <= 0) return false;
        if (holderTickCount % 20 == 0) {
            data.putInt(key, Math.max(0, remaining - (held ? 1 : 3)));
        }
        return true;
    }

    public void clear(ModDataNBT data) {
        data.remove(key);
    }
}
