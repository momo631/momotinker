package com.momosensei.momotinker.Modifiers.modifiers.tools;

import com.c2h6s.etstlib.entity.specialDamageSources.LegacyDamageSource;
import com.momosensei.momotinker.Modifiers.momomodifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nonnull;

import static com.momosensei.momotinker.Items.tool.laevateinn.laevateinn.laevateinn_stage;

public class LegendarySword extends momomodifier {
    public LegendarySword() {
    }
    @Override
    public boolean isNoLevels() {
        return true;
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ModDataNBT data = (ModDataNBT) context.getPersistentData();
        int stage = data.getInt(laevateinn_stage);
        float attack_speed_multiplier;
        float attack_damage_multiplier;
        switch (stage) {
            case 0 -> {
                attack_speed_multiplier = 1.2f;
                attack_damage_multiplier = 1.25f;
            }
            case 1 -> {
                attack_speed_multiplier = 0.8f;
                attack_damage_multiplier = 1.4f;
            }
            case 2 -> {
                attack_speed_multiplier = 0.5f;
                attack_damage_multiplier = 1.7f;
            }
            default -> {
                attack_speed_multiplier = 0.4f;
                attack_damage_multiplier = 1.8f;
            }
        }
        ToolStats.ATTACK_SPEED.multiply(builder, attack_speed_multiplier);
        ToolStats.MINING_SPEED.multiply(builder, attack_speed_multiplier);
        ToolStats.ATTACK_DAMAGE.multiply(builder, attack_damage_multiplier);
    }
    @Override
    public float getMeleeDamage(@Nonnull IToolStackView tool, ModifierEntry modifier, @Nonnull ToolAttackContext context, float baseDamage, float damage) {
        LivingEntity living =context.getLivingTarget();
        if (living!=null&&living.isOnFire()){
            return damage * 1.5f;
        }
        return damage;
    }
    @Override
    public LegacyDamageSource modifyDamageSource(IToolStackView tool, ModifierEntry entry, LivingEntity attacker, InteractionHand hand, Entity target, EquipmentSlot sourceSlot, boolean isFullyCharged, boolean isExtraAttack, boolean isCritical, LegacyDamageSource source) {
        return source.addPercentageBypassArmor(0.5F);
    }
}
