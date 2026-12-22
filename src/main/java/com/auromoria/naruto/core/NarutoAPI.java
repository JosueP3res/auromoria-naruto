package com.auromoria.naruto.core;

import com.auromoria.naruto.network.ModNetwork;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;

/**
 * API pública estável do mod Auromoria Naruto para integrações externas (ex.: plugins Bukkit/Arclight).
 */
public final class NarutoAPI {
    private NarutoAPI() {
    }

    public static void setItemStatBonus(PlayerEntity player, NinjaStat stat, int valor) {
        if (player == null || stat == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            data.setItemStatBonus(stat, valor);
            reapplyAndSync(player, data);
        });
    }

    public static void clearItemStatBonus(PlayerEntity player) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            data.clearItemStatBonuses();
            reapplyAndSync(player, data);
        });
    }

    public static void reapplyAndSync(PlayerEntity player) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> reapplyAndSync(player, data));
    }

    private static void reapplyAndSync(PlayerEntity player, INinjaData data) {
        NinjaStatApplier.apply(player, data);
        if (player instanceof ServerPlayerEntity) {
            ModNetwork.syncToPlayer((ServerPlayerEntity) player);
        }
    }
}
