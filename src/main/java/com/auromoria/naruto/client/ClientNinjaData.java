package com.auromoria.naruto.client;

import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaData;
import com.auromoria.naruto.core.NinjaFormulas;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.nbt.CompoundNBT;

import java.util.Map;

public final class ClientNinjaData {
    private static int syncedCostBase = 2;
    private static int syncedCostInterval = 2;
    private static int syncedCostIncrease = 1;
    private static float syncedMaxElementalResistance = 75.0F;
    private static int syncedClanBonusBase = NinjaFormulas.DEFAULT_CLAN_BONUS_BASE;
    private static double syncedClanBonusPercent = NinjaFormulas.DEFAULT_CLAN_BONUS_PERCENT;
    private static double syncedSemClaTpDiscount = NinjaFormulas.DEFAULT_SEM_CLA_UNIVERSAL_TP_DISCOUNT;
    private static double syncedStatCurveScaleS = NinjaFormulas.DEFAULT_STAT_CURVE_S;
    private static double syncedStatCurveCoefC = NinjaFormulas.DEFAULT_STAT_CURVE_C;
    private static double syncedJutsuCostNinScaleK = NinjaFormulas.DEFAULT_JUTSU_COST_NIN_SCALE_K;
    private static float syncedEspMaxChakraPerPoint = NinjaFormulas.DEFAULT_ESP_MAX_CHAKRA_PER_PT;
    private static float syncedChargeRateMult = NinjaFormulas.DEFAULT_CHARGE_RATE_MULT;
    private static float syncedCombatRegenMult = NinjaFormulas.DEFAULT_COMBAT_REGEN_MULT;
    private static double syncedCombatRegenDelaySeconds = NinjaFormulas.DEFAULT_COMBAT_REGEN_DELAY_SEC;
    private static int syncedItemStatCapPercent = 0;
    private static int syncedItemStatCapMin = 20;
    private static boolean syncedStaminaEnabled = true;
    private static float syncedStaminaBaseMax = NinjaFormulas.DEFAULT_BASE_MAX_STAMINA;
    private static float syncedStaminaExhaustedThreshold = NinjaFormulas.DEFAULT_STAMINA_EXHAUSTED_THRESHOLD;

    private static final INinjaData CACHED_DATA = new NinjaData() {
        @Override
        protected int getStatUpgradeCostForTotal(int totalAllocated) {
            return NinjaStat.calculateUpgradeCost(totalAllocated, syncedCostBase, syncedCostInterval, syncedCostIncrease);
        }

        @Override
        protected float getMaxElementalResistanceCap() {
            return syncedMaxElementalResistance;
        }

        @Override
        protected int getClanBonusBase() {
            return syncedClanBonusBase;
        }

        @Override
        protected double getClanBonusPercent() {
            return syncedClanBonusPercent;
        }

        @Override
        protected double getSemClaUniversalTpDiscount() {
            return syncedSemClaTpDiscount;
        }

        @Override
        protected double getStatCurveScaleS() {
            return syncedStatCurveScaleS;
        }

        @Override
        protected double getStatCurveCoefC() {
            return syncedStatCurveCoefC;
        }

        @Override
        public double getJutsuCostNinScaleK() {
            return syncedJutsuCostNinScaleK;
        }

        @Override
        protected float getEspMaxChakraPerPoint() {
            return syncedEspMaxChakraPerPoint;
        }

        @Override
        protected float getChargeRateMult() {
            return syncedChargeRateMult;
        }

        @Override
        protected float getCombatRegenMult() {
            return syncedCombatRegenMult;
        }

        @Override
        protected double getCombatRegenDelaySeconds() {
            return syncedCombatRegenDelaySeconds;
        }

        @Override
        protected int getItemStatBonusCapPercent() {
            return syncedItemStatCapPercent;
        }

        @Override
        protected int getItemStatBonusCapMin() {
            return syncedItemStatCapMin;
        }

        @Override
        protected float getBaseMaxStamina() {
            return syncedStaminaBaseMax;
        }

        @Override
        protected float getStaminaExhaustedRecoveryThreshold() {
            return syncedStaminaExhaustedThreshold;
        }
    };

    private ClientNinjaData() {
    }

