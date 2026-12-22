package com.auromoria.naruto.network;

import com.auromoria.naruto.core.NinjaDataCapability;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class UnlockSkillPacket {
    private final String skillId;

    public UnlockSkillPacket(String skillId) {
        this.skillId = skillId == null ? "" : skillId;
    }

    public static void encode(UnlockSkillPacket msg, PacketBuffer buf) {
        buf.writeUtf(msg.skillId, 64);
    }

    public static UnlockSkillPacket decode(PacketBuffer buf) {
        return new UnlockSkillPacket(buf.readUtf(64));
    }

    public static void handle(UnlockSkillPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null || msg.skillId.isEmpty()) {
                return;
            }
            NinjaDataCapability.get(player).ifPresent(data -> {
                if (data.purchaseSkill(msg.skillId)) {
                    ModNetwork.syncToPlayer(player);
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
