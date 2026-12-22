package com.auromoria.naruto.network;

import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaStatApplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class UnlockPassivePacket {
    private final String passiveId;

    public UnlockPassivePacket(String passiveId) {
        this.passiveId = passiveId == null ? "" : passiveId;
    }

    public static void encode(UnlockPassivePacket msg, PacketBuffer buf) {
        buf.writeUtf(msg.passiveId, 64);
    }

    public static UnlockPassivePacket decode(PacketBuffer buf) {
        return new UnlockPassivePacket(buf.readUtf(64));
    }

    public static void handle(UnlockPassivePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null || msg.passiveId.isEmpty()) {
                return;
            }
            NinjaDataCapability.get(player).ifPresent(data -> {
                if (data.purchasePassive(msg.passiveId)) {
                    NinjaStatApplier.apply(player, data);
                    ModNetwork.syncToPlayer(player);
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
