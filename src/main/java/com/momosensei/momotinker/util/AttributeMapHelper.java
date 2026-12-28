package com.momosensei.momotinker.util;

import com.momosensei.momotinker.mixins.AttributeMapAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;

import java.util.Collection;
import java.util.Collections;


public final class AttributeMapHelper {
    private AttributeMapHelper() {}

    public static Collection<AttributeInstance> getAllInstances(AttributeMap map) {
        if (map == null) return Collections.emptyList();
        return ((AttributeMapAccessor) map).momotinker$getAttributes().values();
    }
}