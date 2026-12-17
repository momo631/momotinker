package com.momosensei.momotinker.register;

import com.momosensei.momotinker.Effects.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.momosensei.momotinker.Momotinker.MOD_ID;
public class MomotinkerEffects  {
    public static final DeferredRegister<MobEffect> EFFECT = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MOD_ID);

    //注册固定这个格式就行
    public static final RegistryObject<MobEffect> HongWen = EFFECT.register("hongwen", HongWen::new);
    public static final RegistryObject<MobEffect> None = EFFECT.register("none", None::new);
    public static final RegistryObject<MobEffect> End = EFFECT.register("end", End::new);
    public static final RegistryObject<MobEffect> BeSwallow = EFFECT.register("be_swallow",  BeSwallow::new);
    public static final RegistryObject<MobEffect> BeSwallowed = EFFECT.register("be_swallowed",  BeSwallowed::new);
    public static final RegistryObject<MobEffect> WildHeart = EFFECT.register("wild_heart",  WildHeart::new);
    public static final RegistryObject<MobEffect> LostSoul = EFFECT.register("lost_soul",  LostSoul::new);
    public static final RegistryObject<MobEffect> Arrogant = EFFECT.register("arrogant",  Arrogant::new);
    public static final RegistryObject<MobEffect> FallingPreparation = EFFECT.register("falling_preparation",  FallingPreparation::new);
    public static final RegistryObject<MobEffect> FallingStar = EFFECT.register("falling_star",  FallingStar::new);
    public static final RegistryObject<MobEffect> FlameBathArmor = EFFECT.register("flame_bath_armor",  FlameBathArmor::new);
    public static final RegistryObject<MobEffect> Censored = EFFECT.register("censored",  Censored::new);
    public static final RegistryObject<MobEffect> IncreaseAllAttributes = EFFECT.register("increase_all_attributes",  IncreaseAllAttributes::new);
    public static final RegistryObject<MobEffect> ReduceAllAttributes = EFFECT.register("reduce_all_attributes",  ReduceAllAttributes::new);
    public static final RegistryObject<MobEffect> Stiffening = EFFECT.register("stiffening",  Stiffening::new);
    public static final RegistryObject<MobEffect> GravityIncreases = EFFECT.register("gravity_increases",  GravityIncreases::new);
    public static final RegistryObject<MobEffect> C = EFFECT.register("c",  C::new);
}