    public static void applySync(
        CompoundNBT nbt,
        int costBase,
        int costInterval,
        int costIncrease,
        float maxElemRes,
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
        syncedCostBase = Math.max(1, costBase);
        syncedCostInterval = Math.max(1, costInterval);
        syncedCostIncrease = Math.max(0, costIncrease);
        syncedMaxElementalResistance = Math.max(0.0F, Math.min(100.0F, maxElemRes));
        syncedClanBonusBase = Math.max(0, clanBonusBase);
        syncedClanBonusPercent = Math.max(0.0D, clanBonusPercent);
        syncedSemClaTpDiscount = Math.max(0.0D, Math.min(0.80D, semClaTpDiscount));
        syncedStatCurveScaleS = Math.max(1.0D, statCurveScaleS);
        syncedStatCurveCoefC = Math.max(0.0D, statCurveCoefC);
        syncedJutsuCostNinScaleK = Math.max(0.0D, jutsuCostNinScaleK);
        syncedEspMaxChakraPerPoint = Math.max(0.0F, espMaxChakraPerPoint);
        syncedChargeRateMult = Math.max(0.05F, chargeRateMult);
        syncedCombatRegenMult = Math.max(0.0F, combatRegenMult);
        syncedCombatRegenDelaySeconds = Math.max(0.0D, combatRegenDelaySeconds);
        syncedItemStatCapPercent = Math.max(0, itemStatCapPercent);
        syncedItemStatCapMin = Math.max(0, itemStatCapMin);
        syncedStaminaEnabled = staminaEnabled;
        syncedStaminaBaseMax = Math.max(1.0F, staminaBaseMax);
        syncedStaminaExhaustedThreshold = Math.max(0.0F, staminaExhaustedThreshold);

        boolean charging = CACHED_DATA.isChargingChakra();
        boolean sharingan = CACHED_DATA.isSharinganActive();
        long sharinganExp = CACHED_DATA.getSharinganExpireTick();
        boolean byakugan = CACHED_DATA.isByakuganActive();
        long rasengan = CACHED_DATA.getRasenganExpireTick();
        boolean stoneArmor = CACHED_DATA.isStoneArmorActive();
        long stoneArmorExp = CACHED_DATA.getStoneArmorExpireTick();
        long shunshin = CACHED_DATA.getShunshinExpireTick();
        long chakraMirror = CACHED_DATA.getChakraMirrorExpireTick();
        long giantRasengan = CACHED_DATA.getGiantRasenganExpireTick();

        CACHED_DATA.deserializeNBT(nbt);

        CACHED_DATA.clearItemStatBonuses();
        if (itemStatBonuses != null) {
            NinjaStat[] stats = NinjaStat.values();
            for (int i = 0; i < stats.length && i < itemStatBonuses.length; i++) {
                CACHED_DATA.setItemStatBonus(stats[i], itemStatBonuses[i]);
            }
        }
        CACHED_DATA.setItemMaxStaminaBonus(itemMaxStaminaBonus);

        CACHED_DATA.setChargingChakra(charging);
        CACHED_DATA.setSharinganActive(sharingan);
        CACHED_DATA.setSharinganExpireTick(sharinganExp);
        CACHED_DATA.setByakuganActive(byakugan);
        CACHED_DATA.setRasenganExpireTick(rasengan);
        CACHED_DATA.setStoneArmorActive(stoneArmor);
        CACHED_DATA.setStoneArmorExpireTick(stoneArmorExp);
        CACHED_DATA.setShunshinExpireTick(shunshin);
        CACHED_DATA.setChakraMirrorExpireTick(chakraMirror);
        CACHED_DATA.setGiantRasenganExpireTick(giantRasengan);
    }

    public static void applyChakraSync(float currentChakra, boolean charging) {
        CACHED_DATA.setCurrentChakra(currentChakra);
        CACHED_DATA.setChargingChakra(charging);
    }

    public static void applyStaminaSync(float currentStamina, boolean exhausted) {
        CACHED_DATA.setStaminaExhausted(exhausted);
        CACHED_DATA.setCurrentStamina(currentStamina);
    }

    public static boolean isStaminaEnabled() {
        return syncedStaminaEnabled;
    }

    public static void applySkillStateSync(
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
        CACHED_DATA.setSharinganActive(sharinganActive);
        CACHED_DATA.setSharinganExpireTick(sharinganExpireTick);
        CACHED_DATA.setByakuganActive(byakuganActive);
        CACHED_DATA.setRasenganExpireTick(rasenganExpireTick);
        CACHED_DATA.setStoneArmorActive(stoneArmorActive);
        CACHED_DATA.setStoneArmorExpireTick(stoneArmorExpireTick);
        CACHED_DATA.setShunshinExpireTick(shunshinExpireTick);
        CACHED_DATA.setChakraMirrorExpireTick(chakraMirrorExpireTick);
        CACHED_DATA.setGiantRasenganExpireTick(giantRasenganExpireTick);
        CACHED_DATA.setAshuraModeActive(ashuraModeActive);
        if (mokutonShieldExpireTick > 0L) {
            CACHED_DATA.activateMokutonShield(1.0F, mokutonShieldExpireTick);
        } else {
            CACHED_DATA.clearMokutonShield();
        }
        if (woodForestExpireTick > 0L) {
            CACHED_DATA.startWoodForest(0.0D, 0.0D, 0.0D, 1.0D, woodForestExpireTick);
        } else {
            CACHED_DATA.clearWoodForest();
        }
        if (kaitenExpireTick > 0L) {
            CACHED_DATA.triggerKaiten(kaitenExpireTick - 1L, 1L, 0L);
        } else {
            CACHED_DATA.clearKaitenState();
        }
        for (SkillNode node : SkillRegistry.allSelectable()) {
            long until = cooldowns.getOrDefault(node.getId(), 0L);
            CACHED_DATA.setSkillCooldownUntil(node.getId(), until);
        }
    }

    public static INinjaData get() {
        return CACHED_DATA;
    }
}
