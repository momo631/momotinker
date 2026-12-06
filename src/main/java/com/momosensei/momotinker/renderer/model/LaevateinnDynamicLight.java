package com.momosensei.momotinker.renderer.model;

import com.momosensei.momotinker.Items.tool.laevateinn.laevateinn;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerTools;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.LongConsumer;

@Mod.EventBusSubscriber(modid = Momotinker.MOD_ID, value = Dist.CLIENT)
public final class LaevateinnDynamicLight {
    private static final int LIGHT = 14;
    private record LightSource(BlockPos pos, int brightness) {}
    private static Set<LightSource> sources = Set.of();
    private static volatile Long2ObjectOpenHashMap<List<LightSource>> bySection = new Long2ObjectOpenHashMap<>();
    private static ClientLevel lastLevel;

    private LaevateinnDynamicLight() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level != lastLevel) {
            sources = Set.of();
            bySection = new Long2ObjectOpenHashMap<>();
            lastLevel = level;
        }
        if (level == null) return;
        Set<LightSource> next = new HashSet<>();
        for (var player : level.players()) {
            if (!player.isAlive() || player.isSpectator()) continue;
            int brightness = Math.max(heldLight(player.getMainHandItem()), heldLight(player.getOffhandItem()));
            if (brightness > 0) next.add(new LightSource(BlockPos.containing(player.getX(), player.getEyeY(), player.getZ()), brightness));
        }
        if (next.equals(sources)) return;

        LongOpenHashSet dirty = new LongOpenHashSet();
        Long2ObjectOpenHashMap<List<LightSource>> index = new Long2ObjectOpenHashMap<>();
        for (LightSource old : sources) {
            if (!next.contains(old)) forSections(old, level, dirty::add);
        }
        for (LightSource light : next) {
            boolean changed = !sources.contains(light);
            forSections(light, level, key -> {
                index.computeIfAbsent(key, k -> new ArrayList<>()).add(light);
                if (changed) dirty.add(key);
            });
        }
        sources = next;
        bySection = index;
        for (var it = dirty.iterator(); it.hasNext();) {
            long key = it.nextLong();
            mc.levelRenderer.setSectionDirty(SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
        }
    }

    private static int heldLight(ItemStack stack) {
        if (!stack.is(MomotinkerTools.laevateinn.get())) return 0;
        return switch (Math.max(0, ModifierUtil.getPersistentInt(stack, laevateinn.laevateinn_stage, 0))) {
            case 0 -> LIGHT;
            case 1 -> 11;
            case 2 -> 7;
            default -> 0;
        };
    }

    public static int apply(BlockPos pos, int packedLight) {
        var index = bySection;
        if (index.isEmpty()) return packedLight;
        var nearby = index.get(SectionPos.asLong(pos));
        if (nearby == null) return packedLight;
        int block = (packedLight >> 4) & 15;
        for (LightSource light : nearby) {
            block = Math.max(block, light.brightness() - light.pos().distManhattan(pos));
        }
        return (packedLight & ~0xF0) | (block << 4);
    }

    private static void forSections(LightSource light, ClientLevel level, LongConsumer visit) {
        BlockPos p = light.pos();
        int r = light.brightness();
        int minY = Math.max(level.getMinSection(), (p.getY() - r) >> 4);
        int maxY = Math.min(level.getMaxSection() - 1, (p.getY() + r) >> 4);
        for (int x = (p.getX() - r) >> 4; x <= (p.getX() + r) >> 4; x++) {
            for (int z = (p.getZ() - r) >> 4; z <= (p.getZ() + r) >> 4; z++) {
                for (int y = minY; y <= maxY; y++) visit.accept(SectionPos.asLong(x, y, z));
            }
        }
    }
}
