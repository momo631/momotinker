package com.momosensei.momotinker.mixins;


import com.momosensei.momotinker.Items.tool.laevateinn.LaevateinnDynamicLight;
import com.momosensei.momotinker.test.testa.post.PostEffectPipelines;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = LevelRenderer.class)
public abstract class MixinLevelRenderer {

    @Inject(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("RETURN"), cancellable = true)
    private static void momotinker$heldLight(BlockAndTintGetter level, BlockState state, BlockPos pos,
                                            CallbackInfoReturnable<Integer> cir) {
        int vanilla = cir.getReturnValueI();
        int lit = LaevateinnDynamicLight.apply(pos, vanilla);
        if (lit != vanilla) cir.setReturnValue(lit);
    }

    @Inject(method = "renderLevel",
            at = @At(
                    //value = "FIELD",
                    //target = "Lnet/minecraft/client/renderer/LevelRenderer;transparencyChain:Lnet/minecraft/client/renderer/PostChain;",
                    //ordinal = 0

                    value = "CONSTANT",
                    args = { "stringValue=particles" }

            ))
    private void markRendered(CallbackInfo cbi){
        PostEffectPipelines.active();
    }


}
