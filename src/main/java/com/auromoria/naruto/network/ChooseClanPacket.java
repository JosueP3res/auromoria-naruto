package com.auromoria.naruto.network;

import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaStatApplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class ChooseClanPacket {
    private final String clanId;

    public ChooseClanPacket(ClanType clan) {
        this.clanId = clan.getId();
    }

    private ChooseClanPacket(String clanId) {
        this.clanId = clanId == null ? "" : clanId;
    }

    public static void encode(ChooseClanPacket msg, PacketBuffer buf) {
        buf.writeUtf(msg.clanId, 32);
    }

    public static ChooseClanPacket decode(PacketBuffer buf) {
        return new ChooseClanPacket(buf.readUtf(32));
    }

    public static void handle(ChooseClanPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null) {
                return;
            }
            ClanType chosen = null;
            for (ClanType clan : ClanType.values()) {
                if (clan.getId().equalsIgnoreCase(msg.clanId)) {
                    chosen = clan;
                    break;
                }
            }
            if (chosen == null) {
                return;
            }
            final ClanType finalChosen = chosen;
            NinjaDataCapability.get(player).ifPresent(data -> {
                if (data.hasChosenClan()) {
                    return;
                }
                data.setClan(finalChosen);
                data.setHasChosenClan(true);
                NinjaStatApplier.apply(player, data);
                ModNetwork.syncToPlayer(player);
                player.displayClientMessage(
                    new StringTextComponent("Você ingressou no clã: " + finalChosen.getDisplayName() + "!").withStyle(TextFormatting.GOLD),
                    true
                );
            });
        });
        ctx.setPacketHandled(true);
    }
}
