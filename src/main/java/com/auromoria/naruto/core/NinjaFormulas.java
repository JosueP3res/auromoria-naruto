package com.auromoria.naruto.core;

/**
 * Fórmulas matemáticas puras do mod (sem dependências de Minecraft/Forge),
 * permitindo simulação e testes unitários automatizados.
 * Etapa 3A: fórmulas configuráveis com padrões da proposta 3A.
 */
public final class NinjaFormulas {
    public static final double VANILLA_BASE_PLAYER_HEALTH = 20.0D;
    public static final double DEFAULT_BASE_HEALTH = 30.0D;
    public static final double DEFAULT_HP_PER_TOTAL_STAT = 1.25D;
    public static final double DEFAULT_HP_PER_VIT = 1.65D;
    public static final double DEFAULT_CORPO_CALEJADO_HP_PCT = 0.05D;
    public static final double DEFAULT_UZUMAKI_HP_PCT = 0.075D;
    public static final double DEFAULT_SENJU_HP_PCT = 0.04D;

    public static final int DEFAULT_CLAN_BONUS_BASE = 4;
    public static final double DEFAULT_CLAN_BONUS_PERCENT = 0.04D;
    public static final double DEFAULT_SEM_CLA_UNIVERSAL_TP_DISCOUNT = 0.20D;

    public static final double DEFAULT_STAT_CURVE_S = 100.0D;
    public static final double DEFAULT_STAT_CURVE_C = 0.5D;
    public static final double DEFAULT_JUTSU_COST_NIN_SCALE_K = 1.0D;
    public static final float DEFAULT_ESP_MAX_CHAKRA_PER_PT = 10.0F;
    public static final float DEFAULT_COMBAT_REGEN_MULT = 0.25F;
    public static final double DEFAULT_COMBAT_REGEN_DELAY_SEC = 6.0D;
    public static final float DEFAULT_CHARGE_RATE_MULT = 0.5F;
    public static final double DEFAULT_CHARGE_INTERRUPT_SEC = 1.5D;
    public static final float DEFAULT_CONSECUTIVE_CAST_PENALTY = 0.25F;
    public static final double DEFAULT_CONSECUTIVE_CAST_WINDOW_SEC = 10.0D;

    public static final double DEFAULT_TAI_DAMAGE_PER_PT = 0.13D;
    public static final double DEFAULT_BASE_FIST_BONUS = 1.0D;
    public static final double MAX_AGI_ATTACK_SPEED_BONUS = 4.0D;
    public static final double DEFAULT_AGI_DODGE_ASYMPTOTE = 0.28D;
    public static final double DEFAULT_AGI_DODGE_SCALE = 120.0D;
    public static final double DEFAULT_MAX_DODGE_CHANCE = 0.35D;
    public static final double DEFAULT_MAX_PROJ_JUTSU_DODGE_CHANCE = 0.50D;
    public static final double DEFAULT_AGI_CDR_MAX = 0.35D;
    public static final double DEFAULT_AGI_CDR_SCALE = 150.0D;
    public static final double DEFAULT_AGI_SPEED_MAX = 0.60D;
    public static final double DEFAULT_AGI_SPEED_SCALE = 150.0D;

    public static final double DEFAULT_VIT_DEF_COEF = 0.35D;
    public static final double DEFAULT_CORPO_DEF_X = 12.0D;
    public static final double DEFAULT_SENJU_DEF_X = 7.0D;

    public static final float DEFAULT_BASE_MAX_STAMINA = 100.0F;
    public static final float DEFAULT_STAMINA_SPRINT_COST_PER_SEC = 4.0F;
    public static final float DEFAULT_STAMINA_JUMP_COST = 2.5F;
    public static final float DEFAULT_STAMINA_MELEE_COST = 4.5F;
    public static final int DEFAULT_STAMINA_MELEE_COOLDOWN_TICKS = 10;
    public static final float DEFAULT_STAMINA_REGEN_PER_SEC = 9.0F;
    public static final double DEFAULT_STAMINA_REGEN_DELAY_SEC = 1.5D;
    public static final float DEFAULT_STAMINA_EXHAUSTED_THRESHOLD = 15.0F;

    public static final float MIN_CHAKRA_COST_MULTIPLIER = 0.40F;

    private NinjaFormulas() {
    }

    // === 1. Progressão de Custo, Reembolso de TP e Bônus de Clã ===

    public static int calculateClanStatBonusPool(int totalAllocatedPoints, int bonusBase, double bonusPercent) {
        int safeTotal = Math.max(0, totalAllocatedPoints);
        int safeBase = Math.max(0, bonusBase);
        double safePct = Math.max(0.0D, bonusPercent);
        return safeBase + (int) Math.round(safeTotal * safePct);
    }

    public static int[] distributeBonusPool(int pool, double[] shares) {
        int[] out = new int[shares.length];
        if (pool <= 0 || shares.length == 0) {
            return out;
        }
        double sumShares = 0.0D;
        for (double s : shares) {
            sumShares += Math.max(0.0D, s);
        }
        if (sumShares <= 0.0D) {
            return out;
        }
        double[] rem = new double[shares.length];
        int used = 0;
        for (int i = 0; i < shares.length; i++) {
            double raw = pool * (Math.max(0.0D, shares[i]) / sumShares);
            out[i] = (int) Math.floor(raw);
            rem[i] = raw - out[i];
            used += out[i];
        }
        int left = pool - used;
        for (int step = 0; step < left; step++) {
            int bestIdx = 0;
            for (int i = 1; i < shares.length; i++) {
                if (rem[i] > rem[bestIdx]) {
                    bestIdx = i;
                }
            }
            out[bestIdx]++;
            rem[bestIdx] = -1.0D;
        }
        return out;
    }

    public static int calculateEffectiveNodeTpCost(int baseCost, boolean isSemCla, boolean isUniversalNode, double discount) {
        int safeBase = Math.max(0, baseCost);
        if (!isSemCla || !isUniversalNode || safeBase == 0) {
            return safeBase;
        }
        double clamped = Math.max(0.0D, Math.min(0.80D, discount));
        return Math.max(1, (int) Math.round(safeBase * (1.0D - clamped)));
    }

    /**
     * Curva de retorno decrescente para pontos de VIT, TAI, NIN e ESP:
     * efetivo = pontos * S / (S + c * pontos).
     */
    public static double calculateCurvedStatPoints(double rawEffectivePoints, double scaleS, double coefC) {
        double safePts = Math.max(0.0D, rawEffectivePoints);
        if (safePts <= 0.0D || coefC <= 0.0D || scaleS <= 0.0D) {
            return safePts;
        }
        return (safePts * scaleS) / (scaleS + (coefC * safePts));
    }

