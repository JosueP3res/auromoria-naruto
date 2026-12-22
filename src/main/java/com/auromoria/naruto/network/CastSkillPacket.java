package com.auromoria.naruto.network;

import com.auromoria.naruto.core.skill.SkillExecutor;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class CastSkillPacket {
    public CastSkillPacket() {
    }

    public static void encode(CastSkillPacket msg, PacketBuffer buf) {
    }

    public static CastSkillPacket decode(PacketBuffer buf) {
        return new CastSkillPacket();
    }

    public static void handle(CastSkillPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player != null) {
                SkillExecutor.tryCastSelected(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
