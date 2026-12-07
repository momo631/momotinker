package com.momosensei.momotinker.util.temporaryattack;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public final class TemporaryAttackNbt {
    private static final Set<String> MANAGED = Set.of("tic_materials", "tic_upgrades", "tic_modifiers",
            "tic_stats", "tic_multipliers", "tic_volatile_data", "Damage", "tic_broken");

    private TemporaryAttackNbt() {}

    public static void mergeChanges(CompoundTag before, CompoundTag after, CompoundTag original) {
        merge(before, after, original, true);
    }

    private static void merge(CompoundTag before, CompoundTag after, CompoundTag original, boolean root) {
        Set<String> keys = new HashSet<>(before.getAllKeys());
        keys.addAll(after.getAllKeys());
        for (String key : keys) {
            if ((root && MANAGED.contains(key)) || key.equals(TemporaryAttackCache.CACHE_KEY.toString())) {
                continue;
            }
            Tag oldValue = before.get(key);
            Tag newValue = after.get(key);
            if (Objects.equals(oldValue, newValue)) {
                continue;
            }
            if (newValue instanceof CompoundTag newCompound
                    && (oldValue == null || oldValue instanceof CompoundTag)) {
                CompoundTag target;
                if (original.get(key) instanceof CompoundTag existing) {
                    target = existing;
                } else {
                    target = new CompoundTag();
                    original.put(key, target);
                }
                merge(oldValue instanceof CompoundTag oldCompound ? oldCompound : new CompoundTag(),
                        newCompound, target, false);
            } else if (newValue == null) {
                original.remove(key);
            } else {
                original.put(key, newValue.copy());
            }
        }
    }
}
