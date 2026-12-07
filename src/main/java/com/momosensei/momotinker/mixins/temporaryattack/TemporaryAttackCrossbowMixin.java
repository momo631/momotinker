package com.momosensei.momotinker.mixins.temporaryattack;

import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackSupport;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;

@Mixin(value = ModifiableCrossbowItem.class, remap = false)
public abstract class TemporaryAttackCrossbowMixin {
    @Inject(method = "fireCrossbow(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraft/world/entity/LivingEntity;ZLnet/minecraft/world/InteractionHand;Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At("HEAD"), cancellable = true)
    private static void momotinker$temporaryAttack(IToolStackView tool, LivingEntity living, boolean creative,
                                             InteractionHand hand, CompoundTag heldAmmo, CallbackInfo ci) {
        if (!(living instanceof Player player)) {
            return;
        }
        TemporaryAttackSupport.PreparedAttack attack = TemporaryAttackSupport.prepare(tool, player);
        if (attack == null) {
            return;
        }
        ToolStack temporary = attack.tool();
        TemporaryAttackSupport.run(player, Util.getSlotType(hand), tool, attack, () -> {
            ModifiableCrossbowItem.fireCrossbow(temporary, living, creative, hand, heldAmmo.copy());
            if (!temporary.getPersistentData().contains(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO)) {
                tool.getPersistentData().remove(ModifiableCrossbowItem.KEY_CROSSBOW_AMMO);
            }
            return null;
        });
        ci.cancel();
    }

    @Redirect(method = "fireCrossbow(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;Lnet/minecraft/world/entity/LivingEntity;ZLnet/minecraft/world/InteractionHand;Lnet/minecraft/nbt/CompoundTag;)V",
            at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/library/tools/helper/ToolDamageUtil;damageAnimated(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)Z"),
            require = 1)
    private static boolean momotinker$damageOriginal(IToolStackView tool, int amount,
                                                     LivingEntity entity, InteractionHand hand) {
        return TemporaryAttackSupport.damageNormalUse(tool, amount, entity, hand);
    }
}