    public static double calculateCurvedStatPoints(double rawEffectivePoints) {
        return calculateCurvedStatPoints(rawEffectivePoints, DEFAULT_STAT_CURVE_S, DEFAULT_STAT_CURVE_C);
    }

    /**
     * Custo de chakra dos jutsus escalado pelo multiplicador de Ninjutsu:
     * base * (1 + k * (ninMult - 1)).
     */
    public static float calculateScaledJutsuChakraCost(float baseCost, float ninjutsuMultiplier, double ninScaleK) {
        float safeBase = Math.max(0.0F, baseCost);
        if (safeBase <= 0.0F) {
            return 0.0F;
        }
        double ninExtra = Math.max(0.0D, ninjutsuMultiplier - 1.0F);
        double scale = 1.0D + (Math.max(0.0D, ninScaleK) * ninExtra);
        return (float) (safeBase * scale);
    }

    public static float calculateScaledJutsuChakraCost(float baseCost, float ninjutsuMultiplier) {
        return calculateScaledJutsuChakraCost(baseCost, ninjutsuMultiplier, DEFAULT_JUTSU_COST_NIN_SCALE_K);
    }

    public static float calculateConsecutiveCastMultiplier(int priorCastsInWindow, boolean enabled, float penaltyPerCast) {
        if (!enabled || priorCastsInWindow <= 0 || penaltyPerCast <= 0.0F) {
            return 1.0F;
        }
        return 1.0F + (priorCastsInWindow * penaltyPerCast);
    }

    public static int calculateUpgradeCost(int totalAllocatedPoints, int baseCost, int stepInterval, int stepIncrease) {
        int safeTotal = Math.max(0, totalAllocatedPoints);
        int safeBase = Math.max(1, baseCost);
        int safeInterval = Math.max(1, stepInterval);
        int safeIncrease = Math.max(0, stepIncrease);
        long cost = (long) safeBase + ((long) (safeTotal / safeInterval) * safeIncrease);
        return (int) Math.min(Integer.MAX_VALUE, cost);
    }

    public static int calculateTotalRefund(int totalAllocatedPoints, int baseCost, int stepInterval, int stepIncrease) {
        int safeTotal = Math.max(0, totalAllocatedPoints);
        long refunded = 0L;
        for (int i = 0; i < safeTotal; i++) {
            refunded += calculateUpgradeCost(i, baseCost, stepInterval, stepIncrease);
            if (refunded >= Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }
        }
        return (int) refunded;
    }

    // === 2. Vida e Atributos Base ===

    public static double calculateTotalMaxHealth(
        int totalAllocatedPoints,
        double curvedVitalidade,
        double baseHealth,
        double hpPerTotalPoint,
        double hpPerVitalidade,
        boolean hasCorpoCalejado,
        double corpoCalejadoPercent,
        boolean hasUzumakiLacos,
        double uzumakiPercent,
        boolean hasSenjuHeranca,
        double senjuPercent
    ) {
        double hp = Math.max(1.0D, baseHealth)
            + (Math.max(0, totalAllocatedPoints) * Math.max(0.0D, hpPerTotalPoint))
            + (Math.max(0.0D, curvedVitalidade) * Math.max(0.0D, hpPerVitalidade));
        if (hasCorpoCalejado) {
            hp *= (1.0D + Math.max(0.0D, corpoCalejadoPercent));
        }
        if (hasUzumakiLacos) {
            hp *= (1.0D + Math.max(0.0D, uzumakiPercent));
        }
        if (hasSenjuHeranca) {
            hp *= (1.0D + Math.max(0.0D, senjuPercent));
        }
        return hp;
    }

    public static double calculateTotalMaxHealth(
        int totalAllocatedPoints,
        int effectiveVitalidade,
        boolean hasCorpoCalejado,
        boolean hasUzumakiLacos,
        boolean hasSenjuHeranca
    ) {
        return calculateTotalMaxHealth(
            totalAllocatedPoints,
            calculateCurvedStatPoints(effectiveVitalidade),
            DEFAULT_BASE_HEALTH,
            DEFAULT_HP_PER_TOTAL_STAT,
            DEFAULT_HP_PER_VIT,
            hasCorpoCalejado,
            DEFAULT_CORPO_CALEJADO_HP_PCT,
            hasUzumakiLacos,
            DEFAULT_UZUMAKI_HP_PCT,
            hasSenjuHeranca,
            DEFAULT_SENJU_HP_PCT
        );
    }

    public static double calculateHealthAttributeModifier(
        int totalAllocatedPoints,
        double curvedVitalidade,
        double baseHealth,
        double hpPerTotalPoint,
        double hpPerVitalidade,
        boolean hasCorpoCalejado,
        double corpoCalejadoPercent,
        boolean hasUzumakiLacos,
        double uzumakiPercent,
        boolean hasSenjuHeranca,
        double senjuPercent
    ) {
        double total = calculateTotalMaxHealth(
            totalAllocatedPoints, curvedVitalidade, baseHealth, hpPerTotalPoint, hpPerVitalidade,
            hasCorpoCalejado, corpoCalejadoPercent, hasUzumakiLacos, uzumakiPercent, hasSenjuHeranca, senjuPercent
        );
        return Math.max(0.0D, total - VANILLA_BASE_PLAYER_HEALTH);
    }

    public static double calculateAttackDamageBonus(double curvedTaijutsu, double taiPerPoint, double baseFistBonus) {
        return Math.max(0.0D, baseFistBonus) + (Math.max(0.0D, curvedTaijutsu) * Math.max(0.0D, taiPerPoint));
    }

    public static double calculateAttackDamageBonus(int effectiveTaijutsu) {
        return calculateAttackDamageBonus(calculateCurvedStatPoints(effectiveTaijutsu), DEFAULT_TAI_DAMAGE_PER_PT, DEFAULT_BASE_FIST_BONUS);
    }

    public static double calculateMoveSpeedBonus(
        int effectiveAgilidade,
        boolean hasPassoSilencioso,
        double maxBonus,
        double halfScale,
        double passoBonus
    ) {
        int safeAgi = Math.max(0, effectiveAgilidade);
        double safeScale = Math.max(1.0D, halfScale);
        double safeMax = Math.max(0.0D, maxBonus);
        double agiGain = safeMax * (safeAgi / (safeAgi + safeScale));
        double total = agiGain + (hasPassoSilencioso ? Math.max(0.0D, passoBonus) : 0.0D);
        return Math.min(safeMax, total);
    }

    public static double calculateMoveSpeedBonus(int effectiveAgilidade, boolean hasPassoSilencioso) {
        return calculateMoveSpeedBonus(effectiveAgilidade, hasPassoSilencioso, DEFAULT_AGI_SPEED_MAX, DEFAULT_AGI_SPEED_SCALE, 0.05D);
    }

