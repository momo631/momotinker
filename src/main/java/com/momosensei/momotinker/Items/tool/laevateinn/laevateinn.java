package com.momosensei.momotinker.Items.tool.laevateinn;


import com.c2h6s.etstlib.entity.specialDamageSources.LegacyDamageSource;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.network.Channel;
import com.momosensei.momotinker.network.packet.HudCharge.LaevateinnChargingCharge;
import com.momosensei.momotinker.network.packet.HudCharge.LaevateinnStageCharge;
import com.momosensei.momotinker.register.MomotinkerTools;
import com.momosensei.momotinker.util.AttackUtil;
import com.momosensei.momotinker.util.ToolCombatState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipBuilder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.Util;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import static com.momosensei.momotinker.Modifiers.momomodifier.getMainHandTool;
import static com.momosensei.momotinker.Modifiers.momomodifier.getOffHandTool;
import static com.momosensei.momotinker.util.AttackUtil.getCooldownFunctionFloat;

public class laevateinn extends ModifiableItem {
    public laevateinn(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
        MinecraftForge.EVENT_BUS.addListener(this::OnLivingHurt);
    }
    public static final ResourceLocation laevateinn_stage = Momotinker.getResource("laevateinn_stage");
    public static final ResourceLocation laevateinn_charging = Momotinker.getResource("laevateinn_charging");
    public static final ResourceLocation laevateinn_charging_usage = Momotinker.getResource("laevateinn_charging_usage");
    private final ResourceLocation laevateinn_hurt_charging_cooldown = Momotinker.getResource("laevateinn_hurt_charging_cooldown");

    public static final ResourceLocation combat_status = Momotinker.getResource("combat_status");

    private final Map<ServerPlayer, HudSyncState> lastHudStates = new WeakHashMap<>();

    private record HudSyncState(int chargingAmount, boolean chargingUsage, int stageAmount) {}

    private void syncHudIfChanged(ServerPlayer player) {
        ItemStack source = player.getMainHandItem();
        if (!source.is(this)) {
            if (lastHudStates.remove(player) != null) {
                Channel.sendToPlayer(new LaevateinnChargingCharge(0, false), player);
                Channel.sendToPlayer(new LaevateinnStageCharge(0), player);
            }
            return;
        }
        ModDataNBT data = ToolStack.from(source).getPersistentData();
        float chargingPerc = Mth.clamp(data.getFloat(laevateinn_charging) / 400, 0, 1);
        boolean chargingUsage = data.getBoolean(laevateinn_charging_usage);
        int chargingAmount = Mth.clamp((int) (chargingPerc * 11), 0, 11);

        int stageAmount = Mth.clamp(3 - data.getInt(laevateinn_stage), 0, 3);
        float stagePerc = stageAmount / 3f;

        HudSyncState previous = lastHudStates.get(player);

        if (previous == null || previous.chargingAmount() != chargingAmount
                || previous.chargingUsage() != chargingUsage) {
            Channel.sendToPlayer(new LaevateinnChargingCharge(chargingPerc, chargingUsage), player);
        }
        if (previous == null || previous.stageAmount() != stageAmount) {
            Channel.sendToPlayer(new LaevateinnStageCharge(stagePerc), player);
        }
        lastHudStates.put(player, new HudSyncState(chargingAmount, chargingUsage, stageAmount));
    }

    private void OnLivingHurt(LivingHurtEvent event) {
        Entity a = event.getEntity();
        Entity b = event.getSource().getEntity();
        if (b instanceof Player player && a != null) {
            if (getMainHandTool(player, MomotinkerTools.laevateinn.get())){
                ToolStack tool = ToolStack.from(player.getItemBySlot(EquipmentSlot.MAINHAND));
                ToolCombatState.onLivingHurt(event, tool, combat_status, 20);
            }
            if (getOffHandTool(player, MomotinkerTools.laevateinn.get())){
                ToolStack tool = ToolStack.from(player.getItemBySlot(EquipmentSlot.OFFHAND));
                ToolCombatState.onLivingHurt(event, tool, combat_status, 20);
            }
        }
        if (a instanceof ServerPlayer player && b != null) {
            if (getMainHandTool(player, MomotinkerTools.laevateinn.get())){
                ToolStack tool = ToolStack.from(player.getItemBySlot(EquipmentSlot.MAINHAND));
                ToolCombatState.onLivingHurt(event, tool, combat_status, 20);
                playerHurtCharging(event,player,tool);
            }
            if (getOffHandTool(player, MomotinkerTools.laevateinn.get())){
                ToolStack tool = ToolStack.from(player.getItemBySlot(EquipmentSlot.OFFHAND));
                ToolCombatState.onLivingHurt(event, tool, combat_status, 20);
                playerHurtCharging(event,player,tool);
            }

        }
    }
    private void playerHurtCharging(LivingHurtEvent event,Player player,ToolStack tool) {
        ModDataNBT data = tool.getPersistentData();
        ToolCombatState.onLivingHurt(event, tool, combat_status, 20);

        boolean in_combat = data.getInt(combat_status) > 0;
        float charging = data.getFloat(laevateinn_charging);
        boolean charging_usage = data.getBoolean(laevateinn_charging_usage);
        if (in_combat && !charging_usage) {
            long gameTime = player.level().getGameTime();
            long nextChargeTime = data.get(laevateinn_hurt_charging_cooldown, CompoundTag::getLong);
            if (gameTime >= nextChargeTime) {
                data.putFloat(laevateinn_charging, charging + 20);
                data.put(laevateinn_hurt_charging_cooldown, LongTag.valueOf(gameTime + 10));
            }
        }
    }
    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        ToolStack tool = ToolStack.from(stack);
        ModDataNBT data = tool.getPersistentData();

