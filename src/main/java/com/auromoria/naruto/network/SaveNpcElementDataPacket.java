package com.auromoria.naruto.network;

import com.auromoria.naruto.compat.CustomNpcCompat;
import com.auromoria.naruto.core.npc.NpcElementCapability;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SaveNpcElementDataPacket {
    private final int entityId;
    private final CompoundNBT data;

    public SaveNpcElementDataPacket(int entityId, CompoundNBT data) {
        this.entityId = entityId;
        this.data = data == null ? new CompoundNBT() : data;
    }

    public static void encode(SaveNpcElementDataPacket msg, PacketBuffer buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeNbt(msg.data);
    }

    public static SaveNpcElementDataPacket decode(PacketBuffer buf) {
        return new SaveNpcElementDataPacket(buf.readVarInt(), buf.readNbt());
    }

    public static void handle(SaveNpcElementDataPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null || !player.hasPermissions(2)) {
                return;
            }
            Entity target = player.level.getEntity(msg.entityId);
            if (CustomNpcCompat.isCustomNpc(target)) {
                NpcElementCapability.get(target).ifPresent(cap -> {
                    cap.deserializeNBT(msg.data);
                    player.displayClientMessage(
                        new StringTextComponent("Elementos de " + target.getName().getString() + " salvos!").withStyle(TextFormatting.GREEN),
                        true
                    );
                });
            }
        });
        ctx.setPacketHandled(true);
    }
}