    public static double calculateAttackSpeedBonus(int effectiveAgilidade, boolean sharinganActive) {
        double bonus = Math.min(MAX_AGI_ATTACK_SPEED_BONUS, Math.max(0, effectiveAgilidade) * 0.02D);
        if (sharinganActive) {
            bonus += 0.6D;
        }
        return bonus;
    }

    public static double calculateCooldownReduction(int effectiveAgilidade, double maxCdr, double halfScale) {
        int safeAgi = Math.max(0, effectiveAgilidade);
        double safeMax = Math.max(0.0D, Math.min(0.80D, maxCdr));
        double safeScale = Math.max(1.0D, halfScale);
        return safeMax * (safeAgi / (safeAgi + safeScale));
    }

    public static float calculateCooldownMultiplier(int effectiveAgilidade, double maxCdr, double halfScale) {
        return (float) Math.max(0.20D, 1.0D - calculateCooldownReduction(effectiveAgilidade, maxCdr, halfScale));
    }

    // === 3. Chakra ===

    public static float calculateMaxChakra(
        double curvedEspirito,
        float perEsp,
        boolean hasMoldagemBasica,
        boolean hasReservaProfunda,
        boolean hasUzumakiLacos,
        boolean hasHyugaChakraRefinado,
        float hyugaChakraRefinadoPct,
        boolean hasUzumakiChakraDenso,
        float uzumakiChakraDensoPct
    ) {
        float base = 100.0F + ((float) Math.max(0.0D, curvedEspirito) * Math.max(0.0F, perEsp));
        if (hasMoldagemBasica) {
            base += 25.0F;
        }
        float multiplier = 1.0F;
        if (hasReservaProfunda) {
            multiplier += 0.15F;
        }
        if (hasUzumakiLacos) {
            multiplier += 0.20F;
        }
        if (hasHyugaChakraRefinado && hyugaChakraRefinadoPct > 0.0F) {
            multiplier += (hyugaChakraRefinadoPct / 100.0F);
        }
        if (hasUzumakiChakraDenso && uzumakiChakraDensoPct > 0.0F) {
            multiplier += (uzumakiChakraDensoPct / 100.0F);
        }
        return base * multiplier;
    }

    public static float calculateMaxChakra(
        double curvedEspirito,
        float perEsp,
        boolean hasMoldagemBasica,
        boolean hasReservaProfunda,
        boolean hasUzumakiLacos,
        boolean hasHyugaChakraRefinado,
        float hyugaChakraRefinadoPct
    ) {
        return calculateMaxChakra(
            curvedEspirito, perEsp, hasMoldagemBasica, hasReservaProfunda, hasUzumakiLacos,
            hasHyugaChakraRefinado, hyugaChakraRefinadoPct, false, 0.0F
        );
    }

    public static float calculateMaxChakra(
        double curvedEspirito,
        float perEsp,
        boolean hasMoldagemBasica,
        boolean hasReservaProfunda,
        boolean hasUzumakiLacos
    ) {
        return calculateMaxChakra(curvedEspirito, perEsp, hasMoldagemBasica, hasReservaProfunda, hasUzumakiLacos, false, 0.0F);
    }

    public static float calculateMaxChakra(double curvedEspirito, boolean hasMoldagemBasica, boolean hasReservaProfunda, boolean hasUzumakiLacos) {
        return calculateMaxChakra(curvedEspirito, DEFAULT_ESP_MAX_CHAKRA_PER_PT, hasMoldagemBasica, hasReservaProfunda, hasUzumakiLacos);
    }

    public static float calculateMaxChakra(int effectiveEspirito, boolean hasMoldagemBasica, boolean hasReservaProfunda, boolean hasUzumakiLacos) {
        return calculateMaxChakra(calculateCurvedStatPoints(effectiveEspirito), DEFAULT_ESP_MAX_CHAKRA_PER_PT, hasMoldagemBasica, hasReservaProfunda, hasUzumakiLacos);
    }

    public static float calculateChakraRegenPerSecond(
        double curvedEspirito,
        boolean hasControleRefinado,
        float baseRegen,
        float perEspirito,
        float controleBonus
    ) {
        float regen = Math.max(0.0F, baseRegen) + ((float) Math.max(0.0D, curvedEspirito) * Math.max(0.0F, perEspirito));
        if (hasControleRefinado) {
            regen += Math.max(0.0F, controleBonus);
        }
        return regen;
    }

    public static float calculateChakraRegenPerSecond(int effectiveEspirito, boolean hasControleRefinado) {
        return calculateChakraRegenPerSecond(calculateCurvedStatPoints(effectiveEspirito), hasControleRefinado, 1.2F, 0.14F, 1.2F);
    }

    public static float applyLowChakraRegenBonus(
        float regenPerSec,
        float currentChakra,
        float maxChakra,
        boolean hasRetornoChakra,
        float thresholdPercent,
        float bonusPercent
    ) {
        float safeRegen = Math.max(0.0F, regenPerSec);
        if (!hasRetornoChakra || maxChakra <= 0.0F || bonusPercent <= 0.0F) {
            return safeRegen;
        }
        float ratio = currentChakra / maxChakra;
        if (ratio < Math.max(0.0F, Math.min(1.0F, thresholdPercent / 100.0F))) {
            return safeRegen * (1.0F + (bonusPercent / 100.0F));
        }
        return safeRegen;
    }

    public static float calculateChakraControlCostMultiplier(boolean hasRespiracaoControlada, float reductionPercent) {
        if (!hasRespiracaoControlada || reductionPercent <= 0.0F) {
            return 1.0F;
        }
        float clamped = Math.max(0.0F, Math.min(90.0F, reductionPercent));
        return Math.max(0.10F, 1.0F - (clamped / 100.0F));
    }

    public static int calculateReducedDebuffDurationTicks(int baseTicks, boolean hasMenteCalma, float reductionPercent) {
        return calculateCombinedReducedDebuffDurationTicks(
            baseTicks,
            hasMenteCalma ? reductionPercent : 0.0F,
            50.0F
        );
    }

    public static float calculateCombinedDebuffReductionPercent(
        boolean hasMenteCalma,
        float menteCalmaPct,
        boolean hasMenteSerena,
        float menteSerenaPct,
        float maxCapPercent
    ) {
        float sum = 0.0F;
        if (hasMenteCalma && menteCalmaPct > 0.0F) {
            sum += menteCalmaPct;
        }
        if (hasMenteSerena && menteSerenaPct > 0.0F) {
            sum += menteSerenaPct;
        }
        float cap = Math.max(0.0F, Math.min(90.0F, maxCapPercent));
        return Math.max(0.0F, Math.min(cap, sum));
    }

