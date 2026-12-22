package com.auromoria.naruto.core;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.passive.PassiveNode;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Simulador puro (sem alterações no mundo/jogador) usado por /naruto debug build e testes.
 * Etapa 3A: lê NarutoConfig quando carregado e usa padrões 3A em testes isolados.
 */
public final class BuildSimulator {
    public static final double BASE_FIST_ATTACK_SPEED = 4.0D;
    public static final double DIAMOND_SWORD_DAMAGE = 7.0D;
    public static final double DIAMOND_SWORD_SPEED_MOD = -2.4D;
    public static final double IFRAME_MAX_APS = 2.0D; // 20 ticks invulnerableTime (>10 bloqueia) => 2 hits/s

    private BuildSimulator() {
    }

    public static final class JutsuSimulation {
        public final String id;
        public final String name;
        public final String elementLabel;
        public final float damagePerCast;
        public final float residualFireDamage;
        public final float effectiveChakraCost;
        public final float cooldownSeconds;
        public final float burstDps;
        public final float sustainedDps;
        public final int maxCastsFromPool;
        public final float combatRegenDuringCd;

        public JutsuSimulation(
            String id,
            String name,
            String elementLabel,
            float damagePerCast,
            float residualFireDamage,
            float effectiveChakraCost,
            float cooldownSeconds,
            float burstDps,
            float sustainedDps,
            int maxCastsFromPool,
            float combatRegenDuringCd
        ) {
            this.id = id;
            this.name = name;
            this.elementLabel = elementLabel;
            this.damagePerCast = damagePerCast;
            this.residualFireDamage = residualFireDamage;
            this.effectiveChakraCost = effectiveChakraCost;
            this.cooldownSeconds = cooldownSeconds;
            this.burstDps = burstDps;
            this.sustainedDps = sustainedDps;
            this.maxCastsFromPool = maxCastsFromPool;
            this.combatRegenDuringCd = combatRegenDuringCd;
        }
    }

    public static final class BuildReport {
        public final ClanType clan;
        public final int baseVit, baseTai, baseAgi, baseEsp, baseNin;
        public final int effVit, effTai, effAgi, effEsp, effNin;
        public final int totalBasePoints;
        public final int totalTpCost;
        public final double maxHealth;
        public final double meleeHitFist;
        public final double meleeHitSword;
        public final double fistApsTheoretical;
        public final double swordApsTheoretical;
        public final double fistApsEffective;
        public final double swordApsEffective;
        public final double meleeDpsFistTheoretical;
        public final double meleeDpsFistEffective;
        public final double meleeDpsSwordTheoretical;
        public final double meleeDpsSwordEffective;
        public final float maxChakra;
        public final float chakraRegenPerSec;
        public final float combatChakraRegenPerSec;
        public final float chakraChargePerSec;
        public final float chakraCostMultiplier;
        public final float ninjutsuMultiplier;
        public final double dodgeChance;
        public final double cooldownReduction;
        public final double moveSpeedBonus;
        public final double defenseFactorX;
        public final double damageReductionMultiplier;
        public final float fallDamageMultiplier;
        public final List<JutsuSimulation> jutsus;

        public BuildReport(
            ClanType clan,
            int baseVit, int baseTai, int baseAgi, int baseEsp, int baseNin,
            int effVit, int effTai, int effAgi, int effEsp, int effNin,
            int totalBasePoints, int totalTpCost,
            double maxHealth,
            double meleeHitFist, double meleeHitSword,
            double fistApsTheoretical, double swordApsTheoretical,
            double fistApsEffective, double swordApsEffective,
            double meleeDpsFistTheoretical, double meleeDpsFistEffective,
            double meleeDpsSwordTheoretical, double meleeDpsSwordEffective,
            float maxChakra, float chakraRegenPerSec, float combatChakraRegenPerSec, float chakraChargePerSec, float chakraCostMultiplier,
            float ninjutsuMultiplier, double dodgeChance, double cooldownReduction, double moveSpeedBonus,
            double defenseFactorX, double damageReductionMultiplier, float fallDamageMultiplier,
            List<JutsuSimulation> jutsus
        ) {
            this.clan = clan;
            this.baseVit = baseVit;
            this.baseTai = baseTai;
            this.baseAgi = baseAgi;
            this.baseEsp = baseEsp;
            this.baseNin = baseNin;
            this.effVit = effVit;
            this.effTai = effTai;
            this.effAgi = effAgi;
            this.effEsp = effEsp;
            this.effNin = effNin;
            this.totalBasePoints = totalBasePoints;
            this.totalTpCost = totalTpCost;
            this.maxHealth = maxHealth;
            this.meleeHitFist = meleeHitFist;
            this.meleeHitSword = meleeHitSword;
            this.fistApsTheoretical = fistApsTheoretical;
            this.swordApsTheoretical = swordApsTheoretical;
            this.fistApsEffective = fistApsEffective;
            this.swordApsEffective = swordApsEffective;
            this.meleeDpsFistTheoretical = meleeDpsFistTheoretical;
            this.meleeDpsFistEffective = meleeDpsFistEffective;
            this.meleeDpsSwordTheoretical = meleeDpsSwordTheoretical;
            this.meleeDpsSwordEffective = meleeDpsSwordEffective;
            this.maxChakra = maxChakra;
            this.chakraRegenPerSec = chakraRegenPerSec;
            this.combatChakraRegenPerSec = combatChakraRegenPerSec;
            this.chakraChargePerSec = chakraChargePerSec;
            this.chakraCostMultiplier = chakraCostMultiplier;
            this.ninjutsuMultiplier = ninjutsuMultiplier;
            this.dodgeChance = dodgeChance;
            this.cooldownReduction = cooldownReduction;
            this.moveSpeedBonus = moveSpeedBonus;
            this.defenseFactorX = defenseFactorX;
            this.damageReductionMultiplier = damageReductionMultiplier;
            this.fallDamageMultiplier = fallDamageMultiplier;
            this.jutsus = Collections.unmodifiableList(jutsus);
        }
    }

