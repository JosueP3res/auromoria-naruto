package com.auromoria.naruto.network;

import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SelectSkillPacket {
    private final String skillId;
    private final int direction;

    /**
     * Seleciona um jutsu específico pelo ID.
     */
    public SelectSkillPacket(String skillId) {
        this.skillId = skillId == null ? "" : skillId;
        this.direction = 1;
    }

    /**
     * Cicla para o próximo (+1) ou anterior (-1) jutsu desbloqueado.
     */
    public SelectSkillPacket(int direction) {
        this.skillId = "";
        this.direction = direction < 0 ? -1 : 1;
    }

    private SelectSkillPacket(String skillId, int direction) {
        this.skillId = skillId;
        this.direction = direction;
    }

    public static void encode(SelectSkillPacket msg, PacketBuffer buf) {
        buf.writeUtf(msg.skillId, 64);
        buf.writeByte(msg.direction);
    }

    public static SelectSkillPacket decode(PacketBuffer buf) {
        return new SelectSkillPacket(buf.readUtf(64), buf.readByte());
    }

    public static void handle(SelectSkillPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayerEntity player = ctx.getSender();
            if (player == null) {
                return;
            }
            NinjaDataCapability.get(player).ifPresent(data -> {
                String nextId;
                if (msg.skillId.isEmpty()) {
                    nextId = data.cycleSelectedSkill(msg.direction);
                } else {
                    SkillNode requested = SkillRegistry.get(msg.skillId);
                    if (requested != null && requested.meetsClanRequirement(data)) {
                        data.setSelectedSkillId(msg.skillId);
                    }
                    nextId = data.getSelectedSkillId();
                }
                ModNetwork.syncToPlayer(player);

                SkillNode selected = SkillRegistry.get(nextId);
                if (selected != null) {
                    player.displayClientMessage(
                        new StringTextComponent("Jutsu selecionado: " + selected.getName()).withStyle(TextFormatting.AQUA),
                        true
                    );
                } else if (msg.skillId.isEmpty()) {
                    player.displayClientMessage(
                        new StringTextComponent("Nenhum Jutsu ativo desbloqueado.").withStyle(TextFormatting.YELLOW),
                        true
                    );
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