        boolean in_combat = data.getInt(combat_status) > 0;
        float charging = data.getFloat(laevateinn_charging);
        boolean charging_usage = data.getBoolean(laevateinn_charging_usage);
        int stage = data.getInt(laevateinn_stage);
        float cooldownFunction = 0.2f + getCooldownFunctionFloat(player) * getCooldownFunctionFloat(player) * 0.8f;
        if (!charging_usage&&in_combat) {
            data.putFloat(laevateinn_charging, charging + 40 * cooldownFunction);
        }
        float damageMultiplier;
        int fireSeconds;
        switch (stage) {
            case 0 -> {
                damageMultiplier = 0.75f;
                fireSeconds = 160;
            }
            case 1 -> {
                damageMultiplier = 0.5f;
                fireSeconds = 120;
            }
            case 2 -> {
                damageMultiplier = 0.25f;
                fireSeconds = 80;
            }
            default -> {
                damageMultiplier = 0f;
                fireSeconds = 0;
            }
        }
        if (charging_usage) {
            data.putFloat(laevateinn_charging, charging - 80 * cooldownFunction);
            damageMultiplier *= 2F;
            fireSeconds *=2 ;
            if (charging == 0) {
                if (stage > 0) {
                    data.putInt(laevateinn_stage, stage - 1);
                    tool.rebuildStats();
                    damageMultiplier *= 1.5F;
                }
                data.putBoolean(laevateinn_charging_usage, false);
            }
        }
        float damage = AttackUtil.attackDamage(tool, player, target, () -> 1, false, damageMultiplier);
        if (stage<3) {
            target.invulnerableTime = 0;
            target.hurt(LegacyDamageSource.playerAttack(player).setFire().setBypassArmor(), damage+1);
            if (stage == 0) {
                target.invulnerableTime = 0;
                target.hurt(LegacyDamageSource.playerAttack(player).setExplosion().setBypassArmor().setBypassMagic(), damage+1);
                fireSeconds *= 2;
            }
            target.invulnerableTime = 0;
            target.setRemainingFireTicks(fireSeconds);
        }
        return super.onLeftClickEntity(stack, player, target);
    }
    
    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entity, int itemSlot, boolean isSelected) {
        InventoryTickModifierHook.heldInventoryTick(stack, worldIn, entity, itemSlot, isSelected);
        ToolStack tool = ToolStack.from(stack);
        ModDataNBT data = tool.getPersistentData();
        ToolCombatState.onInventoryTick(tool, combat_status, entity, 20);
        if (entity instanceof ServerPlayer player) {
            syncHudIfChanged(player);
            boolean in_combat = data.getInt(combat_status) > 0;
            float charging = data.getFloat(laevateinn_charging);
            boolean charging_usage = data.getBoolean(laevateinn_charging_usage);
            int stage = data.getInt(laevateinn_stage);
            if (stage == 0 && player.tickCount % 20 == 0) {
                List<LivingEntity> ls0 = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10));
                for (LivingEntity living : ls0) {
                    if (living != null && living != player) {
                        double length = living.position().subtract(player.position()).length() + 1;
                        int i = (int) Mth.clamp(Math.floor(4 * (10 / length)) * 10, 40, 300);
                        living.setRemainingFireTicks(i);
                        float damageMultiplier = (float) Mth.clamp(1 - (length / 10), 0.1f, 1f);
                        float damage = tool.getStats().get(ToolStats.ATTACK_DAMAGE)+1;
                        AttackUtil.attackEntity(tool, player, InteractionHand.MAIN_HAND, living, ()->1, true, Util.getSlotType(InteractionHand.MAIN_HAND), damage, damageMultiplier,false, true, true,false);
                    }
                }
                player.setRemainingFireTicks(300);
                player.hurt(new LegacyDamageSource(player.level.damageSources().onFire()).setBypassArmor().setBypassMagic().setBypassInvulnerableTime(), player.getMaxHealth() * 0.2f);
            }
            if (in_combat) {
                if (charging < 400 && !charging_usage) {
                    data.putFloat(laevateinn_charging, charging + 1);
                } else if (charging > 0 && charging_usage) {
                    if (stage==0) {
                        data.putFloat(laevateinn_charging, charging - 2);
                    }else {
                        data.putFloat(laevateinn_charging, charging - 5);
                    }
                }
                if (charging == 0 && stage == 0) {
                    data.putBoolean(laevateinn_charging_usage, false);
                }
            } else {
                data.putBoolean(laevateinn_charging_usage, false);
                data.putFloat(laevateinn_charging, 200);
                data.putInt(laevateinn_stage, 3);
            }
            if (charging < 0) {
                data.putFloat(laevateinn_charging, 0);
            }
            if (charging > 400) {
                data.putFloat(laevateinn_charging, 400);
            }
            if (stage < 0) {
                data.putInt(laevateinn_stage, 0);
            }

