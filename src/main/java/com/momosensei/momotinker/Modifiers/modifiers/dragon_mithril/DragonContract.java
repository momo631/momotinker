package com.momosensei.momotinker.Modifiers.modifiers.dragon_mithril;

import com.momosensei.momotinker.Modifiers.momomodifier;
import com.momosensei.momotinker.Momotinker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;

import java.util.List;


public class DragonContract extends momomodifier {
    public DragonContract() {
    }
    public static final ResourceLocation dragon_contract_int = Momotinker.getResource("dragon_contract_int");
    public static final ResourceLocation dragon_contract_max_int = Momotinker.getResource("dragon_contract_max_int");
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(dragon_contract_int);
        tool.getPersistentData().remove(dragon_contract_max_int);
        return null;
    }
    @Override
    public int getPriority() {
        return 0;
    }
    @Override
    public SlotType getTrackedSlot() {
        return SlotType.DEFENSE;
    }
    @Override
    public void onRebuildEnd(IToolStackView tool, ModifierEntry modifier, int maxValue) {
        ModDataNBT data = tool.getPersistentData();
        if (maxValue > data.getInt(dragon_contract_max_int)) {
            data.putInt(dragon_contract_max_int, maxValue);
        }
        data.putInt(dragon_contract_int, data.getInt(dragon_contract_max_int) - tool.getVolatileData().getSlots(SlotType.DEFENSE));
    }
    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ToolDataNBT volatileData) {
        volatileData.setSlots(SlotType.DEFENSE, volatileData.getSlots(SlotType.DEFENSE) / 2);
    }
    @Override
    public float modifyDamageTaken(IToolStackView iToolStackView, ModifierEntry modifier, EquipmentContext equipmentContext, EquipmentSlot equipmentSlot, DamageSource damageSource, float v, boolean b) {
        float a = 1f - iToolStackView.getPersistentData().getInt(dragon_contract_int) * 0.1f;
        boolean isMagicDamage = damageSource.typeHolder().is(DamageTypeTags.WITCH_RESISTANT_TO );
        if(isMagicDamage){
            if (a>0){
                return v * a;
            } else return 0;
        }
        if (a<=0&&damageSource.getEntity() == null){
            return 0;
        }
        return v;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (entity instanceof Player player){
            for (ItemStack stack1 : player.getInventory().armor) {
                if (stack1.getItem() instanceof ModifiableArmorItem && stack1==stack) {
                    List<Mob> ls0 = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(6));
                    for (Mob mob : ls0) {
                        if (mob!=null) {
                            double speed = (mob instanceof Monster) ? 0.2D : 0.1D;
                            Vec3 away = mob.position().subtract(player.position());
                            if (away.lengthSqr() < 1e-6) continue;
                            Vec3 dir = away.normalize().scale(speed);
                            Vec3 current = mob.getDeltaMovement();
                            mob.setDeltaMovement(dir.x, current.y + dir.y * 0.5f, dir.z);
                            mob.hasImpulse = true;
                        }
                    }
                }
            }
        }
    }
}