    public static int calculateCombinedReducedDebuffDurationTicks(int baseTicks, float totalReductionPercent, float maxCapPercent) {
        if (baseTicks <= 0) {
            return 0;
        }
        float clamped = Math.max(0.0F, Math.min(Math.max(0.0F, Math.min(90.0F, maxCapPercent)), totalReductionPercent));
        if (clamped <= 0.0F) {
            return baseTicks;
        }
        return Math.max(1, Math.round(baseTicks * (1.0F - (clamped / 100.0F))));
    }

    public static int calculateExtendedPositiveDurationTicks(int baseTicks, boolean hasMenteSerena, float bonusPercent) {
        if (baseTicks <= 0 || !hasMenteSerena || bonusPercent <= 0.0F) {
            return baseTicks;
        }
        return Math.max(1, Math.round(baseTicks * (1.0F + (bonusPercent / 100.0F))));
    }

    public static int calculateExtendedControlDurationTicks(int baseTicks, boolean hasSelosAprimorados, float bonusPercent) {
        if (baseTicks <= 0) {
            return 0;
        }
        if (!hasSelosAprimorados || bonusPercent <= 0.0F) {
            return baseTicks;
        }
        return Math.max(1, Math.round(baseTicks * (1.0F + (bonusPercent / 100.0F))));
    }

    public static float calculateControlCooldownMultiplier(boolean hasMestreDosSelos, float reductionPercent) {
        if (!hasMestreDosSelos || reductionPercent <= 0.0F) {
            return 1.0F;
        }
        float clamped = Math.max(0.0F, Math.min(80.0F, reductionPercent));
        return Math.max(0.20F, 1.0F - (clamped / 100.0F));
    }

    public static float calculateLongaJornadaDamageReductionPercent(
        long elapsedCombatTicks,
        boolean hasLongaJornada,
        double delaySec,
        double stepSec,
        double stepPercent,
        double maxPercent
    ) {
        if (!hasLongaJornada || elapsedCombatTicks <= 0L || stepSec <= 0.0D || stepPercent <= 0.0D || maxPercent <= 0.0D) {
            return 0.0F;
        }
        long delayTicks = Math.max(0L, Math.round(delaySec * 20.0D));
        if (elapsedCombatTicks < delayTicks) {
            return 0.0F;
        }
        long stepTicks = Math.max(1L, Math.round(stepSec * 20.0D));
        long steps = (elapsedCombatTicks - delayTicks) / stepTicks;
        if (steps <= 0L) {
            return 0.0F;
        }
        return (float) Math.min(maxPercent, steps * stepPercent);
    }

    public static float calculateSharinganUpkeepPerSecond(
        float baseUpkeep,
        boolean hasTwoTomoe,
        float twoTomoeBonusUpkeep,
        boolean hasEficienciaSharingan,
        float reductionPercent
    ) {
        float total = Math.max(0.0F, baseUpkeep) + (hasTwoTomoe ? Math.max(0.0F, twoTomoeBonusUpkeep) : 0.0F);
        if (hasEficienciaSharingan && reductionPercent > 0.0F) {
            float clamped = Math.max(0.0F, Math.min(90.0F, reductionPercent));
            total *= (1.0F - (clamped / 100.0F));
        }
        return Math.max(0.0F, total);
    }

    public static float calculateKatonCostMultiplier(boolean hasChakraDoFogo, float reductionPercent) {
        if (!hasChakraDoFogo || reductionPercent <= 0.0F) {
            return 1.0F;
        }
        float clamped = Math.max(0.0F, Math.min(80.0F, reductionPercent));
        return Math.max(0.20F, 1.0F - (clamped / 100.0F));
    }

    public static float calculateCombatChakraRegenPerSecond(float baseRegenPerSec, boolean inCombatWindow, float combatRegenMult) {
        float safeRegen = Math.max(0.0F, baseRegenPerSec);
        if (!inCombatWindow) {
            return safeRegen;
        }
        return safeRegen * Math.max(0.0F, combatRegenMult);
    }

    public static float calculateChakraChargePerSecond(
        double curvedEspirito,
        boolean hasMoldagemBasica,
        boolean hasConcentracaoShinobi,
        float baseCharge,
        float perEspirito,
        float chargeRateMult
    ) {
        float base = Math.max(0.0F, baseCharge) + ((float) Math.max(0.0D, curvedEspirito) * Math.max(0.0F, perEspirito));
        float multiplier = 1.0F;
        if (hasMoldagemBasica) {
            multiplier += 0.10F;
        }
        if (hasConcentracaoShinobi) {
            multiplier += 0.35F;
        }
        return base * multiplier * Math.max(0.0F, chargeRateMult);
    }

    public static float calculateChakraChargePerSecond(
        double curvedEspirito,
        boolean hasMoldagemBasica,
        boolean hasConcentracaoShinobi,
        float baseCharge,
        float perEspirito
    ) {
        return calculateChakraChargePerSecond(curvedEspirito, hasMoldagemBasica, hasConcentracaoShinobi, baseCharge, perEspirito, DEFAULT_CHARGE_RATE_MULT);
    }

    public static float calculateChakraChargePerSecond(int effectiveEspirito, boolean hasMoldagemBasica, boolean hasConcentracaoShinobi) {
        return calculateChakraChargePerSecond(calculateCurvedStatPoints(effectiveEspirito), hasMoldagemBasica, hasConcentracaoShinobi, 14.0F, 0.80F, DEFAULT_CHARGE_RATE_MULT);
    }

    public static float calculateChakraCostMultiplier(boolean hasControleRefinado, boolean hasMaestriaElemental, boolean hasHyugaFluxo) {
        float reduction = 0.0F;
        if (hasControleRefinado) {
            reduction += 0.10F;
        }
        if (hasMaestriaElemental) {
            reduction += 0.10F;
        }
        if (hasHyugaFluxo) {
            reduction += 0.10F;
        }
        return Math.max(MIN_CHAKRA_COST_MULTIPLIER, 1.0F - reduction);
    }

    // === 4. Multiplicadores e Dano de Jutsus ===

    public static float calculatePassiveNinjutsuFlatMultiplier(
        boolean hasSeloRapido,
        float seloBonus,
        boolean hasMaestriaElemental,
        float maestriaBonus,
        boolean hasFluxoArma,
        float fluxoBonus,
        boolean hasUchihaInstinto,
        float uchihaBonus,
        boolean sharinganActive,
        float sharinganBonus
    ) {
        float mult = 1.0F;
        if (hasSeloRapido) {
            mult += Math.max(0.0F, seloBonus);
        }
        if (hasMaestriaElemental) {
            mult += Math.max(0.0F, maestriaBonus);
        }
        if (hasFluxoArma) {
            mult += Math.max(0.0F, fluxoBonus);
        }
        if (hasUchihaInstinto) {
            mult += Math.max(0.0F, uchihaBonus);
        }
        if (sharinganActive) {
            mult *= (1.0F + Math.max(0.0F, sharinganBonus));
        }
        return mult;
    }

