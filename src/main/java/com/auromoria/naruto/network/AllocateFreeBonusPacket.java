package com.auromoria.naruto.network;

import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class AllocateFreeBonusPacket {
    private final String statId;
    private final int amount;

    public AllocateFreeBonusPacket(NinjaStat stat, int amount) {
        this.statId = stat.getId();
        this.amount = amount;
    }

    private AllocateFreeBonusPacket(String statId, int amount) {
        this.statId = statId;
        this.amount = amount;
    }

    public static void encode(AllocateFreeBonusPacket msg, PacketBuffer buf) {
        buf.writeUtf(msg.statId, 32);
        buf.writeVarInt(msg.amount);
    }

    public static AllocateFreeBonusPacket decode(PacketBuffer buf) {
        return new AllocateFreeBonusPacket(buf.readUtf(32), buf.readVarInt());
    }

    public static void handle(AllocateFreeBonusPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            NinjaStat stat = NinjaStat.byId(msg.statId);
            if (player == null || stat == null) {
                return;
            }
            int safeAmount = Math.max(1, Math.min(100, msg.amount));
            NinjaDataCapability.get(player).ifPresent(data -> {
                if (data.allocateFreeStatBonus(stat, safeAmount) > 0) {
                    NinjaStatApplier.apply(player, data);
                    ModNetwork.syncToPlayer(player);
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
