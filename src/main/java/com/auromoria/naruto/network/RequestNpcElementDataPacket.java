package com.auromoria.naruto.network;

import com.auromoria.naruto.compat.CustomNpcCompat;
import com.auromoria.naruto.core.npc.NpcElementCapability;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.PacketDistributor;

import java.util.function.Supplier;

public class RequestNpcElementDataPacket {
    private final int entityId;

    public RequestNpcElementDataPacket(int entityId) {
        this.entityId = entityId;
    }

    public static void encode(RequestNpcElementDataPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.entityId);
    }

    public static RequestNpcElementDataPacket decode(PacketBuffer buf) {
        return new RequestNpcElementDataPacket(buf.readVarInt());
    }

    public static void handle(RequestNpcElementDataPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null || !player.hasPermissions(2)) {
                return;
            }
            Entity target = player.level.getEntity(msg.entityId);
            if (CustomNpcCompat.isCustomNpc(target)) {
                NpcElementCapability.get(target).ifPresent(data ->
                    ModNetwork.CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> player),
                        new SyncNpcElementDataPacket(msg.entityId, data.serializeNBT())
                    )
                );
            }
        });
        ctx.setPacketHandled(true);
    }
}
