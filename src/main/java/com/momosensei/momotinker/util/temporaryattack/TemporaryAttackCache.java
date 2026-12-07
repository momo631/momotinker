package com.momosensei.momotinker.util.temporaryattack;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

import java.util.Set;
import java.util.function.Supplier;

public final class TemporaryAttackCache {
    public static final ResourceLocation CACHE_KEY = new ResourceLocation("momotinker", "temporary_attack_cache");

    private TemporaryAttackCache() {}

    public static ListTag resolve(ModDataNBT data, ResourceLocation remainingTimeKey,
                                  CompoundTag signature, Supplier<ListTag> draw) {
        CompoundTag expected = signature.copy();
        expected.putString("remaining_time_key", remainingTimeKey.toString());
        String provider = signature.contains("provider", Tag.TAG_STRING)
                ? signature.getString("provider") : remainingTimeKey.toString();
        CompoundTag providers = data.get(CACHE_KEY, CompoundTag::getCompound);
        CompoundTag cached = providers.getCompound(provider);
        if (data.get(remainingTimeKey, CompoundTag::getLong) > 0
                && expected.equals(cached.getCompound("signature"))
                && cached.contains("traits", Tag.TAG_LIST)) {
            return cached.getList("traits", Tag.TAG_COMPOUND).copy();
        }
        ListTag selected = draw.get();
        CompoundTag replacement = new CompoundTag();
        replacement.put("signature", expected);
        replacement.put("traits", selected.copy());
        providers.put(provider, replacement);
        data.put(CACHE_KEY, providers);
        return selected;
    }

    public static void clear(ModDataNBT data, ResourceLocation provider) {
        CompoundTag providers = data.get(CACHE_KEY, CompoundTag::getCompound);
        providers.remove(provider.toString());
        if (providers.isEmpty()) {
            data.remove(CACHE_KEY);
        }
    }

    public static void retain(ModDataNBT data, Set<String> activeProviders) {
        CompoundTag providers = data.get(CACHE_KEY, CompoundTag::getCompound);
        providers.getAllKeys().removeIf(key -> !activeProviders.contains(key));
        if (providers.isEmpty()) {
            data.remove(CACHE_KEY);
        }
    }
}