    public static float calculateNinjutsuMultiplier(
        double curvedNinjutsu,
        float ninPerPoint,
        boolean hasSeloRapido,
        float seloBonus,
        boolean hasMaestriaElemental,
        float maestriaBonus,
        boolean hasFluxoArma,
        float fluxoBonus,
        boolean hasUchihaInstinto,
        float uchihaBonus,
        boolean sharinganActive,
        float sharinganBonus
    ) {
        float passiveNoSharingan = calculatePassiveNinjutsuFlatMultiplier(
            hasSeloRapido, seloBonus, hasMaestriaElemental, maestriaBonus,
            hasFluxoArma, fluxoBonus, hasUchihaInstinto, uchihaBonus,
            false, 0.0F
        );
        float base = passiveNoSharingan + ((float) Math.max(0.0D, curvedNinjutsu) * Math.max(0.0F, ninPerPoint));
        if (sharinganActive) {
            base *= (1.0F + Math.max(0.0F, sharinganBonus));
        }
        return base;
    }

    public static float calculateNinjutsuMultiplier(
        int effectiveNinjutsu,
        boolean hasSeloRapido,
        boolean hasMaestriaElemental,
        boolean hasFluxoArma,
        boolean hasUchihaInstinto,
        boolean sharinganActive
    ) {
        return calculateNinjutsuMultiplier(
            calculateCurvedStatPoints(effectiveNinjutsu), 0.068F,
            hasSeloRapido, 0.12F,
            hasMaestriaElemental, 0.18F,
            hasFluxoArma, 0.06F,
            hasUchihaInstinto, 0.06F,
            sharinganActive, 0.12F
        );
    }

    public static double calculateMeleeDamageMultiplier(
        boolean hasForcaExplosiva,
        boolean hasFluxoArma,
        boolean hasHyugaFluxo,
        boolean byakuganActive,
        double byakuganBonus
    ) {
        double mult = 1.0D;
        if (hasForcaExplosiva) {
            mult += 0.10D;
        }
        if (hasFluxoArma) {
            mult += 0.08D;
        }
        if (hasHyugaFluxo) {
            mult += 0.10D;
        }
        if (byakuganActive) {
            mult += Math.max(0.0D, byakuganBonus);
        }
        return mult;
    }

    public static double calculateMeleeDamageMultiplier(
        boolean hasForcaExplosiva,
        boolean hasFluxoArma,
        boolean hasHyugaFluxo,
        boolean byakuganActive
    ) {
        return calculateMeleeDamageMultiplier(hasForcaExplosiva, hasFluxoArma, hasHyugaFluxo, byakuganActive, 0.05D);
    }

    public static double calculateDecisiveStrikeMultiplier(
        double targetHealth,
        double targetMaxHealth,
        boolean hasGolpeDecisivo,
        double hpThresholdPercent,
        double bonusPercent
    ) {
        if (!hasGolpeDecisivo || targetMaxHealth <= 0.0D || bonusPercent <= 0.0D) {
            return 1.0D;
        }
        if ((targetHealth / targetMaxHealth) < Math.max(0.0D, Math.min(1.0D, hpThresholdPercent / 100.0D))) {
            return 1.0D + (bonusPercent / 100.0D);
        }
        return 1.0D;
    }

    public static double calculateConstantPressureMultiplier(
        int consecutiveFollowUpHits,
        boolean hasPressaoConstante,
        double perHitPercent,
        double maxBonusPercent
    ) {
        if (!hasPressaoConstante || consecutiveFollowUpHits <= 0 || perHitPercent <= 0.0D || maxBonusPercent <= 0.0D) {
            return 1.0D;
        }
        double bonus = Math.min(maxBonusPercent, consecutiveFollowUpHits * perHitPercent);
        return 1.0D + (bonus / 100.0D);
    }

    public static float calculateFireballDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateFireballDamage(float ninjutsuMultiplier) {
        return calculateFireballDamage(6.0F, ninjutsuMultiplier);
    }

    public static float calculatePhoenixBallDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculatePhoenixBallDamage(float ninjutsuMultiplier) {
        return calculatePhoenixBallDamage(6.2F, ninjutsuMultiplier);
    }

    public static float calculateWaterBallDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateWaterBallDamage(float ninjutsuMultiplier) {
        return calculateWaterBallDamage(5.6F, ninjutsuMultiplier);
    }

    public static float calculateLeafHurricaneDamage(float baseDamage, float taiCoef, double curvedTaijutsu, double meleeDamageMultiplier) {
        return (Math.max(0.0F, baseDamage) + ((float) Math.max(0.0D, curvedTaijutsu) * Math.max(0.0F, taiCoef))) * (float) Math.max(0.0D, meleeDamageMultiplier);
    }

    public static float calculateLeafHurricaneDamage(int effectiveTaijutsu, double meleeDamageMultiplier) {
        return calculateLeafHurricaneDamage(6.5F, 0.17F, calculateCurvedStatPoints(effectiveTaijutsu), meleeDamageMultiplier);
    }

    public static float calculateWindBladeDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateWindBladeDamage(float ninjutsuMultiplier) {
        return calculateWindBladeDamage(5.2F, ninjutsuMultiplier);
    }

    public static float calculateGreatBreakthroughDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateGreatBreakthroughDamage(float ninjutsuMultiplier) {
        return calculateGreatBreakthroughDamage(3.0F, ninjutsuMultiplier);
    }

    public static float calculateEarthTremorDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateEarthTremorDamage(float ninjutsuMultiplier) {
        return calculateEarthTremorDamage(4.0F, ninjutsuMultiplier);
    }

    public static float calculateLightningDischargeDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateLightningDischargeDamage(float ninjutsuMultiplier) {
        return calculateLightningDischargeDamage(6.8F, ninjutsuMultiplier);
    }

    public static float calculateLightningLanceDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateLightningLanceDamage(float ninjutsuMultiplier) {
        return calculateLightningLanceDamage(13.0F, ninjutsuMultiplier);
    }

    public static float calculateWaterDragonDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateWaterDragonDamage(float ninjutsuMultiplier) {
        return calculateWaterDragonDamage(10.5F, ninjutsuMultiplier);
    }

    public static float calculateVacuumPalmDamage(float baseDamage, float taiCoef, double curvedTaijutsu, double meleeDamageMultiplier) {
        return (Math.max(0.0F, baseDamage) + ((float) Math.max(0.0D, curvedTaijutsu) * Math.max(0.0F, taiCoef))) * (float) Math.max(0.0D, meleeDamageMultiplier);
    }

