package com.momosensei.momotinker.util.temporaryattack;

import com.momosensei.momotinker.mixins.temporaryattack.TemporaryAttackContextInvoker;
import com.momosensei.momotinker.register.MomotinkerHook;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.*;
import java.util.function.Supplier;

public final class TemporaryAttackSupport {
    private static final ThreadLocal<Map<UUID, AttackState>> ACTIVE = ThreadLocal.withInitial(HashMap::new);

    private static final class AttackState {
        final IToolStackView original;
        final ItemStack originalStack;
        final ItemStack temporaryStack;
        final EquipmentSlot slot;
        final TemporaryAttackOptions options;
        boolean routingDamage;

        AttackState(IToolStackView original, ItemStack originalStack,
                    ItemStack temporaryStack, EquipmentSlot slot, TemporaryAttackOptions options) {
            this.options = options;
            this.original = original;
            this.originalStack = originalStack;
            this.temporaryStack = temporaryStack;
            this.slot = slot;
        }
    }

    private TemporaryAttackSupport() {
    }

    public record PreparedAttack(ToolStack tool, TemporaryAttackOptions options, CompoundTag baseline) {}

    public static PreparedAttack prepare(IToolStackView tool, Player player) {
        Map<UUID, AttackState> active = ACTIVE.get();
        boolean nested = active.containsKey(player.getUUID());
        if (active.isEmpty()) {
            ACTIVE.remove();
        }
        if (player.level().isClientSide || nested || TemporaryAttackUtil.isTemporaryAttack(player)
                || !(tool instanceof ToolStack original) || tool.isBroken()) {
            return null;
        }
        List<ModifierEntry> additions = new ArrayList<>();
        Set<String> cachedProviders = new HashSet<>();
        TemporaryAttackOptions settlement = null;
        for (ModifierEntry entry : tool.getModifierList()) {
            TemporaryAttackOptions options = entry.getHook(MomotinkerHook.TEMPORARY_ATTACK)
                    .getTemporaryAttackOptions(tool, entry, player);
            if (options != null) {
                if (settlement == null) {
                    settlement = options;
                }
                if (options.remainingTimeKey() == null) {
                    TemporaryAttackCache.clear(tool.getPersistentData(), entry.getId());
                    additions.addAll(TemporaryAttackUtil.selectRandomMaterialTraits(original, player.getRandom(), options));
                } else {
                    cachedProviders.add(entry.getId().toString());
                    CompoundTag signature = new CompoundTag();
                    signature.putString("provider", entry.getId().toString());
                    signature.putInt("provider_level", entry.getLevel());
                    signature.putString("definition", tool.getDefinition().getId().toString());
                    signature.put("materials", tool.getMaterials().serializeToNBT());
                    signature.put("upgrades", tool.getUpgrades().serializeToNBT());
                    signature.putInt("count", options.materialCount());
                    signature.putBoolean("temporary_durability", options.useTemporaryDurability());
                    signature.putBoolean("write_back", options.writeBackNbt());
                    if (options.materialTiers() != null) {
                        signature.putInt("min_tier", options.materialTiers().min());
                        signature.putInt("max_tier", options.materialTiers().max());
                    }
                    var traits = TemporaryAttackCache.resolve(tool.getPersistentData(),
                            options.remainingTimeKey(), signature, () -> {
                                ModifierNBT.Builder builder = ModifierNBT.builder();
                                TemporaryAttackUtil.selectRandomMaterialTraits(original, player.getRandom(), options)
                                        .forEach(builder::add);
                                return builder.build().serializeToNBT();
                            });
                    additions.addAll(ModifierNBT.readFromNBT(traits).getModifiers());
                }
            }
        }
        TemporaryAttackCache.retain(tool.getPersistentData(), cachedProviders);
        if (settlement == null) {
            return null;
        }
        ToolStack temporary = TemporaryAttackUtil.copyTool(tool);
        TemporaryAttackUtil.addModifiers(temporary, additions);
        return new PreparedAttack(temporary, settlement,
                settlement.writeBackNbt() ? temporary.createStack().getTag().copy() : null);
    }

