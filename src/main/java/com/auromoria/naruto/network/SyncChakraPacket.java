package com.auromoria.naruto.network;

import com.auromoria.naruto.client.ClientNinjaData;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncChakraPacket {
    private final float currentChakra;
    private final boolean charging;

    public SyncChakraPacket(float currentChakra, boolean charging) {
        this.currentChakra = currentChakra;
        this.charging = charging;
    }

    public static void encode(SyncChakraPacket msg, PacketBuffer buf) {
        buf.writeFloat(msg.currentChakra);
        buf.writeBoolean(msg.charging);
    }

    public static SyncChakraPacket decode(PacketBuffer buf) {
        return new SyncChakraPacket(buf.readFloat(), buf.readBoolean());
    }

    public static void handle(SyncChakraPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientNinjaData.applyChakraSync(msg.currentChakra, msg.charging))
        );
        ctx.setPacketHandled(true);
    }
}