    public static BuildReport simulate(
        int baseVit, int baseTai, int baseAgi, int baseEsp, int baseNin,
        ClanType clan,
        Set<String> passives,
        boolean simulateClanDojutsuActive,
        int tpBaseCost, int tpStepInterval, int tpStepIncrease
    ) {
        return simulate(
            baseVit, baseTai, baseAgi, baseEsp, baseNin,
            clan, passives, simulateClanDojutsuActive,
            tpBaseCost, tpStepInterval, tpStepIncrease,
            false
        );
    }

    public static BuildReport simulate(
        int baseVit, int baseTai, int baseAgi, int baseEsp, int baseNin,
        ClanType clan,
        Set<String> passives,
        boolean simulateClanDojutsuActive,
        int tpBaseCost, int tpStepInterval, int tpStepIncrease,
        boolean includeSemClaFreePoints
    ) {
        boolean cfg = NarutoConfig.SPEC.isLoaded();
        ClanType safeClan = clan == null ? ClanType.SEM_CLA : clan;
        Set<String> safePassives = passives == null ? Collections.emptySet() : new LinkedHashSet<>(passives);

        int totalBase = Math.max(0, baseVit) + Math.max(0, baseTai) + Math.max(0, baseAgi) + Math.max(0, baseEsp) + Math.max(0, baseNin);
        int bonusBase = cfg ? NarutoConfig.CLAN_STAT_BONUS_BASE.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_BASE;
        double bonusPct = cfg ? NarutoConfig.CLAN_STAT_BONUS_PERCENT.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_PERCENT;
        int effVit = Math.max(0, baseVit) + safeClan.getScaledStatBonus(NinjaStat.VITALIDADE, totalBase, bonusBase, bonusPct);
        int effTai = Math.max(0, baseTai) + safeClan.getScaledStatBonus(NinjaStat.TAIJUTSU, totalBase, bonusBase, bonusPct);
        int effAgi = Math.max(0, baseAgi) + safeClan.getScaledStatBonus(NinjaStat.AGILIDADE, totalBase, bonusBase, bonusPct);
        int effEsp = Math.max(0, baseEsp) + safeClan.getScaledStatBonus(NinjaStat.ESPIRITO, totalBase, bonusBase, bonusPct);
        int effNin = Math.max(0, baseNin) + safeClan.getScaledStatBonus(NinjaStat.NINJUTSU, totalBase, bonusBase, bonusPct);

        if (includeSemClaFreePoints && safeClan == ClanType.SEM_CLA) {
            int freePool = NinjaFormulas.calculateClanStatBonusPool(totalBase, bonusBase, bonusPct);
            double[] freeWeights = totalBase > 0
                ? new double[]{Math.max(0, baseVit), Math.max(0, baseTai), Math.max(0, baseAgi), Math.max(0, baseEsp), Math.max(0, baseNin)}
                : new double[]{1.0D, 1.0D, 1.0D, 1.0D, 1.0D};
            int[] freeDist = NinjaFormulas.distributeBonusPool(freePool, freeWeights);
            effVit += freeDist[0];
            effTai += freeDist[1];
            effAgi += freeDist[2];
            effEsp += freeDist[3];
            effNin += freeDist[4];
        }

        int totalTp = NinjaFormulas.calculateTotalRefund(totalBase, tpBaseCost, tpStepInterval, tpStepIncrease);

        boolean hasMoldagem = safePassives.contains(PassiveRegistry.MOLDAGEM_BASICA);
        boolean hasControle = safePassives.contains(PassiveRegistry.CONTROLE_REFINADO);
        boolean hasConcentracao = safePassives.contains(PassiveRegistry.CONCENTRACAO_SHINOBI);
        boolean hasReserva = safePassives.contains(PassiveRegistry.RESERVA_PROFUNDA);
        boolean hasPasso = safePassives.contains(PassiveRegistry.PASSO_SILENCIOSO);
        boolean hasReflexo = safePassives.contains(PassiveRegistry.REFLEXO_ANBU);
        boolean hasCorpo = safePassives.contains(PassiveRegistry.CORPO_CALEJADO);
        boolean hasForca = safePassives.contains(PassiveRegistry.FORCA_EXPLOSIVA);
        boolean hasSelo = safePassives.contains(PassiveRegistry.SELO_RAPIDO);
        boolean hasMaestria = safePassives.contains(PassiveRegistry.MAESTRIA_ELEMENTAL);
        boolean hasFluxoArma = safePassives.contains(PassiveRegistry.FLUXO_CHAKRA_ARMA);
        boolean hasUchihaInstinto = safeClan == ClanType.UCHIHA && safePassives.contains(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ);
        boolean hasHyugaFluxo = safeClan == ClanType.HYUGA && safePassives.contains(PassiveRegistry.HYUGA_FLUXO_TENKETSU);
        boolean hasUzumakiLacos = safeClan == ClanType.UZUMAKI && safePassives.contains(PassiveRegistry.UZUMAKI_LACOS_VITAIS);
        boolean hasSenjuHeranca = safeClan == ClanType.SENJU && safePassives.contains(PassiveRegistry.SENJU_HERANCA_ASHURA);

        boolean sharinganOn = simulateClanDojutsuActive && safeClan == ClanType.UCHIHA;
        boolean byakuganOn = simulateClanDojutsuActive && safeClan == ClanType.HYUGA;

        double curveS = cfg ? NarutoConfig.STAT_CURVE_SCALE_S.get() : NinjaFormulas.DEFAULT_STAT_CURVE_S;
        double curveC = cfg ? NarutoConfig.STAT_CURVE_COEF_C.get() : NinjaFormulas.DEFAULT_STAT_CURVE_C;
        double ninCostK = cfg ? NarutoConfig.JUTSU_COST_NIN_SCALE_K.get() : NinjaFormulas.DEFAULT_JUTSU_COST_NIN_SCALE_K;

        double curvedVit = NinjaFormulas.calculateCurvedStatPoints(effVit, curveS, curveC);
        double curvedTai = NinjaFormulas.calculateCurvedStatPoints(effTai, curveS, curveC);
        double curvedEsp = NinjaFormulas.calculateCurvedStatPoints(effEsp, curveS, curveC);
        double curvedNin = NinjaFormulas.calculateCurvedStatPoints(effNin, curveS, curveC);

        double maxHealth = NinjaFormulas.calculateTotalMaxHealth(
            totalBase,
            curvedVit,
            cfg ? NarutoConfig.BASE_HEALTH.get() : NinjaFormulas.DEFAULT_BASE_HEALTH,
            cfg ? NarutoConfig.HEALTH_PER_TOTAL_STAT_POINT.get() : NinjaFormulas.DEFAULT_HP_PER_TOTAL_STAT,
            cfg ? NarutoConfig.HEALTH_PER_VITALIDADE.get() : NinjaFormulas.DEFAULT_HP_PER_VIT,
            hasCorpo, cfg ? NarutoConfig.CORPO_CALEJADO_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_CORPO_CALEJADO_HP_PCT,
            hasUzumakiLacos, cfg ? NarutoConfig.UZUMAKI_LACOS_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_UZUMAKI_HP_PCT,
            hasSenjuHeranca, cfg ? NarutoConfig.SENJU_HERANCA_HEALTH_PERCENT.get() : NinjaFormulas.DEFAULT_SENJU_HP_PCT
        );

        double byakuganMeleeBonus = cfg ? NarutoConfig.BYAKUGAN_MELEE_BONUS.get() : 0.05D;
        double meleeMult = NinjaFormulas.calculateMeleeDamageMultiplier(hasForca, hasFluxoArma, hasHyugaFluxo, byakuganOn, byakuganMeleeBonus);
        double atkBonus = NinjaFormulas.calculateAttackDamageBonus(
            curvedTai,
            cfg ? NarutoConfig.TAIJUTSU_DAMAGE_PER_POINT.get() : NinjaFormulas.DEFAULT_TAI_DAMAGE_PER_PT,
            cfg ? NarutoConfig.BASE_FIST_BONUS_DAMAGE.get() : NinjaFormulas.DEFAULT_BASE_FIST_BONUS
        );

        double meleeHitFist = (1.0D + atkBonus) * meleeMult;
        double meleeHitSword = (1.0D + DIAMOND_SWORD_DAMAGE + atkBonus) * meleeMult;

        double agiAtkSpdBonus = NinjaFormulas.calculateAttackSpeedBonus(effAgi, sharinganOn);
        double fistApsTheory = BASE_FIST_ATTACK_SPEED + agiAtkSpdBonus;
        double swordApsTheory = Math.max(0.1D, BASE_FIST_ATTACK_SPEED + DIAMOND_SWORD_SPEED_MOD + agiAtkSpdBonus);
        double fistApsEff = Math.min(fistApsTheory, IFRAME_MAX_APS);
        double swordApsEff = Math.min(swordApsTheory, IFRAME_MAX_APS);

        double fistDpsTheory = meleeHitFist * fistApsTheory;
        double fistDpsEff = meleeHitFist * fistApsEff;
        double swordDpsTheory = meleeHitSword * swordApsTheory;
        double swordDpsEff = meleeHitSword * swordApsEff;

        boolean hasHyugaChakraRefinado = safeClan == ClanType.HYUGA && safePassives.contains(PassiveRegistry.HYUGA_CHAKRA_REFINADO);
        boolean hasUzumakiChakraDenso = safeClan == ClanType.UZUMAKI && safePassives.contains(PassiveRegistry.UZUMAKI_CHAKRA_DENSO);
        boolean hasUzumakiMestreSelos = safeClan == ClanType.UZUMAKI && safePassives.contains(PassiveRegistry.UZUMAKI_MESTRE_SELOS);

        float maxChakra = NinjaFormulas.calculateMaxChakra(
            curvedEsp,
            cfg ? NarutoConfig.ESP_MAX_CHAKRA_PER_POINT.get().floatValue() : NinjaFormulas.DEFAULT_ESP_MAX_CHAKRA_PER_PT,
            hasMoldagem, hasReserva, hasUzumakiLacos,
            hasHyugaChakraRefinado, cfg ? NarutoConfig.HYUGA_CHAKRA_REFINADO_MAX_CK_PERCENT.get().floatValue() : 10.0F,
            hasUzumakiChakraDenso, cfg ? NarutoConfig.UZUMAKI_CHAKRA_DENSO_MAX_CK_PERCENT.get().floatValue() : 10.0F
        );
        float regenSec = NinjaFormulas.calculateChakraRegenPerSecond(
            curvedEsp, hasControle,
            cfg ? NarutoConfig.CHAKRA_REGEN_BASE.get().floatValue() : 1.2F,
            cfg ? NarutoConfig.CHAKRA_REGEN_PER_ESPIRITO.get().floatValue() : 0.14F,
            cfg ? NarutoConfig.CONTROLE_REFINADO_REGEN_BONUS.get().floatValue() : 1.2F
        );
        if (hasHyugaChakraRefinado) {
            regenSec += cfg ? NarutoConfig.HYUGA_CHAKRA_REFINADO_REGEN_BONUS.get().floatValue() : 0.8F;
        }
        if (hasUzumakiChakraDenso) {
            float densoRegenPct = cfg ? NarutoConfig.UZUMAKI_CHAKRA_DENSO_REGEN_BONUS_PERCENT.get().floatValue() : 20.0F;
            regenSec *= (1.0F + (densoRegenPct / 100.0F));
        }
        float combatRegenMult = cfg ? NarutoConfig.COMBAT_REGEN_MULT.get().floatValue() : NinjaFormulas.DEFAULT_COMBAT_REGEN_MULT;
        float combatRegenSec = NinjaFormulas.calculateCombatChakraRegenPerSecond(regenSec, true, combatRegenMult);
        double combatDelaySec = cfg ? NarutoConfig.COMBAT_REGEN_DELAY_SECONDS.get() : NinjaFormulas.DEFAULT_COMBAT_REGEN_DELAY_SEC;
        float chargeSec = NinjaFormulas.calculateChakraChargePerSecond(
            curvedEsp, hasMoldagem, hasConcentracao,
            cfg ? NarutoConfig.CHAKRA_CHARGE_BASE.get().floatValue() : 14.0F,
            cfg ? NarutoConfig.CHAKRA_CHARGE_PER_ESPIRITO.get().floatValue() : 0.80F,
            cfg ? NarutoConfig.CHARGE_RATE_MULT.get().floatValue() : NinjaFormulas.DEFAULT_CHARGE_RATE_MULT
        );
        float costMult = NinjaFormulas.calculateChakraCostMultiplier(hasControle, hasMaestria, hasHyugaFluxo);

        float seloBonus = cfg ? NarutoConfig.SELO_RAPIDO_NINJUTSU_BONUS.get().floatValue() : 0.12F;
        float maestriaBonus = cfg ? NarutoConfig.MAESTRIA_ELEMENTAL_NINJUTSU_BONUS.get().floatValue() : 0.18F;
        float fluxoBonus = cfg ? NarutoConfig.FLUXO_ARMA_NINJUTSU_BONUS.get().floatValue() : 0.06F;
        float uchihaBonus = cfg ? NarutoConfig.UCHIHA_INSTINTO_NINJUTSU_BONUS.get().floatValue() : 0.06F;
        float sharinganNin = cfg ? NarutoConfig.SHARINGAN_NINJUTSU_BONUS.get().floatValue() : 0.12F;

        float passiveNinFlat = NinjaFormulas.calculatePassiveNinjutsuFlatMultiplier(
            hasSelo, seloBonus, hasMaestria, maestriaBonus, hasFluxoArma, fluxoBonus,
            hasUchihaInstinto, uchihaBonus, sharinganOn, sharinganNin
        );
        float ninMult = NinjaFormulas.calculateNinjutsuMultiplier(
            curvedNin, cfg ? NarutoConfig.NINJUTSU_MULTIPLIER_PER_POINT.get().floatValue() : 0.068F,
            hasSelo, seloBonus, hasMaestria, maestriaBonus, hasFluxoArma, fluxoBonus,
            hasUchihaInstinto, uchihaBonus, sharinganOn, sharinganNin
        );

        double dodge = NinjaFormulas.calculateDodgeChance(
            effAgi,
            cfg ? NarutoConfig.AGI_DODGE_ASYMPTOTE.get() : NinjaFormulas.DEFAULT_AGI_DODGE_ASYMPTOTE,
            cfg ? NarutoConfig.AGI_DODGE_HALF_SCALE.get() : NinjaFormulas.DEFAULT_AGI_DODGE_SCALE,
            cfg ? NarutoConfig.MAX_DODGE_CHANCE.get() : NinjaFormulas.DEFAULT_MAX_DODGE_CHANCE,
            hasReflexo, cfg ? NarutoConfig.REFLEXO_ANBU_DODGE_BONUS.get() : 0.04D,
            hasUchihaInstinto, cfg ? NarutoConfig.UCHIHA_INSTINTO_DODGE_BONUS.get() : 0.02D,
            sharinganOn, cfg ? NarutoConfig.SHARINGAN_DODGE_BONUS.get() : 0.06D
        );
        double cdr = NinjaFormulas.calculateCooldownReduction(
            effAgi,
            cfg ? NarutoConfig.AGI_CDR_MAX.get() : NinjaFormulas.DEFAULT_AGI_CDR_MAX,
            cfg ? NarutoConfig.AGI_CDR_HALF_SCALE.get() : NinjaFormulas.DEFAULT_AGI_CDR_SCALE
        );
        float cdrMult = (float) Math.max(0.20D, 1.0D - cdr);
        double moveSpeed = NinjaFormulas.calculateMoveSpeedBonus(
            effAgi, hasPasso,
            cfg ? NarutoConfig.AGI_MOVE_SPEED_MAX.get() : NinjaFormulas.DEFAULT_AGI_SPEED_MAX,
            cfg ? NarutoConfig.AGI_MOVE_SPEED_HALF_SCALE.get() : NinjaFormulas.DEFAULT_AGI_SPEED_SCALE,
            cfg ? NarutoConfig.PASSO_SILENCIOSO_MOVE_SPEED_BONUS.get() : 0.05D
        );
        if (sharinganOn) {
            moveSpeed += cfg ? NarutoConfig.SHARINGAN_MOVE_SPEED_BONUS.get() : 0.12D;
        }
        if (byakuganOn) {
            moveSpeed += cfg ? NarutoConfig.BYAKUGAN_MOVE_SPEED_BONUS.get() : 0.05D;
        }

        double defX = NinjaFormulas.calculateDefenseFactorX(
            curvedVit, cfg ? NarutoConfig.VITALIDADE_DEFENSE_COEF.get() : NinjaFormulas.DEFAULT_VIT_DEF_COEF,
            hasCorpo, cfg ? NarutoConfig.CORPO_CALEJADO_DEFENSE_X.get() : NinjaFormulas.DEFAULT_CORPO_DEF_X,
            hasSenjuHeranca, cfg ? NarutoConfig.SENJU_HERANCA_DEFENSE_X.get() : NinjaFormulas.DEFAULT_SENJU_DEF_X
        );
        double dmgRedMult = 100.0D / (100.0D + defX);
        float fallMult = NinjaFormulas.calculateFallDamageMultiplier(hasPasso);

        boolean hasFocoElemental = safePassives.contains(PassiveRegistry.FOCO_ELEMENTAL);
        boolean hasUchihaChakraFogo = safeClan == ClanType.UCHIHA && safePassives.contains(PassiveRegistry.UCHIHA_CHAKRA_FOGO);
        boolean hasUchihaAfinidade = safeClan == ClanType.UCHIHA && safePassives.contains(PassiveRegistry.UCHIHA_AFINIDADE_FOGO_RAIO);
        float elemFocusBonusPct = hasFocoElemental
            ? (cfg ? NarutoConfig.FOCO_ELEMENTAL_DAMAGE_BONUS_PERCENT.get().floatValue() : 6.0F)
            : 0.0F;
        float katonBonusPct = elemFocusBonusPct + (hasUchihaChakraFogo ? (cfg ? NarutoConfig.UCHIHA_CHAKRA_FOGO_DAMAGE_BONUS_PERCENT.get().floatValue() : 8.0F) : 0.0F);
        float raitonBonusPct = elemFocusBonusPct + (hasUchihaAfinidade ? (cfg ? NarutoConfig.UCHIHA_AFINIDADE_RAITON_DAMAGE_BONUS_PERCENT.get().floatValue() : 10.0F) : 0.0F);
        float elemFocusMult = 1.0F + (elemFocusBonusPct / 100.0F);
        float katonMult = 1.0F + (katonBonusPct / 100.0F);
        float raitonMult = 1.0F + (raitonBonusPct / 100.0F);
        float katonCostRedPct = hasUchihaChakraFogo ? (cfg ? NarutoConfig.UCHIHA_CHAKRA_FOGO_COST_REDUCTION_PERCENT.get().floatValue() : 15.0F) : 0.0F;

        List<JutsuSimulation> jutsus = new ArrayList<>();
        float fbDmg = NinjaFormulas.calculateFireballDamage(cfg ? NarutoConfig.FIREBALL_DAMAGE_BASE.get().floatValue() : 6.0F, ninMult) * katonMult;
        float phDmg = NinjaFormulas.calculatePhoenixBallDamage(cfg ? NarutoConfig.PHOENIX_DAMAGE_PER_HIT.get().floatValue() : 7.2F, ninMult) * katonMult;
        float wbDmg = NinjaFormulas.calculateWaterBallDamage(cfg ? NarutoConfig.WATER_BALL_DAMAGE_BASE.get().floatValue() : 5.6F, ninMult) * elemFocusMult;
        float wdDmg = NinjaFormulas.calculateWaterDragonDamage(cfg ? NarutoConfig.WATER_DRAGON_DAMAGE_BASE.get().floatValue() : 10.5F, ninMult) * elemFocusMult;
        float windBladeDmg = NinjaFormulas.calculateWindBladeDamage(cfg ? NarutoConfig.WIND_BLADE_DAMAGE_BASE.get().floatValue() : 5.2F, ninMult) * elemFocusMult;
        float greatBreakDmg = NinjaFormulas.calculateGreatBreakthroughDamage(cfg ? NarutoConfig.GREAT_BREAKTHROUGH_DAMAGE_BASE.get().floatValue() : 3.0F, ninMult) * elemFocusMult;
        float tremorDmg = NinjaFormulas.calculateEarthTremorDamage(cfg ? NarutoConfig.EARTH_TREMOR_DAMAGE_BASE.get().floatValue() : 4.0F, ninMult) * elemFocusMult;
        float dischargeDmg = NinjaFormulas.calculateLightningDischargeDamage(cfg ? NarutoConfig.LIGHTNING_DISCHARGE_DAMAGE_BASE.get().floatValue() : 6.8F, ninMult) * raitonMult;
        float lanceDmg = NinjaFormulas.calculateLightningLanceDamage(cfg ? NarutoConfig.LIGHTNING_LANCE_DAMAGE_BASE.get().floatValue() : 13.0F, ninMult) * raitonMult;
        float shurikenDmg = NinjaFormulas.calculateShurikenDamage(
            cfg ? NarutoConfig.SHURIKEN_DAMAGE_BASE.get().floatValue() : 4.5F,
            cfg ? NarutoConfig.SHURIKEN_TAI_COEF.get().floatValue() : 0.12F,
            curvedTai, meleeMult
        );
        float lhDmg = NinjaFormulas.calculateLeafHurricaneDamage(
            cfg ? NarutoConfig.LEAF_HURRICANE_DAMAGE_BASE.get().floatValue() : 6.5F,
            cfg ? NarutoConfig.LEAF_HURRICANE_TAI_COEF.get().floatValue() : 0.17F,
            curvedTai, meleeMult
        );
        float rsDmg = NinjaFormulas.calculateRasenganBonusDamage(
            cfg ? NarutoConfig.RASENGAN_DAMAGE_BASE.get().floatValue() : 9.0F,
            cfg ? NarutoConfig.RASENGAN_ESP_COEF.get().floatValue() : 0.18F,
            cfg ? NarutoConfig.RASENGAN_NIN_COEF.get().floatValue() : 0.24F,
            curvedEsp, curvedNin, passiveNinFlat
        );

        float controlCdMult = hasUzumakiMestreSelos
            ? NinjaFormulas.calculateControlCooldownMultiplier(true, cfg ? NarutoConfig.UZUMAKI_MESTRE_SELOS_CD_REDUCTION_PERCENT.get().floatValue() : 15.0F)
            : 1.0F;
        jutsus.add(simJutsu(SkillRegistry.KATON_BOLA_FOGO, "Katon", fbDmg, cfg ? Math.max(0, NarutoConfig.FIREBALL_FIRE_SECONDS.get() - 1) : 2.0F, ninMult, ninCostK, costMult, katonCostRedPct, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.KATON_FLOR_FENIX, "Katon (1 hit/alvo)", phDmg, cfg ? Math.max(0, NarutoConfig.PHOENIX_FIRE_SECONDS.get() - 1) : 2.0F, ninMult, ninCostK, costMult, katonCostRedPct, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.SUITON_BALA_AGUA, "Suiton", wbDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult * controlCdMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.SUITON_DRAGAO_AGUA, "Suiton", wdDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult * controlCdMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.FUTON_LAMINA_VENTO, "Fūton", windBladeDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.FUTON_GRANDE_AVANCO, "Fūton", greatBreakDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.DOTON_TREMOR, "Doton", tremorDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult * controlCdMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.RAITON_DESCARGA_ESTATICA, "Raiton", dischargeDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult * controlCdMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.RAITON_LANCA_RELAMPAGO, "Raiton", lanceDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.TAIJUTSU_SHURIKEN, "Físico", shurikenDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.TAIJUTSU_FURACAO, "Físico", lhDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        jutsus.add(simJutsu(SkillRegistry.RASENGAN, "Físico (bônus)", rsDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        if (safeClan == ClanType.UCHIHA) {
            float fdDmg = NinjaFormulas.calculateFireDragonDamage(cfg ? NarutoConfig.FIRE_DRAGON_DAMAGE_BASE.get().floatValue() : 11.5F, ninMult) * katonMult;
            float chidoriDmg = NinjaFormulas.calculateChidoriDamage(cfg ? NarutoConfig.CHIDORI_DAMAGE_BASE.get().floatValue() : 12.0F, ninMult) * raitonMult;
            jutsus.add(simJutsu(SkillRegistry.KATON_DRAGAO_FOGO, "Katon", fdDmg, cfg ? Math.max(0, NarutoConfig.FIRE_DRAGON_FIRE_SECONDS.get() - 1) : 1.0F, ninMult, ninCostK, costMult, katonCostRedPct, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
            jutsus.add(simJutsu(SkillRegistry.UCHIHA_CHIDORI, "Raiton", chidoriDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        }
        if (safeClan == ClanType.HYUGA) {
            float vpDmg = NinjaFormulas.calculateVacuumPalmDamage(
                cfg ? NarutoConfig.VACUUM_PALM_DAMAGE_BASE.get().floatValue() : 5.0F,
                cfg ? NarutoConfig.VACUUM_PALM_TAI_COEF.get().floatValue() : 0.15F,
                curvedTai, meleeMult
            );
            jutsus.add(simJutsu(SkillRegistry.HYUGA_PALMA_VACUO, "Físico", vpDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        }
        if (safeClan == ClanType.UZUMAKI) {
            float chDmg = NinjaFormulas.calculateUzumakiChainsDamage(
                cfg ? NarutoConfig.UZUMAKI_CHAINS_DAMAGE_BASE.get().floatValue() : 4.5F,
                cfg ? NarutoConfig.UZUMAKI_CHAINS_ESP_COEF.get().floatValue() : 0.18F,
                cfg ? NarutoConfig.UZUMAKI_CHAINS_NIN_COEF.get().floatValue() : 0.18F,
                curvedEsp, curvedNin, passiveNinFlat
            );
            jutsus.add(simJutsu(SkillRegistry.UZUMAKI_CORRENTES, "Físico", chDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult * controlCdMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
            float giantMult = cfg ? NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_MULT.get().floatValue() : 1.5F;
            jutsus.add(simJutsu(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE, "Físico (bônus)", rsDmg * giantMult, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        }
        if (safeClan == ClanType.SENJU) {
            boolean hasSeivaVital = safePassives.contains(PassiveRegistry.SENJU_SEIVA_VITAL);
            float healAmt = NinjaFormulas.calculateSenjuHealAmount(
                (float) maxHealth,
                cfg ? NarutoConfig.SENJU_VITALITY_HEAL_BASE_PERCENT.get().floatValue() : 0.072F,
                cfg ? NarutoConfig.SENJU_VITALITY_HEAL_NIN_MAX_PERCENT.get().floatValue() : 0.020F,
                curvedNin
            );
            healAmt = NinjaFormulas.calculateBoostedHealAmount(
                healAmt,
                hasSeivaVital,
                cfg ? NarutoConfig.SENJU_SEIVA_VITAL_HEAL_BONUS_PERCENT.get().floatValue() : 20.0F,
                cfg ? NarutoConfig.SENJU_SEIVA_VITAL_MAX_BONUS_HP_PER_HEAL.get().floatValue() : 8.0F
            );
            float woodLanceDmg = NinjaFormulas.calculateWoodLanceDamage(
                cfg ? NarutoConfig.SENJU_MOKUTON_LANCA_DAMAGE_BASE.get().floatValue() : 7.5F,
                ninMult
            );
            jutsus.add(simJutsu(SkillRegistry.SENJU_VITALIDADE_FLORESTA, "Cura", healAmt, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
            jutsus.add(simJutsu(SkillRegistry.SENJU_MOKUTON_LANCA, "Físico", woodLanceDmg, 0.0F, ninMult, ninCostK, costMult, 0.0F, cdrMult, regenSec, combatRegenSec, combatDelaySec, chargeSec, maxChakra));
        }

        return new BuildReport(
            safeClan,
            baseVit, baseTai, baseAgi, baseEsp, baseNin,
            effVit, effTai, effAgi, effEsp, effNin,
            totalBase, totalTp,
            maxHealth,
            meleeHitFist, meleeHitSword,
            fistApsTheory, swordApsTheory,
            fistApsEff, swordApsEff,
            fistDpsTheory, fistDpsEff,
            swordDpsTheory, swordDpsEff,
            maxChakra, regenSec, combatRegenSec, chargeSec, costMult,
            ninMult, dodge, cdr, moveSpeed, defX, dmgRedMult, fallMult,
            jutsus
        );
    }

    private static JutsuSimulation simJutsu(
        String skillId,
        String elementLabel,
        float directValue,
        float fireResidual,
        float ninMult,
        double ninCostK,
        float costMult,
        float skillCostReductionPct,
        float cdrMult,
        float regenSec,
        float combatRegenSec,
        double combatDelaySec,
        float chargeSec,
        float maxChakra
    ) {
        SkillNode node = SkillRegistry.get(skillId);
        float baseCdSec = Math.max(0.5F, SkillRegistry.getEffectiveCooldownTicks(node) / 20.0F);
        float cdSec = Math.max(0.5F, baseCdSec * cdrMult);
        float baseCost = SkillRegistry.getEffectiveChakraCost(node);
        if (SkillRegistry.SENJU_VITALIDADE_FLORESTA.equals(skillId)) {
            float pct = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_VITALITY_COST_PCT_MAX_CHAKRA.get().floatValue() : 0.020F;
            baseCost = NinjaFormulas.calculateSenjuVitalityCost(baseCost, pct, maxChakra);
        }
        if (skillCostReductionPct > 0.0F) {
            baseCost *= NinjaFormulas.calculateKatonCostMultiplier(true, skillCostReductionPct);
        }
        baseCost = NinjaFormulas.calculateScaledJutsuChakraCost(baseCost, ninMult, ninCostK);
        float effCost = baseCost * costMult;
        int maxCastsFromPool = effCost > 0.0F ? (int) Math.floor(maxChakra / effCost) : 0;
        float totalPerCast = directValue + fireResidual;
        float burstDps = totalPerCast / cdSec;

        double inCombatCd = Math.min(cdSec, Math.max(0.0D, combatDelaySec));
        double outCombatCd = Math.max(0.0D, cdSec - inCombatCd);
        float combatRegenDuringCd = (float) ((inCombatCd * combatRegenSec) + (outCombatCd * regenSec));
        float deficit = Math.max(0.0F, effCost - combatRegenDuringCd);
        float chargeTime = deficit > 0.0F ? (deficit / Math.max(0.1F, chargeSec)) : 0.0F;
        float sustainedDps = totalPerCast / (cdSec + chargeTime);

        return new JutsuSimulation(
            skillId, node.getName(), elementLabel,
            directValue, fireResidual, effCost, cdSec,
            burstDps, sustainedDps, maxCastsFromPool, combatRegenDuringCd
        );
    }

    public static Set<String> collectAllPassivesForClan(ClanType clan) {
        Set<String> ids = new LinkedHashSet<>();
        for (PassiveNode node : PassiveRegistry.all()) {
            if (node.getRequiredClan() == null || node.getRequiredClan() == clan) {
                ids.add(node.getId());
            }
        }
        return ids;
    }
}
