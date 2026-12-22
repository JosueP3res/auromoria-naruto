package com.auromoria.naruto.network;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaDataCapability;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Map;
import java.util.Optional;

public final class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(
            nextId(),
            SyncNinjaDataPacket.class,
            SyncNinjaDataPacket::encode,
            SyncNinjaDataPacket::decode,
            SyncNinjaDataPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
            nextId(),
            UpgradeStatPacket.class,
            UpgradeStatPacket::encode,
            UpgradeStatPacket::decode,
            UpgradeStatPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            SyncChakraPacket.class,
            SyncChakraPacket::encode,
            SyncChakraPacket::decode,
            SyncChakraPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
            nextId(),
            SetChargingChakraPacket.class,
            SetChargingChakraPacket::encode,
            SetChargingChakraPacket::decode,
            SetChargingChakraPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            UnlockPassivePacket.class,
            UnlockPassivePacket::encode,
            UnlockPassivePacket::decode,
            UnlockPassivePacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            UnlockSkillPacket.class,
            UnlockSkillPacket::encode,
            UnlockSkillPacket::decode,
            UnlockSkillPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            SelectSkillPacket.class,
            SelectSkillPacket::encode,
            SelectSkillPacket::decode,
            SelectSkillPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            CastSkillPacket.class,
            CastSkillPacket::encode,
            CastSkillPacket::decode,
            CastSkillPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            ChooseClanPacket.class,
            ChooseClanPacket::encode,
            ChooseClanPacket::decode,
            ChooseClanPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            SyncSkillStatePacket.class,
            SyncSkillStatePacket::encode,
            SyncSkillStatePacket::decode,
            SyncSkillStatePacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
            nextId(),
            RequestNpcElementDataPacket.class,
            RequestNpcElementDataPacket::encode,
            RequestNpcElementDataPacket::decode,
            RequestNpcElementDataPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            SyncNpcElementDataPacket.class,
            SyncNpcElementDataPacket::encode,
            SyncNpcElementDataPacket::decode,
            SyncNpcElementDataPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
            nextId(),
            SaveNpcElementDataPacket.class,
            SaveNpcElementDataPacket::encode,
            SaveNpcElementDataPacket::decode,
            SaveNpcElementDataPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            AllocateFreeBonusPacket.class,
            AllocateFreeBonusPacket::encode,
            AllocateFreeBonusPacket::decode,
            AllocateFreeBonusPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            ToggleDojutsuPacket.class,
            ToggleDojutsuPacket::encode,
            ToggleDojutsuPacket::decode,
            ToggleDojutsuPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
            nextId(),
            SyncStaminaPacket.class,
            SyncStaminaPacket::encode,
            SyncStaminaPacket::decode,
            SyncStaminaPacket::handle,
            Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }

    public static void syncToPlayer(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        NinjaDataCapability.get(player).ifPresent(data -> {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncNinjaDataPacket(data.serializeNBT(), data));
            syncChakra(player, data);
            syncStamina(player, data);
            syncSkillState(player, data);
        });
    }

    public static void syncChakra(ServerPlayerEntity player, INinjaData data) {
        if (player == null || data == null) {
            return;
        }
        CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player),
            new SyncChakraPacket(data.getCurrentChakra(), data.isChargingChakra())
        );
    }

    public static void syncStamina(ServerPlayerEntity player, INinjaData data) {
        if (player == null || data == null) {
            return;
        }
        CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player),
            new SyncStaminaPacket(data.getCurrentStamina(), data.isStaminaExhausted())
        );
        data.markStaminaSynced();
    }

    public static void syncSkillState(ServerPlayerEntity player, INinjaData data) {
        if (player == null || data == null) {
            return;
        }
        long now = player.level.getGameTime();
        Map<String, Long> cds = SyncSkillStatePacket.collectActiveCooldowns(data, now);
        CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player),
            new SyncSkillStatePacket(
                data.isSharinganActive(),
                data.getSharinganExpireTick(),
                data.isByakuganActive(),
                data.getRasenganExpireTick(),
                data.isStoneArmorActive(),
                data.getStoneArmorExpireTick(),
                data.getShunshinExpireTick(),
                data.getChakraMirrorExpireTick(),
                data.getKaitenExpireTick(),
                data.getGiantRasenganExpireTick(),
                data.isAshuraModeActive(),
                data.getMokutonShieldExpireTick(),
                data.getWoodForestExpireTick(),
                cds
            )
        );
    }

    private static int nextId() {
        return packetId++;
    }
}
