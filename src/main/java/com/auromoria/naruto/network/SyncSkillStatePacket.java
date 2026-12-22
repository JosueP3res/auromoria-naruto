package com.auromoria.naruto.network;

import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class SyncSkillStatePacket {
    private final boolean sharinganActive;
    private final long sharinganExpireTick;
    private final boolean byakuganActive;
    private final long rasenganExpireTick;
    private final boolean stoneArmorActive;
    private final long stoneArmorExpireTick;
    private final long shunshinExpireTick;
    private final long chakraMirrorExpireTick;
    private final long kaitenExpireTick;
    private final long giantRasenganExpireTick;
    private final boolean ashuraModeActive;
    private final long mokutonShieldExpireTick;
    private final long woodForestExpireTick;
    private final Map<String, Long> cooldowns;

    public SyncSkillStatePacket(
        boolean sharinganActive,
        long sharinganExpireTick,
        boolean byakuganActive,
        long rasenganExpireTick,
        boolean stoneArmorActive,
        long stoneArmorExpireTick,
        long shunshinExpireTick,
        long chakraMirrorExpireTick,
        long kaitenExpireTick,
        long giantRasenganExpireTick,
        boolean ashuraModeActive,
        long mokutonShieldExpireTick,
        long woodForestExpireTick,
        Map<String, Long> cooldowns
    ) {
        this.sharinganActive = sharinganActive;
        this.sharinganExpireTick = sharinganExpireTick;
        this.byakuganActive = byakuganActive;
        this.rasenganExpireTick = rasenganExpireTick;
        this.stoneArmorActive = stoneArmorActive;
        this.stoneArmorExpireTick = stoneArmorExpireTick;
        this.shunshinExpireTick = shunshinExpireTick;
        this.chakraMirrorExpireTick = chakraMirrorExpireTick;
        this.kaitenExpireTick = kaitenExpireTick;
        this.giantRasenganExpireTick = giantRasenganExpireTick;
        this.ashuraModeActive = ashuraModeActive;
        this.mokutonShieldExpireTick = mokutonShieldExpireTick;
        this.woodForestExpireTick = woodForestExpireTick;
        this.cooldowns = cooldowns;
    }

    public static void encode(SyncSkillStatePacket msg, PacketBuffer buf) {
        buf.writeBoolean(msg.sharinganActive);
        buf.writeVarLong(msg.sharinganExpireTick);
        buf.writeBoolean(msg.byakuganActive);
        buf.writeVarLong(msg.rasenganExpireTick);
        buf.writeBoolean(msg.stoneArmorActive);
        buf.writeVarLong(msg.stoneArmorExpireTick);
        buf.writeVarLong(msg.shunshinExpireTick);
        buf.writeVarLong(msg.chakraMirrorExpireTick);
        buf.writeVarLong(msg.kaitenExpireTick);
        buf.writeVarLong(msg.giantRasenganExpireTick);
        buf.writeBoolean(msg.ashuraModeActive);
        buf.writeVarLong(msg.mokutonShieldExpireTick);
        buf.writeVarLong(msg.woodForestExpireTick);
        buf.writeVarInt(msg.cooldowns.size());
        for (Map.Entry<String, Long> entry : msg.cooldowns.entrySet()) {
            buf.writeUtf(entry.getKey(), 64);
            buf.writeVarLong(entry.getValue());
        }
    }

    public static SyncSkillStatePacket decode(PacketBuffer buf) {
        boolean sharingan = buf.readBoolean();
        long sharinganExp = buf.readVarLong();
        boolean byakugan = buf.readBoolean();
        long rasengan = buf.readVarLong();
        boolean stoneArmor = buf.readBoolean();
        long stoneArmorExp = buf.readVarLong();
        long shunshin = buf.readVarLong();
        long chakraMirror = buf.readVarLong();
        long kaiten = buf.readVarLong();
        long giantRasengan = buf.readVarLong();
        boolean ashura = buf.readBoolean();
        long mokutonShield = buf.readVarLong();
        long woodForest = buf.readVarLong();
        int size = Math.min(64, Math.max(0, buf.readVarInt()));
        Map<String, Long> cds = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            String key = buf.readUtf(64);
            long val = buf.readVarLong();
            if (!key.isEmpty() && SkillRegistry.get(key) != null) {
                cds.put(key, val);
            }
        }
        return new SyncSkillStatePacket(sharingan, sharinganExp, byakugan, rasengan, stoneArmor, stoneArmorExp, shunshin, chakraMirror, kaiten, giantRasengan, ashura, mokutonShield, woodForest, cds);
    }

    public static void handle(SyncSkillStatePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientNinjaData.applySkillStateSync(
                    msg.sharinganActive,
                    msg.sharinganExpireTick,
                    msg.byakuganActive,
                    msg.rasenganExpireTick,
                    msg.stoneArmorActive,
                    msg.stoneArmorExpireTick,
                    msg.shunshinExpireTick,
                    msg.chakraMirrorExpireTick,
                    msg.kaitenExpireTick,
                    msg.giantRasenganExpireTick,
                    msg.ashuraModeActive,
                    msg.mokutonShieldExpireTick,
                    msg.woodForestExpireTick,
                    msg.cooldowns
                )
            )
        );
        ctx.setPacketHandled(true);
    }

    public static Map<String, Long> collectActiveCooldowns(com.auromoria.naruto.core.INinjaData data, long currentGameTime) {
        Map<String, Long> map = new HashMap<>();
        for (SkillNode node : SkillRegistry.allSelectable()) {
            long until = data.getSkillCooldownUntil(node.getId());
            if (until > currentGameTime) {
                map.put(node.getId(), until);
            }
        }
        return map;
    }
}
