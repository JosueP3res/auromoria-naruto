package com.auromoria.naruto.network;

import com.auromoria.naruto.core.skill.SkillExecutor;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleDojutsuPacket {
    public ToggleDojutsuPacket() {
    }

    public static void encode(ToggleDojutsuPacket msg, PacketBuffer buf) {
    }

    public static ToggleDojutsuPacket decode(PacketBuffer buf) {
        return new ToggleDojutsuPacket();
    }

    public static void handle(ToggleDojutsuPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player != null) {
                SkillExecutor.tryToggleDojutsu(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