    public static ToolAttackContext copyContext(IToolStackView original, ToolStack temporary,
                                                ToolAttackContext context) {
        Player player = context.getPlayerAttacker();
        float damageDelta = 0;
        float knockbackDelta = 0;
        if (player != null) {
            damageDelta = ToolAttackUtil.getToolAttribute(temporary, player, Attributes.ATTACK_DAMAGE,
                    temporary.getStats().get(ToolStats.ATTACK_DAMAGE))
                    - ToolAttackUtil.getToolAttribute(original, player, Attributes.ATTACK_DAMAGE,
                    original.getStats().get(ToolStats.ATTACK_DAMAGE));
            knockbackDelta = (ToolAttackUtil.getToolAttribute(temporary, player, Attributes.ATTACK_KNOCKBACK, 0)
                    - ToolAttackUtil.getToolAttribute(original, player, Attributes.ATTACK_KNOCKBACK, 0)) / 2;
        }
        return TemporaryAttackContextInvoker.momotinker$newContext(context.getAttacker(), player,
                context.getHand(), context.getSlotType(), context.getProjectile(), context.getTarget(),
                context.getLivingTarget(), context.getBaseDamage() + damageDelta,
                context.getBaseKnockback() + knockbackDelta, context.getCooldown(),
                context.getCriticalModifier(), context.isExtraAttack(), context.getSound());
    }

    public static <T> T run(Player player, EquipmentSlot slot, IToolStackView original,
                            PreparedAttack attack, Supplier<T> action) {
        Map<UUID, AttackState> active = ACTIVE.get();
        ItemStack held = player.getItemBySlot(slot);
        ItemStack temporaryStack = attack.tool().createStack();
        AttackState previous = active.put(player.getUUID(),
                new AttackState(original, held, temporaryStack, slot, attack.options()));
        try {
            player.setItemSlot(slot, temporaryStack);
            T result = action.get();
            if (attack.options().writeBackNbt()) {
                TemporaryAttackNbt.mergeChanges(attack.baseline(), temporaryStack.getOrCreateTag(),
                        held.getOrCreateTag());
            }
            return result;
        } finally {
            try {
                player.setItemSlot(slot, held);
            } finally {
                if (previous == null) {
                    active.remove(player.getUUID());
                } else {
                    active.put(player.getUUID(), previous);
                }
                if (active.isEmpty()) {
                    ACTIVE.remove();
                }
            }
        }
    }

    public static boolean damageNormalUse(IToolStackView tool, int amount,
                                          LivingEntity entity, EquipmentSlot slot) {
        Map<UUID, AttackState> active = ACTIVE.get();
        AttackState state = active.get(entity.getUUID());
        if (active.isEmpty()) {
            ACTIVE.remove();
        }
        if (state == null || state.routingDamage || state.slot != slot
                || !tool.isSameStack(state.temporaryStack)) {
            return ToolDamageUtil.damageAnimated(tool, amount, entity, slot);
        }
        ItemStack equipped = entity.getItemBySlot(slot);
        state.routingDamage = true;
        try {
            if (!state.options.useTemporaryDurability()) {
                entity.setItemSlot(slot, state.originalStack);
                return ToolDamageUtil.damageAnimated(state.original, amount, entity, slot);
            }
            if (amount <= 0 || tool.isBroken() || tool.isUnbreakable()
                    || !tool.hasTag(TinkerTags.Items.DURABILITY)) {
                return false;
            }
            for (ModifierEntry entry : tool.getModifierList()) {
                amount = entry.getHook(ModifierHooks.TOOL_DAMAGE).beforeDamageTool(
                        tool, entry, amount, entity, state.temporaryStack, ModifierId.EMPTY);
                if (amount <= 0) {
                    return false;
                }
            }
            entity.setItemSlot(slot, state.originalStack);
            boolean broken = ToolDamageUtil.directDamage(state.original, amount, entity, state.originalStack);
            if (broken) {
                entity.broadcastBreakEvent(slot);
            }
            return broken;
        } finally {
            try {
                entity.setItemSlot(slot, equipped);
            } finally {
                state.routingDamage = false;
            }
        }
    }

    public static boolean damageNormalUse(IToolStackView tool, int amount,
                                          LivingEntity entity, InteractionHand hand) {
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        return damageNormalUse(tool, amount, entity, slot);
    }
}
