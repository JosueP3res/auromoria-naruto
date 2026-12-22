package com.auromoria.naruto.compat;

import net.minecraft.entity.Entity;
import net.minecraftforge.fml.ModList;
import noppes.npcs.entity.EntityNPCInterface;

public final class CustomNpcCompat {
    private static final String MOD_ID = "customnpcs";

    private CustomNpcCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean isCustomNpc(Entity entity) {
        if (entity == null || !isLoaded()) {
            return false;
        }
        return ApiBridge.isCustomNpc(entity);
    }

    /**
     * Classe isolada para evitar carregamento de classes do Custom NPCs quando o mod não estiver presente.
     */
    private static final class ApiBridge {
        private static boolean isCustomNpc(Entity entity) {
            return entity instanceof EntityNPCInterface;
        }
    }
}
