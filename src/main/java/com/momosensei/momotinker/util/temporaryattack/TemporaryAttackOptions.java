package com.momosensei.momotinker.util.temporaryattack;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;


public record TemporaryAttackOptions(@Nullable TierRange materialTiers, int materialCount,
                                     boolean useTemporaryDurability, boolean writeBackNbt,
                                     @Nullable ResourceLocation remainingTimeKey) {
    public static final TemporaryAttackOptions DEFAULT = new TemporaryAttackOptions(null, 1, false, false);

    public TemporaryAttackOptions(@Nullable TierRange materialTiers, int materialCount,
                                  boolean useTemporaryDurability, boolean writeBackNbt) {
        this(materialTiers, materialCount, useTemporaryDurability, writeBackNbt, null);
    }

    public TemporaryAttackOptions {
        if (materialCount < 0) {
            throw new IllegalArgumentException("materialCount must be non-negative");
        }
    }

    public record TierRange(int min, int max) {
        public TierRange {
            if (min > max) {
                throw new IllegalArgumentException("min material tier must not exceed max");
            }
        }

        public boolean contains(int tier) {
            return tier >= min && tier <= max;
        }
    }
}
