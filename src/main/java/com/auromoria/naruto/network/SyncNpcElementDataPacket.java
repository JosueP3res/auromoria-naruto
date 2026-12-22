package com.auromoria.naruto.network;

import com.auromoria.naruto.client.compat.NpcElementClientCache;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncNpcElementDataPacket {
    private final int entityId;
    private final CompoundNBT data;

    public SyncNpcElementDataPacket(int entityId, CompoundNBT data) {
        this.entityId = entityId;
        this.data = data == null ? new CompoundNBT() : data;
    }

    public static void encode(SyncNpcElementDataPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeNbt(msg.data);
    }

    public static SyncNpcElementDataPacket decode(PacketBuffer buf) {
        return new SyncNpcElementDataPacket(buf.readVarInt(), buf.readNbt());
    }

    public static void handle(SyncNpcElementDataPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                NpcElementClientCache.applySync(msg.entityId, msg.data)
            )
        );
        ctx.setPacketHandled(true);
    }
}
