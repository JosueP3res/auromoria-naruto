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

    public static float getCurrentStamina(PlayerEntity player) {
        if (player == null) {
            return 0.0F;
        }
        return NinjaDataCapability.get(player).map(INinjaData::getCurrentStamina).orElse(0.0F);
    }

    public static float getMaxStamina(PlayerEntity player) {
        if (player == null) {
            return 0.0F;
        }
        return NinjaDataCapability.get(player).map(INinjaData::getMaxStamina).orElse(0.0F);
    }

    public static boolean isStaminaExhausted(PlayerEntity player) {
        if (player == null) {
            return false;
        }
        return NinjaDataCapability.get(player).map(INinjaData::isStaminaExhausted).orElse(false);
    }

    public static void addStamina(PlayerEntity player, float amount) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            data.addStamina(amount);
            if (player instanceof ServerPlayerEntity) {
                ModNetwork.syncStamina((ServerPlayerEntity) player, data);
            }
        });
    }

    public static void consumeStamina(PlayerEntity player, float amount) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            data.consumeStamina(amount, player.level.getGameTime());
            if (player instanceof ServerPlayerEntity) {
                ModNetwork.syncStamina((ServerPlayerEntity) player, data);
            }
        });
    }

    public static void setItemMaxStaminaBonus(PlayerEntity player, float bonus) {
        if (player == null || player.level.isClientSide) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            data.setItemMaxStaminaBonus(bonus);
            if (player instanceof ServerPlayerEntity) {
                ModNetwork.syncToPlayer((ServerPlayerEntity) player);
            }
        });
    }

    private static void reapplyAndSync(PlayerEntity player, INinjaData data) {
        NinjaStatApplier.apply(player, data);
        if (player instanceof ServerPlayerEntity) {
            ModNetwork.syncToPlayer((ServerPlayerEntity) player);
        }
    }
}
