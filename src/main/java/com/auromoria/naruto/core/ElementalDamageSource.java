package com.auromoria.naruto.core;

import net.minecraft.entity.Entity;
import net.minecraft.util.IndirectEntityDamageSource;

import javax.annotation.Nullable;

public class ElementalDamageSource extends IndirectEntityDamageSource {
    private final NinjaElement element;

    public ElementalDamageSource(String damageTypeId, Entity source, @Nullable Entity indirectEntity, NinjaElement element) {
        super(damageTypeId, source, indirectEntity);
        this.element = element == null ? NinjaElement.NENHUM : element;
    }

    public NinjaElement getElement() {
        return element;
    }
}
