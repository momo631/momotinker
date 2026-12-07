package com.momosensei.momotinker.mixins.temporaryattack;

import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackSupport;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(value = ToolAttackUtil.class, remap = false)
public abstract class TemporaryAttackMeleeMixin {
    @Inject(method = "performAttack", at = @At("HEAD"), cancellable = true)
    private static void momotinker$temporaryAttack(IToolStackView tool, ToolAttackContext context,
                                             CallbackInfoReturnable<Boolean> cir) {
        Player player = context.getPlayerAttacker();
        if (player == null || context.getProjectile() != null
                || context.getSlotType().getType() != EquipmentSlot.Type.HAND) {
            return;
        }
        TemporaryAttackSupport.PreparedAttack attack = TemporaryAttackSupport.prepare(tool, player);
        if (attack == null) {
            return;
        }
        ToolStack temporary = attack.tool();
        ToolAttackContext copied = TemporaryAttackSupport.copyContext(tool, temporary, context);
        cir.setReturnValue(TemporaryAttackSupport.run(player, context.getSlotType(), tool, attack,
                () -> ToolAttackUtil.performAttack(temporary, copied)));
    }

    @Redirect(method = "performAttack", at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/library/tools/helper/ToolDamageUtil;damageAnimated(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)Z"),
            require = 1)
    private static boolean momotinker$damageOriginal(IToolStackView tool, int amount,
                                                     LivingEntity entity, EquipmentSlot slot) {
        return TemporaryAttackSupport.damageNormalUse(tool, amount, entity, slot);
    }
}