    public static float calculateVacuumPalmDamage(int effectiveTaijutsu, double meleeDamageMultiplier) {
        return calculateVacuumPalmDamage(5.0F, 0.15F, calculateCurvedStatPoints(effectiveTaijutsu), meleeDamageMultiplier);
    }

    public static double calculateSurgicalPrecisionMultiplier(
        double targetChakra,
        double targetMaxChakra,
        boolean hasPrecisaoCirurgica,
        double chakraThresholdPercent,
        double bonusPercent
    ) {
        if (!hasPrecisaoCirurgica || targetMaxChakra <= 0.0D || bonusPercent <= 0.0D) {
            return 1.0D;
        }
        if ((targetChakra / targetMaxChakra) < Math.max(0.0D, Math.min(1.0D, chakraThresholdPercent / 100.0D))) {
            return 1.0D + (bonusPercent / 100.0D);
        }
        return 1.0D;
    }

    public static float calculateFireDragonDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateFireDragonDamage(float ninjutsuMultiplier) {
        return calculateFireDragonDamage(11.5F, ninjutsuMultiplier);
    }

    public static float calculateChidoriDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateChidoriDamage(float ninjutsuMultiplier) {
        return calculateChidoriDamage(12.0F, ninjutsuMultiplier);
    }

    public static float calculateChakraMirrorReflectDamage(float incomingDamage, float attackerMaxHealth, float maxPercentOfAttackerHp) {
        if (incomingDamage <= 0.0F || attackerMaxHealth <= 0.0F || maxPercentOfAttackerHp <= 0.0F) {
            return 0.0F;
        }
        float cap = attackerMaxHealth * Math.max(0.0F, Math.min(1.0F, maxPercentOfAttackerHp / 100.0F));
        return Math.min(incomingDamage, cap);
    }

    public static float calculateShurikenDamage(float baseDamage, float taiCoef, double curvedTaijutsu, double meleeDamageMultiplier) {
        return (Math.max(0.0F, baseDamage) + ((float) Math.max(0.0D, curvedTaijutsu) * Math.max(0.0F, taiCoef))) * (float) Math.max(0.0D, meleeDamageMultiplier);
    }

    public static float calculateShurikenDamage(int effectiveTaijutsu, double meleeDamageMultiplier) {
        return calculateShurikenDamage(4.5F, 0.12F, calculateCurvedStatPoints(effectiveTaijutsu), meleeDamageMultiplier);
    }

    /**
     * Rasengan: escala linear em ESP e NIN (ambos com curva) usando apenas o multiplicador passivo de Ninjutsu.
     */
    public static float calculateRasenganBonusDamage(
        float baseDamage,
        float espCoef,
        float ninCoef,
        double curvedEspirito,
        double curvedNinjutsu,
        float passiveNinjutsuFlatMultiplier
    ) {
        float linear = Math.max(0.0F, baseDamage)
            + ((float) Math.max(0.0D, curvedEspirito) * Math.max(0.0F, espCoef))
            + ((float) Math.max(0.0D, curvedNinjutsu) * Math.max(0.0F, ninCoef));
        return linear * Math.max(0.0F, passiveNinjutsuFlatMultiplier);
    }

    public static float calculateRasenganBonusDamage(int effectiveEspirito, int effectiveNinjutsu, float passiveNinjutsuFlatMultiplier) {
        return calculateRasenganBonusDamage(
            9.0F, 0.18F, 0.24F,
            calculateCurvedStatPoints(effectiveEspirito),
            calculateCurvedStatPoints(effectiveNinjutsu),
            passiveNinjutsuFlatMultiplier
        );
    }

    public static float calculateUzumakiChainsDamage(
        float baseDamage,
        float espCoef,
        float ninCoef,
        double curvedEspirito,
        double curvedNinjutsu,
        float passiveNinjutsuFlatMultiplier
    ) {
        float linear = Math.max(0.0F, baseDamage)
            + ((float) Math.max(0.0D, curvedEspirito) * Math.max(0.0F, espCoef))
            + ((float) Math.max(0.0D, curvedNinjutsu) * Math.max(0.0F, ninCoef));
        return linear * Math.max(0.0F, passiveNinjutsuFlatMultiplier);
    }

    public static float calculateUzumakiChainsDamage(int effectiveEspirito, int effectiveNinjutsu, float passiveNinjutsuFlatMultiplier) {
        return calculateUzumakiChainsDamage(
            4.5F, 0.18F, 0.18F,
            calculateCurvedStatPoints(effectiveEspirito),
            calculateCurvedStatPoints(effectiveNinjutsu),
            passiveNinjutsuFlatMultiplier
        );
    }

    public static float calculateSenjuVitalityCost(float baseCost, float pctMaxChakra, float maxChakra) {
        return Math.max(0.0F, baseCost) + (Math.max(0.0F, maxChakra) * Math.max(0.0F, pctMaxChakra));
    }

    public static float calculateSenjuHealAmount(float targetMaxHealth, float basePercent, float ninMaxBonusPercent, double curvedNinjutsu) {
        float ninBonus = (float) Math.min(Math.max(0.0D, ninMaxBonusPercent), Math.max(0.0D, curvedNinjutsu) * 0.00025D);
        return Math.max(0.0F, targetMaxHealth) * (Math.max(0.0F, basePercent) + ninBonus);
    }

    public static float calculateSenjuHealAmount(float targetMaxHealth, float basePercent, float ninMaxBonusPercent, int effectiveNinjutsu) {
        return calculateSenjuHealAmount(targetMaxHealth, basePercent, ninMaxBonusPercent, calculateCurvedStatPoints(effectiveNinjutsu));
    }

    public static float calculateWoodLanceDamage(float baseDamage, float ninjutsuMultiplier) {
        return Math.max(0.0F, baseDamage) * Math.max(0.0F, ninjutsuMultiplier);
    }

    public static float calculateWoodLanceDamage(float ninjutsuMultiplier) {
        return calculateWoodLanceDamage(7.5F, ninjutsuMultiplier);
    }

    public static float calculateWoodShieldCapacity(float maxHealth, float hpPercent, float maxCap) {
        if (maxHealth <= 0.0F || hpPercent <= 0.0F) {
            return 0.0F;
        }
        float raw = maxHealth * (hpPercent / 100.0F);
        return maxCap > 0.0F ? Math.min(maxCap, raw) : raw;
    }

    public static float calculateBoostedHealAmount(float baseHeal, boolean hasSeivaVital, float bonusPercent, float maxBonusHp) {
        if (baseHeal <= 0.0F || !hasSeivaVital || bonusPercent <= 0.0F) {
            return Math.max(0.0F, baseHeal);
        }
        float extra = baseHeal * (bonusPercent / 100.0F);
        if (maxBonusHp > 0.0F) {
            extra = Math.min(maxBonusHp, extra);
        }
        return baseHeal + extra;
    }

