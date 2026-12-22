package com.auromoria.naruto.network;

import com.auromoria.naruto.client.ClientNinjaData;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncStaminaPacket {
    private final float currentStamina;
    private final boolean exhausted;

    public SyncStaminaPacket(float currentStamina, boolean exhausted) {
        this.currentStamina = currentStamina;
        this.exhausted = exhausted;
    }

    public static void encode(SyncStaminaPacket msg, PacketBuffer buf) {
        buf.writeFloat(msg.currentStamina);
        buf.writeBoolean(msg.exhausted);
    }

    public static SyncStaminaPacket decode(PacketBuffer buf) {
        return new SyncStaminaPacket(buf.readFloat(), buf.readBoolean());
    }

    public static void handle(SyncStaminaPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientNinjaData.applyStaminaSync(msg.currentStamina, msg.exhausted)
            )
        );
        ctx.setPacketHandled(true);
    }
}
