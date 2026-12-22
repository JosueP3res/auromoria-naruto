package com.auromoria.naruto.network;

import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaStat;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncNinjaDataPacket {
    private final CompoundNBT data;
    private final int costBase;
    private final int costInterval;
    private final int costIncrease;
    private final float playerMaxElemRes;
    private final int clanBonusBase;
    private final double clanBonusPercent;
    private final double semClaTpDiscount;
    private final double statCurveScaleS;
    private final double statCurveCoefC;
    private final double jutsuCostNinScaleK;
    private final float espMaxChakraPerPoint;
    private final float chargeRateMult;
    private final float combatRegenMult;
    private final double combatRegenDelaySeconds;
    private final int itemStatCapPercent;
    private final int itemStatCapMin;
    private final int[] itemStatBonuses;
    private final boolean staminaEnabled;
    private final float staminaBaseMax;
    private final float staminaExhaustedThreshold;
    private final float itemMaxStaminaBonus;

    public SyncNinjaDataPacket(CompoundNBT data) {
        this(data, null);
    }

    public SyncNinjaDataPacket(CompoundNBT data, INinjaData ninjaData) {
        this(
            data,
            NarutoConfig.STAT_COST_BASE.get(),
            NarutoConfig.STAT_COST_STEP_INTERVAL.get(),
            NarutoConfig.STAT_COST_STEP_INCREASE.get(),
            NarutoConfig.PLAYER_MAX_ELEMENTAL_RESISTANCE.get().floatValue(),
            NarutoConfig.CLAN_STAT_BONUS_BASE.get(),
            NarutoConfig.CLAN_STAT_BONUS_PERCENT.get(),
            NarutoConfig.SEM_CLA_UNIVERSAL_TP_DISCOUNT.get(),
            NarutoConfig.STAT_CURVE_SCALE_S.get(),
            NarutoConfig.STAT_CURVE_COEF_C.get(),
            NarutoConfig.JUTSU_COST_NIN_SCALE_K.get(),
            NarutoConfig.ESP_MAX_CHAKRA_PER_POINT.get().floatValue(),
            NarutoConfig.CHARGE_RATE_MULT.get().floatValue(),
            NarutoConfig.COMBAT_REGEN_MULT.get().floatValue(),
            NarutoConfig.COMBAT_REGEN_DELAY_SECONDS.get(),
            NarutoConfig.ITEM_STAT_BONUS_CAP_PERCENT.get(),
            NarutoConfig.ITEM_STAT_BONUS_CAP_MIN.get(),
            extractItemStatBonuses(ninjaData),
            NarutoConfig.STAMINA_ENABLED.get(),
            NarutoConfig.STAMINA_BASE_MAX.get().floatValue(),
            NarutoConfig.STAMINA_EXHAUSTED_RECOVERY_THRESHOLD.get().floatValue(),
            ninjaData != null ? ninjaData.getItemMaxStaminaBonus() : 0.0F
        );
    }

    private static int[] extractItemStatBonuses(INinjaData ninjaData) {
        NinjaStat[] stats = NinjaStat.values();
        int[] bonuses = new int[stats.length];
        if (ninjaData != null) {
            for (int i = 0; i < stats.length; i++) {
                bonuses[i] = ninjaData.getItemStatBonus(stats[i]);
            }
        }
        return bonuses;
    }

    private SyncNinjaDataPacket(
        CompoundNBT data,
        int costBase,
        int costInterval,
        int costIncrease,
        float playerMaxElemRes,
        int clanBonusBase,
        double clanBonusPercent,
        double semClaTpDiscount,
        double statCurveScaleS,
        double statCurveCoefC,
        double jutsuCostNinScaleK,
        float espMaxChakraPerPoint,
        float chargeRateMult,
        float combatRegenMult,
        double combatRegenDelaySeconds,
        int itemStatCapPercent,
        int itemStatCapMin,
        int[] itemStatBonuses,
        boolean staminaEnabled,
        float staminaBaseMax,
        float staminaExhaustedThreshold,
        float itemMaxStaminaBonus
    ) {
        this.data = data == null ? new CompoundNBT() : data;
        this.costBase = costBase;
        this.costInterval = costInterval;
        this.costIncrease = costIncrease;
        this.playerMaxElemRes = playerMaxElemRes;
        this.clanBonusBase = clanBonusBase;
        this.clanBonusPercent = clanBonusPercent;
        this.semClaTpDiscount = semClaTpDiscount;
        this.statCurveScaleS = statCurveScaleS;
        this.statCurveCoefC = statCurveCoefC;
        this.jutsuCostNinScaleK = jutsuCostNinScaleK;
        this.espMaxChakraPerPoint = espMaxChakraPerPoint;
        this.chargeRateMult = chargeRateMult;
        this.combatRegenMult = combatRegenMult;
        this.combatRegenDelaySeconds = combatRegenDelaySeconds;
        this.itemStatCapPercent = itemStatCapPercent;
        this.itemStatCapMin = itemStatCapMin;
        int len = NinjaStat.values().length;
        this.itemStatBonuses = new int[len];
        if (itemStatBonuses != null) {
            System.arraycopy(itemStatBonuses, 0, this.itemStatBonuses, 0, Math.min(len, itemStatBonuses.length));
        }
        this.staminaEnabled = staminaEnabled;
        this.staminaBaseMax = staminaBaseMax;
        this.staminaExhaustedThreshold = staminaExhaustedThreshold;
        this.itemMaxStaminaBonus = itemMaxStaminaBonus;
    }

    public static void encode(SyncNinjaDataPacket msg, PacketBuffer buf) {
        buf.writeNbt(msg.data);
        buf.writeVarInt(msg.costBase);
        buf.writeVarInt(msg.costInterval);
        buf.writeVarInt(msg.costIncrease);
        buf.writeFloat(msg.playerMaxElemRes);
        buf.writeVarInt(msg.clanBonusBase);
        buf.writeDouble(msg.clanBonusPercent);
        buf.writeDouble(msg.semClaTpDiscount);
        buf.writeDouble(msg.statCurveScaleS);
        buf.writeDouble(msg.statCurveCoefC);
        buf.writeDouble(msg.jutsuCostNinScaleK);
        buf.writeFloat(msg.espMaxChakraPerPoint);
        buf.writeFloat(msg.chargeRateMult);
        buf.writeFloat(msg.combatRegenMult);
        buf.writeDouble(msg.combatRegenDelaySeconds);
        buf.writeVarInt(msg.itemStatCapPercent);
        buf.writeVarInt(msg.itemStatCapMin);
        for (int bonus : msg.itemStatBonuses) {
            buf.writeVarInt(Math.max(0, bonus));
        }
        buf.writeBoolean(msg.staminaEnabled);
        buf.writeFloat(msg.staminaBaseMax);
        buf.writeFloat(msg.staminaExhaustedThreshold);
        buf.writeFloat(msg.itemMaxStaminaBonus);
    }

    public static SyncNinjaDataPacket decode(PacketBuffer buf) {
        CompoundNBT nbt = buf.readNbt();
        int costBase = buf.readVarInt();
        int costInterval = buf.readVarInt();
        int costIncrease = buf.readVarInt();
        float maxElem = buf.readFloat();
        int clanBase = buf.readVarInt();
        double clanPct = buf.readDouble();
        double semCla = buf.readDouble();
        double s = buf.readDouble();
        double c = buf.readDouble();
        double k = buf.readDouble();
        float espCk = buf.readFloat();
        float chgMult = buf.readFloat();
        float cbtMult = buf.readFloat();
        double cbtDelay = buf.readDouble();
        int capPct = buf.readVarInt();
        int capMin = buf.readVarInt();
        int[] itemBonuses = new int[NinjaStat.values().length];
        for (int i = 0; i < itemBonuses.length; i++) {
            itemBonuses[i] = buf.readVarInt();
        }
        boolean staminaEnabled = buf.readBoolean();
        float staminaBaseMax = buf.readFloat();
        float staminaExhaustedThreshold = buf.readFloat();
        float itemMaxStaminaBonus = buf.readFloat();
        return new SyncNinjaDataPacket(
            nbt, costBase, costInterval, costIncrease, maxElem,
            clanBase, clanPct, semCla, s, c, k,
            espCk, chgMult, cbtMult, cbtDelay,
            capPct, capMin, itemBonuses,
            staminaEnabled, staminaBaseMax, staminaExhaustedThreshold, itemMaxStaminaBonus
        );
    }

    public static void handle(SyncNinjaDataPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() ->
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientNinjaData.applySync(
                    msg.data, msg.costBase, msg.costInterval, msg.costIncrease, msg.playerMaxElemRes,
                    msg.clanBonusBase, msg.clanBonusPercent, msg.semClaTpDiscount,
                    msg.statCurveScaleS, msg.statCurveCoefC, msg.jutsuCostNinScaleK,
                    msg.espMaxChakraPerPoint, msg.chargeRateMult, msg.combatRegenMult, msg.combatRegenDelaySeconds,
                    msg.itemStatCapPercent, msg.itemStatCapMin, msg.itemStatBonuses,
                    msg.staminaEnabled, msg.staminaBaseMax, msg.staminaExhaustedThreshold, msg.itemMaxStaminaBonus
                )
            )
        );
        ctx.setPacketHandled(true);
    }
}