    public static double calculateExpandedAreaRadius(double baseRadius, boolean hasRaizesProfundas, double bonusPercent, double maxBonusBlocks) {
        double safeBase = Math.max(0.0D, baseRadius);
        if (!hasRaizesProfundas || bonusPercent <= 0.0D) {
            return safeBase;
        }
        double extra = safeBase * (bonusPercent / 100.0D);
        if (maxBonusBlocks > 0.0D) {
            extra = Math.min(maxBonusBlocks, extra);
        }
        return safeBase + extra;
    }

    public static float applyCappedConditionalDamageReduction(float amount, float... reductionPercents) {
        if (amount <= 0.0F) {
            return 0.0F;
        }
        double kept = 1.0D;
        if (reductionPercents != null) {
            for (float pct : reductionPercents) {
                if (pct > 0.0F) {
                    double clamped = Math.max(0.0D, Math.min(90.0D, pct));
                    kept *= (1.0D - (clamped / 100.0D));
                }
            }
        }
        return Math.max(0.0F, (float) (amount * kept));
    }

    public static float applyCappedConditionalDamageReductionWithCap(float amount, float maxTotalReductionPercent, float... reductionPercents) {
        if (amount <= 0.0F) {
            return 0.0F;
        }
        double kept = 1.0D;
        if (reductionPercents != null) {
            for (float pct : reductionPercents) {
                if (pct > 0.0F) {
                    double clamped = Math.max(0.0D, Math.min(90.0D, pct));
                    kept *= (1.0D - (clamped / 100.0D));
                }
            }
        }
        double capFrac = Math.max(0.0D, Math.min(90.0D, maxTotalReductionPercent)) / 100.0D;
        double minKept = 1.0D - capFrac;
        return Math.max(0.0F, (float) (amount * Math.max(minKept, kept)));
    }

    public static float calculateGentleFistInternalDamage(float targetMaxHealth, float targetHpPercent, float internalDamageCap) {
        if (targetMaxHealth <= 0.0F || targetHpPercent <= 0.0F) {
            return 0.0F;
        }
        float raw = targetMaxHealth * targetHpPercent;
        return internalDamageCap > 0.0F ? Math.min(internalDamageCap, raw) : raw;
    }

    public static float applyNinjutsuSuppression(float ninjutsuMultiplier, float suppressionPercent) {
        float clamped = Math.max(0.0F, Math.min(90.0F, suppressionPercent));
        return Math.max(0.0F, ninjutsuMultiplier * (1.0F - (clamped / 100.0F)));
    }

    // === 5. Defesa (100/(100+X)), Esquiva (AGI), Fraqueza Proporcional e Elemental ===

    public static double calculateDodgeChance(
        int effectiveAgilidade,
        double agiAsymptote,
        double agiHalfScale,
        double maxCap,
        boolean hasReflexoAnbu,
        double reflexoBonus,
        boolean hasUchihaInstinto,
        double uchihaBonus,
        boolean sharinganActive,
        double sharinganBonus,
        boolean isProjectileOrJutsu,
        boolean sharingan2Active,
        double sharingan2ProjBonus,
        boolean hasOlhosQueLeem,
        double olhosQueLeemBonus,
        double maxProjectileJutsuCap,
        boolean byakuganPosturaGentilActive,
        double posturaGentilMeleeBonus
    ) {
        int safeAgi = Math.max(0, effectiveAgilidade);
        double safeScale = Math.max(1.0D, agiHalfScale);
        double agiDodge = Math.max(0.0D, agiAsymptote) * (safeAgi / (safeAgi + safeScale));
        double baseChance = agiDodge;
        if (hasReflexoAnbu) {
            baseChance += Math.max(0.0D, reflexoBonus);
        }
        if (hasUchihaInstinto) {
            baseChance += Math.max(0.0D, uchihaBonus);
        }
        if (sharinganActive) {
            baseChance += Math.max(0.0D, sharinganBonus);
        }
        double clampedBase = Math.min(Math.max(0.0D, Math.min(0.95D, maxCap)), baseChance);
        if (!isProjectileOrJutsu) {
            if (byakuganPosturaGentilActive && posturaGentilMeleeBonus > 0.0D) {
                double meleeCap = Math.max(clampedBase, Math.min(0.95D, maxProjectileJutsuCap));
                return Math.min(meleeCap, baseChance + Math.max(0.0D, posturaGentilMeleeBonus));
            }
            return clampedBase;
        }
        double projBonus = 0.0D;
        if (sharingan2Active) {
            projBonus += Math.max(0.0D, sharingan2ProjBonus);
        }
        if (hasOlhosQueLeem) {
            projBonus += Math.max(0.0D, olhosQueLeemBonus);
        }
        double effectiveCap = Math.max(clampedBase, Math.min(0.95D, maxProjectileJutsuCap));
        return Math.min(effectiveCap, baseChance + projBonus);
    }

    public static double calculateDodgeChance(
        int effectiveAgilidade,
        double agiAsymptote,
        double agiHalfScale,
        double maxCap,
        boolean hasReflexoAnbu,
        double reflexoBonus,
        boolean hasUchihaInstinto,
        double uchihaBonus,
        boolean sharinganActive,
        double sharinganBonus,
        boolean isProjectileOrJutsu,
        boolean sharingan2Active,
        double sharingan2ProjBonus,
        boolean hasOlhosQueLeem,
        double olhosQueLeemBonus,
        double maxProjectileJutsuCap
    ) {
        return calculateDodgeChance(
            effectiveAgilidade, agiAsymptote, agiHalfScale, maxCap,
            hasReflexoAnbu, reflexoBonus, hasUchihaInstinto, uchihaBonus,
            sharinganActive, sharinganBonus,
            isProjectileOrJutsu, sharingan2Active, sharingan2ProjBonus, hasOlhosQueLeem, olhosQueLeemBonus, maxProjectileJutsuCap,
            false, 0.0D
        );
    }

    public static double calculateDodgeChance(
        int effectiveAgilidade,
        double agiAsymptote,
        double agiHalfScale,
        double maxCap,
        boolean hasReflexoAnbu,
        double reflexoBonus,
        boolean hasUchihaInstinto,
        double uchihaBonus,
        boolean sharinganActive,
        double sharinganBonus
    ) {
        return calculateDodgeChance(
            effectiveAgilidade, agiAsymptote, agiHalfScale, maxCap,
            hasReflexoAnbu, reflexoBonus, hasUchihaInstinto, uchihaBonus,
            sharinganActive, sharinganBonus,
            false, false, 0.0D, false, 0.0D, maxCap
        );
    }

