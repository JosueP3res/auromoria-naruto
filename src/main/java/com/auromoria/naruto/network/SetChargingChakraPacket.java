package com.auromoria.naruto.network;

import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaStatApplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SetChargingChakraPacket {
    private final boolean charging;

    public SetChargingChakraPacket(boolean charging) {
        this.charging = charging;
    }

    public static void encode(SetChargingChakraPacket msg, PacketBuffer buf) {
        buf.writeBoolean(msg.charging);
    }

    public static SetChargingChakraPacket decode(PacketBuffer buf) {
        return new SetChargingChakraPacket(buf.readBoolean());
    }

    public static void handle(SetChargingChakraPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null) {
                return;
            }
            NinjaDataCapability.get(player).ifPresent(data -> {
                long now = player.level.getGameTime();
                boolean blocked = msg.charging && data.isChargeBlocked(now);
                boolean next = msg.charging && !blocked && player.isAlive() && !player.isSpectator();
                if (data.isChargingChakra() != next || blocked) {
                    data.setChargingChakra(next);
                    NinjaStatApplier.applyChargingModifier(player, next);
                    ModNetwork.syncChakra(player, data);
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
