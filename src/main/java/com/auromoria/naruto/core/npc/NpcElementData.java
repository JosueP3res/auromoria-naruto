package com.auromoria.naruto.core.npc;

import com.auromoria.naruto.core.NinjaElement;
import net.minecraft.nbt.CompoundNBT;

import java.util.EnumMap;
import java.util.Map;

public class NpcElementData implements INpcElementData {
    private static final String KEY_DAMAGE_ELEMENT = "DamageElement";
    private static final String KEY_DAMAGE_BONUS = "DamageBonusPercent";
    private static final String KEY_RESISTANCES = "ResistancesPercent";

    public static final float MIN_DAMAGE_BONUS = -100.0F;
    public static final float MAX_DAMAGE_BONUS = 1000.0F;
    public static final float MIN_RESISTANCE = -100.0F;
    public static final float MAX_RESISTANCE = 100.0F;

    private NinjaElement damageElement = NinjaElement.FISICO;
    private final Map<NinjaElement, Float> damageBonusPercent = new EnumMap<>(NinjaElement.class);
    private final Map<NinjaElement, Float> resistancePercent = new EnumMap<>(NinjaElement.class);

    public NpcElementData() {
        for (NinjaElement element : NinjaElement.elementalValues()) {
            damageBonusPercent.put(element, 0.0F);
            resistancePercent.put(element, 0.0F);
        }
    }

    @Override
    public NinjaElement getDamageElement() {
        return damageElement;
    }

    @Override
    public void setDamageElement(NinjaElement element) {
        this.damageElement = (element == null || !element.isCombatType()) ? NinjaElement.FISICO : element;
    }

    @Override
    public float getDamageBonusPercent(NinjaElement element) {
        if (element == null || !element.isElemental()) {
            return 0.0F;
        }
        return damageBonusPercent.getOrDefault(element, 0.0F);
    }

    @Override
    public void setDamageBonusPercent(NinjaElement element, float percent) {
        if (element == null || !element.isElemental()) {
            return;
        }
        float clamped = Math.max(MIN_DAMAGE_BONUS, Math.min(MAX_DAMAGE_BONUS, percent));
        damageBonusPercent.put(element, clamped);
    }

    @Override
    public float getResistancePercent(NinjaElement element) {
        if (element == null || !element.isElemental()) {
            return 0.0F;
        }
        return resistancePercent.getOrDefault(element, 0.0F);
    }

    @Override
    public void setResistancePercent(NinjaElement element, float percent) {
        if (element == null || !element.isElemental()) {
            return;
        }
        float clamped = Math.max(MIN_RESISTANCE, Math.min(MAX_RESISTANCE, percent));
        resistancePercent.put(element, clamped);
    }

    @Override
    public CompoundNBT serializeNBT() {
        CompoundNBT nbt = new CompoundNBT();
        nbt.putString(KEY_DAMAGE_ELEMENT, damageElement.getId());

        CompoundNBT dmgNbt = new CompoundNBT();
        CompoundNBT resNbt = new CompoundNBT();
        for (NinjaElement element : NinjaElement.elementalValues()) {
            dmgNbt.putFloat(element.getId(), getDamageBonusPercent(element));
            resNbt.putFloat(element.getId(), getResistancePercent(element));
        }
        nbt.put(KEY_DAMAGE_BONUS, dmgNbt);
        nbt.put(KEY_RESISTANCES, resNbt);
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundNBT nbt) {
        if (nbt == null) {
            return;
        }
        this.damageElement = NinjaElement.byId(nbt.getString(KEY_DAMAGE_ELEMENT));

        CompoundNBT dmgNbt = nbt.getCompound(KEY_DAMAGE_BONUS);
        CompoundNBT resNbt = nbt.getCompound(KEY_RESISTANCES);
        for (NinjaElement element : NinjaElement.elementalValues()) {
            setDamageBonusPercent(element, dmgNbt.getFloat(element.getId()));
            setResistancePercent(element, resNbt.getFloat(element.getId()));
        }
    }
}
