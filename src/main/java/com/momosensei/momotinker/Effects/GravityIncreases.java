package com.momosensei.momotinker.Effects;

import com.momosensei.momotinker.register.MomotinkerEffects;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;

public class GravityIncreases extends StaticEffect{
    public GravityIncreases() {
        super(MobEffectCategory.HARMFUL, 16769263);
        super.addAttributeModifier(ForgeMod.ENTITY_GRAVITY.get(),"02F61769-0A6D-F679-2A13-B7F10F309969",2f, AttributeModifier.Operation.MULTIPLY_TOTAL);
        MinecraftForge.EVENT_BUS.addListener(this::RemoveMobEffect);
    }
    @Override
    public boolean isDurationEffectTick(int pDuration, int pAmplifier) {
        return true;
    }
    public @NotNull String getDescriptionId () {
        return "effect.momotinker.gravity_increases";
    }

//    @Override
//    public void applyEffectTick(LivingEntity living, int amplifier) {
//        int vy2 = (int) Math.pow(living.getDeltaMovement().y, 2);
//        if (!living.isNoGravity()) {
//            double newY = living.getDeltaMovement().y - 0.4 * (1 + amplifier);
//            living.setDeltaMovement(living.getDeltaMovement().x, Math.min(-0.4,newY), living.getDeltaMovement().z);
//            living.fallDistance = living.fallDistance + vy2;
//        }
//    }

    private void RemoveMobEffect(MobEffectEvent.Remove event) {
        if (event.getEffect()==MomotinkerEffects.GravityIncreases.get()){
            event.setCanceled(true);
        }
    }
}