    public static double calculateDodgeChance(int effectiveAgilidade, boolean hasReflexoAnbu, boolean hasUchihaInstinto, boolean sharinganActive) {
        return calculateDodgeChance(
            effectiveAgilidade,
            DEFAULT_AGI_DODGE_ASYMPTOTE, DEFAULT_AGI_DODGE_SCALE, DEFAULT_MAX_DODGE_CHANCE,
            hasReflexoAnbu, 0.04D,
            hasUchihaInstinto, 0.02D,
            sharinganActive, 0.06D
        );
    }

    public static double calculateDefenseFactorX(
        double curvedVitalidade,
        double vitCoef,
        boolean hasCorpoCalejado,
        double corpoDefX,
        boolean hasSenjuHeranca,
        double senjuDefX
    ) {
        double x = Math.max(0.0D, curvedVitalidade) * Math.max(0.0D, vitCoef);
        if (hasCorpoCalejado) {
            x += Math.max(0.0D, corpoDefX);
        }
        if (hasSenjuHeranca) {
            x += Math.max(0.0D, senjuDefX);
        }
        return Math.max(0.0D, x);
    }

    public static double calculateDamageReductionMultiplier(
        double curvedVitalidade,
        double vitCoef,
        boolean hasCorpoCalejado,
        double corpoDefX,
        boolean hasSenjuHeranca,
        double senjuDefX
    ) {
        double x = calculateDefenseFactorX(curvedVitalidade, vitCoef, hasCorpoCalejado, corpoDefX, hasSenjuHeranca, senjuDefX);
        return 100.0D / (100.0D + x);
    }

    public static double calculateDamageReductionMultiplier(int effectiveVitalidade, boolean hasCorpoCalejado, boolean hasSenjuHeranca) {
        return calculateDamageReductionMultiplier(
            calculateCurvedStatPoints(effectiveVitalidade), DEFAULT_VIT_DEF_COEF,
            hasCorpoCalejado, DEFAULT_CORPO_DEF_X,
            hasSenjuHeranca, DEFAULT_SENJU_DEF_X
        );
    }

    public static float applyProportionalWeakness(float meleeDamage, float reductionPercent, float minDamageFloor) {
        if (meleeDamage <= 0.0F) {
            return Math.max(0.0F, minDamageFloor);
        }
        float clampedPct = Math.max(0.0F, Math.min(90.0F, reductionPercent));
        float reduced = meleeDamage * (1.0F - (clampedPct / 100.0F));
        return Math.max(Math.min(meleeDamage, Math.max(0.0F, minDamageFloor)), reduced);
    }

    public static float calculateFallDamageMultiplier(boolean hasPassoSilencioso) {
        return hasPassoSilencioso ? 0.65F : 1.0F;
    }

    public static float clampPlayerElementalResistance(float rawPercent, float maxCapPercent) {
        float safeCap = Math.max(0.0F, Math.min(100.0F, maxCapPercent));
        return Math.max(-100.0F, Math.min(safeCap, rawPercent));
    }

    public static float calculateElementalDamage(float baseDamage, float attackerBonusPercent, float targetResistancePercent) {
        if (baseDamage <= 0.0F) {
            return 0.0F;
        }
        float offensiveMult = Math.max(0.0F, 1.0F + (attackerBonusPercent / 100.0F));
        float defensiveMult = Math.max(0.0F, 1.0F - (targetResistancePercent / 100.0F));
        return Math.max(0.0F, baseDamage * offensiveMult * defensiveMult);
    }

    // === 6. Sistema de Stamina ===

    public static float calculateMaxStamina(float baseMax, float attributeOrPassiveBonus, float itemBonus) {
        return Math.max(1.0F, Math.max(0.0F, baseMax) + Math.max(0.0F, attributeOrPassiveBonus) + itemBonus);
    }

    public static float calculateStaminaRegenPerSecond(float baseRegenPerSec, float bonusPercent, float flatBonus) {
        float safeBase = Math.max(0.0F, baseRegenPerSec);
        float mult = Math.max(0.0F, 1.0F + (bonusPercent / 100.0F));
        return Math.max(0.0F, (safeBase * mult) + flatBonus);
    }

    public static boolean canRegenerateStamina(long currentGameTime, long lastStaminaUseTick, double delaySeconds) {
        if (lastStaminaUseTick < 0L || currentGameTime < lastStaminaUseTick) {
            return true;
        }
        long delayTicks = Math.max(0L, Math.round(Math.max(0.0D, delaySeconds) * 20.0D));
        return (currentGameTime - lastStaminaUseTick) >= delayTicks;
    }

    public static float clampStamina(float value, float maxStamina) {
        return Math.max(0.0F, Math.min(Math.max(1.0F, maxStamina), value));
    }

    public static boolean updateExhaustedState(float currentStamina, boolean wasExhausted, float maxStamina, float recoveryThreshold) {
        float safeMax = Math.max(1.0F, maxStamina);
        float safeCur = clampStamina(currentStamina, safeMax);
        if (safeCur <= 0.0F) {
            return true;
        }
        if (!wasExhausted) {
            return false;
        }
        float effectiveThreshold = Math.min(safeMax, Math.max(0.0F, recoveryThreshold));
        return safeCur < effectiveThreshold;
    }

    public static boolean isDirectPhysicalPlayerAttack(
        String msgId,
        boolean hasServerPlayerDirectEntity,
        boolean sourceEntityMatchesDirect,
        boolean targetSameAsAttacker,
        boolean isElementalDamageSource,
        boolean isProjectile,
        boolean isMagic,
        boolean isExplosion,
        boolean isFire,
        boolean isBypassInvul,
        boolean isThorns,
        boolean insideSkillScope
    ) {
        if (insideSkillScope || !hasServerPlayerDirectEntity || !sourceEntityMatchesDirect || targetSameAsAttacker) {
            return false;
        }
        if (isElementalDamageSource || isProjectile || isMagic || isExplosion || isFire || isBypassInvul || isThorns) {
            return false;
        }
        return "player".equals(msgId);
    }

    // === 7. Comida e Regeneração RPG ===

    public static float calculateFoodEatHeal(float maxHealth, int nutrition, float percentPerNutrition) {
        if (maxHealth <= 0.0F || nutrition <= 0 || percentPerNutrition <= 0.0F) {
            return 0.0F;
        }
        float pctHeal = maxHealth * ((nutrition * percentPerNutrition) / 100.0F);
        return Math.max(nutrition * 0.25F, pctHeal);
    }

    public static float calculateScaledFoodNaturalRegen(float vanillaHealAmount, float maxHealth, float scaleMult) {
        if (vanillaHealAmount <= 0.0F) {
            return 0.0F;
        }
        if (maxHealth <= 20.0F || scaleMult <= 0.0F) {
            return vanillaHealAmount;
        }
        float scaled = vanillaHealAmount * (maxHealth / 20.0F) * scaleMult;
        return Math.max(vanillaHealAmount, scaled);
    }
}
