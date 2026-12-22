package com.auromoria.naruto.core.npc;

import com.auromoria.naruto.core.NinjaElement;
import net.minecraft.nbt.CompoundNBT;

public interface INpcElementData {
    NinjaElement getDamageElement();

    void setDamageElement(NinjaElement element);

    float getDamageBonusPercent(NinjaElement element);

    void setDamageBonusPercent(NinjaElement element, float percent);

    float getResistancePercent(NinjaElement element);

    void setResistancePercent(NinjaElement element, float percent);

    CompoundNBT serializeNBT();

    void deserializeNBT(CompoundNBT nbt);
}
