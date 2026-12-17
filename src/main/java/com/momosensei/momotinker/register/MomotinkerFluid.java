package com.momosensei.momotinker.register;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.object.FluidObject;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.momosensei.momotinker.Momotinker.MOD_ID;
import static slimeknights.tconstruct.fluids.block.BurningLiquidBlock.createBurning;

public class MomotinkerFluid{
    public static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(MOD_ID);
    protected static Map<FluidObject<ForgeFlowingFluid>,Boolean> FLUID_MAP = new HashMap<>();
    public static Set<FluidObject<ForgeFlowingFluid>> getFluids(){
        return FLUID_MAP.keySet();
    }
    public static Map<FluidObject<ForgeFlowingFluid>,Boolean> getFluidMap(){
        return FLUID_MAP;
    }

    /// register FLUIDS<br/>
    /// name 名字<br/>
    /// temp 温度<br/>
    /// lightLevel 光照等级<br/>
    /// burnTime 燃烧时间<br/>
    /// damage 接触伤害<br/>
    /// gas 如果是ture则变成倒过来的桶
    private static FluidObject<ForgeFlowingFluid> registerHotBurning(FluidDeferredRegister register,String name,int temp,int lightLevel,int burnTime,float damage,boolean gas){
        FluidObject<ForgeFlowingFluid> object = register.register(name).type(hot(name,temp,gas)).bucket().block(createBurning(MapColor.COLOR_GRAY,lightLevel,burnTime,damage)).commonTag().flowing();
        FLUID_MAP.put(object,gas);
        return object;
    }
    private static FluidObject<ForgeFlowingFluid> registerFluid(FluidDeferredRegister register, String name, int temp, Function<Supplier<? extends FlowingFluid>, LiquidBlock> blockFunction, boolean gas){
        FluidObject<ForgeFlowingFluid> object = register.register(name).type(hot(name,temp,gas)).bucket().block(blockFunction).commonTag().flowing();
        FLUID_MAP.put(object,gas);
        return object;
    }
    private static FluidType.Properties hot(String name,int Temp,boolean gas) {
        return FluidType.Properties.create().density(gas?-2000:2000).viscosity(10000).temperature(Temp)
                .descriptionId("fluid."+ MOD_ID+"."+name)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .motionScale(0.0023333333333333335D)
                .canSwim(false).canDrown(false)
                .pathType(BlockPathTypes.LAVA).adjacentPathType(null);
    }
    public static final FluidObject<ForgeFlowingFluid> molten_laomo = registerHotBurning(FLUIDS,"molten_laomo", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_arriving_at_the_other_shore = registerHotBurning(FLUIDS,"molten_arriving_at_the_other_shore", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_spirit_visage = registerHotBurning(FLUIDS,"molten_spirit_visage", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_heartsteel = registerHotBurning(FLUIDS,"molten_heartsteel", 1500,14,18,4f,false);

    public static final FluidObject<ForgeFlowingFluid> molten_gluttony_core = registerHotBurning(FLUIDS,"molten_gluttony_core", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_greedy_contract = registerHotBurning(FLUIDS,"molten_greedy_contract", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_lust_mirror = registerHotBurning(FLUIDS,"molten_lust_mirror", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_arrogance_proof = registerHotBurning(FLUIDS,"molten_arrogance_proof", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_rage_stone_statue = registerHotBurning(FLUIDS,"molten_rage_stone_statue", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_lazy_grail = registerHotBurning(FLUIDS,"molten_lazy_grail", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_jealous_notes = registerHotBurning(FLUIDS,"molten_jealous_notes", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_compassion_mask = registerHotBurning(FLUIDS,"molten_compassion_mask", 1500,14,18,4f,false);

    public static final FluidObject<ForgeFlowingFluid> molten_interdimensional_crystal = registerHotBurning(FLUIDS,"molten_interdimensional_crystal", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_dimensional_prism = registerHotBurning(FLUIDS,"molten_dimensional_prism", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_dim_dark_gold = registerHotBurning(FLUIDS,"molten_dim_dark_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_stained_blood_gold = registerHotBurning(FLUIDS,"molten_stained_blood_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_starry_mysterious_gold = registerHotBurning(FLUIDS,"molten_starry_mysterious_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_devouring_demon_gold = registerHotBurning(FLUIDS,"molten_devouring_demon_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_nihilism = registerHotBurning(FLUIDS,"molten_nihilism", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_meteor_nucleus = registerHotBurning(FLUIDS,"molten_meteor_nucleus", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_ashen_platinum = registerHotBurning(FLUIDS,"molten_ashen_platinum", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_hadal_platinum = registerHotBurning(FLUIDS,"molten_hadal_platinum", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_stellar_core_platinum = registerHotBurning(FLUIDS,"molten_stellar_core_platinum", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_crystallized_platinum = registerHotBurning(FLUIDS,"molten_crystallized_platinum", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_living_platinum = registerHotBurning(FLUIDS,"molten_living_platinum", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_twilight_purple_gold = registerHotBurning(FLUIDS,"molten_twilight_purple_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_timetrace_purple_gold = registerHotBurning(FLUIDS,"molten_timetrace_purple_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_reversetime_purple_gold = registerHotBurning(FLUIDS,"molten_reversetime_purple_gold", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_rhythm_slime = registerHotBurning(FLUIDS,"molten_rhythm_slime", 1500,14,18,4f,false);

    public static final FluidObject<ForgeFlowingFluid> molten_immortal_weiqi = registerHotBurning(FLUIDS,"molten_immortal_weiqi", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_mountain_river_paintings = registerHotBurning(FLUIDS,"molten_mountain_river_paintings", 1500,14,18,4f,false);

    public static final FluidObject<ForgeFlowingFluid> molten_dragon_mithril = registerHotBurning(FLUIDS,"molten_dragon_mithril", 1500,14,18,4f,false);
    public static final FluidObject<ForgeFlowingFluid> molten_titan_steel = registerHotBurning(FLUIDS,"molten_titan_steel", 1500,14,18,4f,false);

}
