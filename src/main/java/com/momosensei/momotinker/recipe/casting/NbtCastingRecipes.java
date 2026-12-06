package com.momosensei.momotinker.recipe.casting;

import com.momosensei.momotinker.Momotinker;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;

/** Automatic MOD-bus registration; no changes to the mod constructor or TCon sources needed. */
@Mod.EventBusSubscriber(modid = "momotinker", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NbtCastingRecipes {
    private NbtCastingRecipes() {}

    @SubscribeEvent
    public static void registerSerializers(RegisterEvent event) {
        event.register(Registries.RECIPE_SERIALIZER, helper -> {
            helper.register(Momotinker.getResource("table_nbt_part_swapping"),
                LoadableRecipeSerializer.of(NbtPartSwapCastingRecipe.CONDITIONAL_LOADER,
                    TinkerRecipeTypes.CASTING_TABLE));
            helper.register(Momotinker.getResource("basin_nbt_part_swapping"),
                LoadableRecipeSerializer.of(NbtPartSwapCastingRecipe.CONDITIONAL_LOADER,
                    TinkerRecipeTypes.CASTING_BASIN));
        });
    }
}