//            TemporaryPartTraits.update(
//                    tool,
//                    laevateinn_stage,
//                    (value, partIndex, originalTrait) -> {
//                        value = stage;
//                        int originalLevel = originalTrait.getLevel();
//                        switch ((int) value) {
//                            case 0 -> {
//                                return switch (partIndex + 1) {
//                                    case 1 -> originalLevel * 8;
//                                    case 2, 3 -> originalLevel * 2;
//                                    default -> 0;
//                                };
//                            }
//                            case 1 -> {
//                                return switch (partIndex + 1) {
//                                    case 1 -> originalLevel * 4;
//                                    case 2, 3, 4 -> -1;
//                                    default -> 0;
//                                };
//                            }
//                            case 2 -> {
//                                return switch (partIndex + 1) {
//                                    case 1 -> originalLevel * 2;
//                                    case 2, 3, 4, 5 -> -1;
//                                    default -> 0;
//                                };
//                            }
//                            default -> {
//                                return -1;
//                            }
//                        }
//                    }
//            );
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!checkOffHand(player) || ToolStack.from(stack).isBroken()) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
        return oldStack == newStack && !newStack.isEmpty() && super.canContinueUsing(oldStack, newStack);
    }

    @Override
    public boolean onDroppedByPlayer(ItemStack stack, Player player) {
        boolean allowed = super.onDroppedByPlayer(stack, player);
        if (allowed && player.isUsingItem() && player.getUseItem() == stack) {
            player.stopUsingItem();
        }
        return allowed;
    }
    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        ItemStack held = living.getItemInHand(living.getUsedItemHand());
        if (stack.isEmpty() || held != stack) {
            return held;
        }
        ItemStack retval = super.finishUsingItem(stack, level, living);
        if (!level.isClientSide) {
            ToolStack tool = ToolStack.from(stack);
            ModDataNBT data = tool.getPersistentData();
            if (data.getFloat(laevateinn_charging) == 400
                    ||(data.getFloat(laevateinn_charging) >= 200&&data.getInt(laevateinn_stage)==0)) {
                data.putBoolean(laevateinn_charging_usage, true);
            }
            if (living instanceof ServerPlayer player) {
                syncHudIfChanged(player);
            }
        }
        return retval;
    }

    public int getUseDuration(ItemStack stack) {
        return 1;
    }
    @Override
    public @NotNull UseAnim getUseAnimation(ItemStack stack) {
        return ModifierUtil.blockWhileCharging(ToolStack.from(stack), UseAnim.TOOT_HORN);
    }

    public boolean canAttackBlock(BlockState blockState, Level level, BlockPos blockPos, Player player) {
        return !player.isCreative();
    }
    public static boolean checkOffHand(Player player){
        return player!=null&& !player.hasItemInSlot(EquipmentSlot.OFFHAND);
    }
    public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        tooltips = this.getStats(tool, player, tooltips, key, tooltipFlag);
        return tooltips;
    }
    public List<Component> getStats(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        TooltipBuilder builder = new TooltipBuilder(tool, tooltips);
        if (tool.hasTag(TinkerTags.Items.DURABILITY)) {
            builder.add(ToolStats.DURABILITY);
        }
        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            builder.add(ToolStats.ATTACK_DAMAGE);
            builder.add(ToolStats.ATTACK_SPEED);
        }
        builder.addAllFreeSlots();
        Iterator var7 = tool.getModifierList().iterator();
        while(var7.hasNext()) {
            ModifierEntry entry = (ModifierEntry)var7.next();
            entry.getHook(ModifierHooks.TOOLTIP).addTooltip(tool, entry, player, tooltips, key, tooltipFlag);
        }
        return tooltips;
    }
}