package com.momosensei.momotinker.mixins.temporaryattack;

import com.momosensei.momotinker.util.temporaryattack.TemporaryAttackSupport;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableBowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.Util;

@Mixin(ModifiableBowItem.class)
public abstract class TemporaryAttackBowMixin {
    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void momotinker$temporaryAttack(ItemStack bow, Level level, LivingEntity living,
                                      int timeLeft, CallbackInfo ci) {
        if (!(living instanceof Player player)) {
            return;
        }
        ToolStack original = ToolStack.from(bow);
        TemporaryAttackSupport.PreparedAttack attack = TemporaryAttackSupport.prepare(original, player);
        if (attack == null) {
            return;
        }
        ToolStack temporary = attack.tool();
        TemporaryAttackSupport.run(player, Util.getSlotType(living.getUsedItemHand()), original, attack, () -> {
            ((ModifiableBowItem) (Object) this).releaseUsing(temporary.createStack(), level, living, timeLeft);
            return null;
        });
        ci.cancel();
    }

    @Redirect(method = "releaseUsing", at = @At(value = "INVOKE", target =
            "Lslimeknights/tconstruct/library/tools/helper/ToolDamageUtil;damageAnimated(Lslimeknights/tconstruct/library/tools/nbt/IToolStackView;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)Z",
            remap = false), require = 1)
    private boolean momotinker$damageOriginal(IToolStackView tool, int amount,
                                              LivingEntity entity, InteractionHand hand) {
        return TemporaryAttackSupport.damageNormalUse(tool, amount, entity, hand);
    }
}
