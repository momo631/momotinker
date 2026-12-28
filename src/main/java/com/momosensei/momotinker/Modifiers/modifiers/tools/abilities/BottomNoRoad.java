package com.momosensei.momotinker.Modifiers.modifiers.tools.abilities;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import com.momosensei.momotinker.register.MomotinkerModifiers;
import com.momosensei.momotinker.util.AttributeMapHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayer;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.UUID;


public class BottomNoRoad extends momomodifier {
    public BottomNoRoad() {
    }
    private static final UUID bottom_no_road_uuid = UUID.fromString("561AAD88-5386-2B45-3E0B-7AEA8B232CF9");
    private static final UUID bottom_no_road_reduce_uuid = UUID.fromString("671E2EAB-60BF-B4C3-4279-94003982FED7");

    public static final ResourceLocation bottom_no_road_history = Momotinker.getResource("bottom_no_road_history");
    public static final ResourceLocation bottom_no_road_history_keep = Momotinker.getResource("bottom_no_road_history_keep");
    public static final ResourceLocation bottom_no_road_reduce = Momotinker.getResource("bottom_no_road_reduce");

    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Nullable
    @Override
    public Component requirementsError(ModifierEntry entry) {
        return Component.translatable("recipe.momotinker.modifier.bottom_no_road");
    }
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        if (tool.getModifierLevel(MomotinkerModifiers.bottom_road.getId())==0){
            return null;
        }
        return requirementsError(modifier);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide()) return;
        if (!(entity instanceof Player player)) return;
        if (entity instanceof FakePlayer) return;

        CompoundTag playerData = player.getPersistentData();
        CompoundTag history = playerData.getCompound(bottom_no_road_history.toString()).copy();

        for (AttributeInstance instance : AttributeMapHelper.getAllInstances(player.getAttributes())) {
            instance.removeModifier(bottom_no_road_uuid);
            instance.removeModifier(bottom_no_road_reduce_uuid);
        }
        if (isCorrectSlot) {
            for (AttributeInstance instance : AttributeMapHelper.getAllInstances(player.getAttributes())) {
                instance.addTransientModifier(new AttributeModifier(
                        bottom_no_road_reduce_uuid,
                        bottom_no_road_reduce.toString(),
                        0.75,
                        AttributeModifier.Operation.MULTIPLY_TOTAL
                ));
            }
        }

        for (AttributeInstance instance : AttributeMapHelper.getAllInstances(player.getAttributes())) {
            Attribute attribute = instance.getAttribute();
            String key = attribute.getDescriptionId();
            double current = instance.getValue();

            if (current > history.getDouble(key)) {
                history.putDouble(key, current);
            }
        }
        playerData.put(bottom_no_road_history.toString(), history);

        if (!isCorrectSlot) return;

        for (AttributeInstance instance : AttributeMapHelper.getAllInstances(player.getAttributes())) {
            Attribute attribute = instance.getAttribute();
            String key = attribute.getDescriptionId();
            if (!history.contains(key)) continue;

            double historyMax = history.getDouble(key);
            double currentWithoutMod = instance.getValue();
            double diff = historyMax - currentWithoutMod;

            if (diff > 0) {
                instance.addTransientModifier(new AttributeModifier(
                        bottom_no_road_uuid,
                        bottom_no_road_history_keep.toString(),
                        diff,
                        AttributeModifier.Operation.ADDITION
                ));
            }
        }
    }
}