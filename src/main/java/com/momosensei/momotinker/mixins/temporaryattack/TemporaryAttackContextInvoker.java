package com.momosensei.momotinker.mixins.temporaryattack;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;

@Mixin(value = ToolAttackContext.class, remap = false)
public interface TemporaryAttackContextInvoker {
    @Invoker("<init>")
    static ToolAttackContext momotinker$newContext(LivingEntity attacker, Player player,
            InteractionHand hand, EquipmentSlot slot, Projectile projectile, Entity target,
            LivingEntity livingTarget, float baseDamage, float baseKnockback, float cooldown,
            float criticalModifier, boolean extraAttack, SoundEvent sound) {
        throw new AssertionError("Mixin constructor invoker was not applied");
    }
}
