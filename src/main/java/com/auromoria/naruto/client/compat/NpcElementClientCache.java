package com.auromoria.naruto.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundNBT;

public final class NpcElementClientCache {
    private NpcElementClientCache() {
    }

    public static void applySync(int entityId, CompoundNBT nbt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof NpcNarutoConfigScreen) {
            NpcNarutoConfigScreen screen = (NpcNarutoConfigScreen) mc.screen;
            if (screen.getNpcEntityId() == entityId) {
                screen.applyServerData(nbt);
            }
        }
    }
}
