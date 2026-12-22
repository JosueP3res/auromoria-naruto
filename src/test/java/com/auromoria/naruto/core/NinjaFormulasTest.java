package com.auromoria.naruto.core;

import com.auromoria.naruto.core.npc.NpcElementData;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.nbt.CompoundNBT;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NinjaFormulasTest {

    private static NinjaData createTestData(int baseCost, int interval, int increase, float maxElemResCap) {
        return new NinjaData() {
            @Override protected int getStatUpgradeCostBase() { return baseCost; }
            @Override protected int getStatUpgradeCostInterval() { return interval; }
            @Override protected int getStatUpgradeCostIncrease() { return increase; }
            @Override protected float getMaxElementalResistanceCap() { return maxElemResCap; }
            @Override protected int getClanBonusBase() { return 4; }
            @Override protected double getClanBonusPercent() { return 0.04D; }
            @Override protected double getSemClaUniversalTpDiscount() { return 0.20D; }
            @Override protected double getStatCurveScaleS() { return 100.0D; }
            @Override protected double getStatCurveCoefC() { return 0.5D; }
            @Override public double getJutsuCostNinScaleK() { return 1.0D; }
            @Override protected float getEspMaxChakraPerPoint() { return 10.0F; }
            @Override protected float getCombatRegenMult() { return 0.25F; }
            @Override protected double getCombatRegenDelaySeconds() { return 6.0D; }
            @Override protected float getChargeRateMult() { return 0.5F; }
            @Override protected boolean isConsecutiveCastPenaltyEnabled() { return false; }
            @Override protected float getConsecutiveCastPenaltyPercent() { return 0.25F; }
            @Override protected double getConsecutiveCastWindowSeconds() { return 10.0D; }
            @Override protected float getChakraRegenBase() { return 1.2F; }
            @Override protected float getChakraRegenPerEspirito() { return 0.14F; }
            @Override protected float getControleRefinadoRegenBonus() { return 1.2F; }
            @Override protected float getChakraChargeBase() { return 14.0F; }
            @Override protected float getChakraChargePerEspirito() { return 0.80F; }
            @Override protected float getNinjutsuMultiplierPerPoint() { return 0.068F; }
            @Override protected float getSeloRapidoNinjutsuBonus() { return 0.12F; }
            @Override protected float getMaestriaElementalNinjutsuBonus() { return 0.18F; }
            @Override protected float getFluxoArmaNinjutsuBonus() { return 0.06F; }
            @Override protected float getUchihaInstintoNinjutsuBonus() { return 0.06F; }
            @Override protected float getSharinganNinjutsuBonus() { return 0.12F; }
            @Override protected double getByakuganMeleeBonus() { return 0.05D; }
            @Override protected double getVitalidadeDefenseCoef() { return 0.35D; }
            @Override protected double getCorpoCalejadoDefenseX() { return 12.0D; }
            @Override protected double getSenjuHerancaDefenseX() { return 7.0D; }
            @Override protected double getAgiDodgeAsymptote() { return 0.28D; }
            @Override protected double getAgiDodgeHalfScale() { return 120.0D; }
            @Override protected double getMaxDodgeChance() { return 0.35D; }
            @Override protected double getReflexoAnbuDodgeBonus() { return 0.04D; }
            @Override protected double getUchihaInstintoDodgeBonus() { return 0.02D; }
            @Override protected double getSharinganDodgeBonus() { return 0.06D; }
            @Override protected double getAgiCdrMax() { return 0.35D; }
            @Override protected double getAgiCdrHalfScale() { return 150.0D; }
        };
    }

    @Test
    void tpUpgradeCostScalesAcrossAllAttributes() {
        assertEquals(2, NinjaFormulas.calculateUpgradeCost(0, 2, 2, 1));
        assertEquals(2, NinjaFormulas.calculateUpgradeCost(1, 2, 2, 1));
        assertEquals(3, NinjaFormulas.calculateUpgradeCost(2, 2, 2, 1));
        assertEquals(7, NinjaFormulas.calculateUpgradeCost(10, 2, 2, 1));
        assertEquals(27, NinjaFormulas.calculateUpgradeCost(50, 2, 2, 1));
        assertEquals(52, NinjaFormulas.calculateUpgradeCost(100, 2, 2, 1));
    }

    @Test
    void statRefundEqualsExactSumOfUpgradesRegardlessOfAttributeOrder() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        int initialTp = 500;
        data.setTpPoints(initialTp);

        int spentSum = 0;
        NinjaStat[] order = {
            NinjaStat.VITALIDADE, NinjaStat.TAIJUTSU, NinjaStat.AGILIDADE,
            NinjaStat.ESPIRITO, NinjaStat.NINJUTSU, NinjaStat.VITALIDADE,
            NinjaStat.NINJUTSU, NinjaStat.TAIJUTSU, NinjaStat.ESPIRITO
        };

        for (NinjaStat stat : order) {
            int expectedCost = data.getNextStatUpgradeCost();
            assertEquals(1, data.upgradeStat(stat, 1));
            spentSum += expectedCost;
        }

        assertEquals(initialTp - spentSum, data.getTpPoints());
        assertEquals(spentSum, NinjaFormulas.calculateTotalRefund(order.length, 2, 2, 1));

        int refunded = data.resetStatsAndRefundTp();
        assertEquals(spentSum, refunded);
        assertEquals(initialTp, data.getTpPoints());
        assertEquals(0, data.getTotalAllocatedStats());
    }

    @Test
    void multiPointUpgradeStopsWhenTpRunsOutAndRefundsExactAmount() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setTpPoints(12);

        int upgraded = data.upgradeStat(NinjaStat.TAIJUTSU, 10);
        assertEquals(4, upgraded);
        assertEquals(2, data.getTpPoints());

        int refunded = data.resetStatsAndRefundTp();
        assertEquals(10, refunded);
        assertEquals(12, data.getTpPoints());
    }

    @Test
    void phase3aHealthAndAttributeFormulasRespectCapsAndScaling() {
        // 0 pontos: base 30.0 HP
        assertEquals(30.0D, NinjaFormulas.calculateTotalMaxHealth(0, 0, false, false, false), 0.001D);
        // 100 pts em TAI (0 VIT): 30 + 100*1.25 = 155.0 HP
        assertEquals(155.0D, NinjaFormulas.calculateTotalMaxHealth(100, 0, false, false, false), 0.001D);
        // 100 pts Híbrida (25 VIT -> curva 22.2222) c/ Corpo Calejado (+5%): (30 + 125 + (25*100/112.5)*1.65) * 1.05
        double curved25 = NinjaFormulas.calculateCurvedStatPoints(25);
        assertEquals((30.0D + 125.0D + curved25 * 1.65D) * 1.05D, NinjaFormulas.calculateTotalMaxHealth(100, 25, true, false, false), 0.001D);

        // TAI=100 -> curva 66.6667 -> 1.0 + 66.6667 * 0.13 = 9.6667 bônus
        double curved100 = NinjaFormulas.calculateCurvedStatPoints(100);
        assertEquals(1.0D + curved100 * 0.13D, NinjaFormulas.calculateAttackDamageBonus(100), 0.001D);

        // AGI Velocidade (teto +60%) e CDR (teto -35%)
        assertEquals(0.25D, NinjaFormulas.calculateMoveSpeedBonus(75, true), 0.001D); // 0.6*(75/225)+0.05 = 0.25
        assertEquals(0.60D, NinjaFormulas.calculateMoveSpeedBonus(5000, true), 0.001D);
        assertEquals(0.175D, NinjaFormulas.calculateCooldownReduction(150, 0.35D, 150.0D), 0.001D);
        assertEquals(0.825F, NinjaFormulas.calculateCooldownMultiplier(150, 0.35D, 150.0D), 0.001F);

        assertEquals(4.00D, NinjaFormulas.calculateAttackSpeedBonus(500, false), 0.001D);
        assertEquals(4.60D, NinjaFormulas.calculateAttackSpeedBonus(500, true), 0.001D);
    }

    @Test
    void phase3aChakraNinjutsuAndLinearRasenganWorkCorrectly() {
        double curved20 = NinjaFormulas.calculateCurvedStatPoints(20); // 200 / 11 = 18.1818
        // Max Chakra: (100 + curved20*10 + 25) * (1 + 0.15 + 0.20)
        assertEquals((100.0F + (float) curved20 * 10.0F + 25.0F) * 1.35F, NinjaFormulas.calculateMaxChakra(20, true, true, true), 0.01F);
        // Regen: 1.2 + curved20*0.14 + 1.2
        assertEquals(1.2F + (float) curved20 * 0.14F + 1.2F, NinjaFormulas.calculateChakraRegenPerSecond(20, true), 0.01F);
        // Carga: (14 + curved20*0.80) * 1.45 * 0.5
        assertEquals((14.0F + (float) curved20 * 0.80F) * 1.45F * 0.5F, NinjaFormulas.calculateChakraChargePerSecond(20, true, true), 0.01F);
        assertEquals(0.70F, NinjaFormulas.calculateChakraCostMultiplier(true, true, true), 0.001F);

        // Sharingan multiplicativo: (1 + 0.12 + 0.18 + 0.06 + 0.06) * 1.12 = 1.42 * 1.12 = 1.5904
        float flatNin = NinjaFormulas.calculatePassiveNinjutsuFlatMultiplier(true, 0.12F, true, 0.18F, true, 0.06F, true, 0.06F, true, 0.12F);
        assertEquals(1.42F * 1.12F, flatNin, 0.001F);

        float ninMult = NinjaFormulas.calculateNinjutsuMultiplier(20, true, true, true, true, true);
        assertEquals((1.42F + (float) curved20 * 0.068F) * 1.12F, ninMult, 0.001F);
        assertEquals(6.0F * ninMult, NinjaFormulas.calculateFireballDamage(ninMult), 0.001F);
        assertEquals(7.2F * ninMult, NinjaFormulas.calculatePhoenixBallDamage(7.2F, ninMult), 0.001F);
        assertEquals(5.6F * ninMult, NinjaFormulas.calculateWaterBallDamage(ninMult), 0.001F);

        // Rasengan linear com ESP/NIN curvos: (9 + curved20*0.18 + curved20*0.24) * flatNin
        assertEquals((9.0F + (float) curved20 * 0.18F + (float) curved20 * 0.24F) * flatNin,
            NinjaFormulas.calculateRasenganBonusDamage(20, 20, flatNin), 0.001F);
    }

    @Test
    void phase3aDefenseDiminishingReturnsDodgeCapAndProportionalWeakness() {
        // Esquiva AGI(120 -> 0.14) + ANBU(0.04) + Uchiha(0.02) + Sharingan(0.06) = 0.26
        assertEquals(0.26D, NinjaFormulas.calculateDodgeChance(120, true, true, true), 0.001D);
        // Cap em 0.35 quando AGI muito alta
        assertEquals(0.35D, NinjaFormulas.calculateDodgeChance(1200, true, true, true), 0.001D);
        // AGI(0) + apenas ANBU(0.04) = 0.04
        assertEquals(0.04D, NinjaFormulas.calculateDodgeChance(0, true, false, false), 0.001D);

        // Defesa 100/(100+X): VIT=100 -> curva 66.6667 -> X=66.6667*0.35+12 = 35.3333
        double x100 = NinjaFormulas.calculateCurvedStatPoints(100) * 0.35D + 12.0D;
        assertEquals(100.0D / (100.0D + x100), NinjaFormulas.calculateDamageReductionMultiplier(100, true, false), 0.0001D);

        // Fraqueza proporcional -22%: 20 -> 15.6; golpe fraco (1.0) não zera (piso 1.0)
        assertEquals(15.6F, NinjaFormulas.applyProportionalWeakness(20.0F, 22.0F, 1.0F), 0.001F);
        assertEquals(1.0F, NinjaFormulas.applyProportionalWeakness(1.0F, 22.0F, 1.0F), 0.001F);

        assertEquals(0.65F, NinjaFormulas.calculateFallDamageMultiplier(true), 0.001F);
        assertEquals(75.0F, NinjaFormulas.clampPlayerElementalResistance(95.0F, 75.0F), 0.001F);
        assertEquals(-100.0F, NinjaFormulas.clampPlayerElementalResistance(-150.0F, 75.0F), 0.001F);
        assertEquals(75.0F, NinjaFormulas.calculateElementalDamage(100.0F, 50.0F, 50.0F), 0.001F);
        assertEquals(150.0F, NinjaFormulas.calculateElementalDamage(100.0F, 0.0F, -50.0F), 0.001F);
        assertEquals(0.0F, NinjaFormulas.calculateElementalDamage(100.0F, 100.0F, 100.0F), 0.001F);
    }

    @Test
    void universalJutsusAreUnlockedWithoutAndarAgua() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setBaseStat(NinjaStat.NINJUTSU, 12);
        data.setBaseStat(NinjaStat.TAIJUTSU, 18);
        data.setBaseStat(NinjaStat.AGILIDADE, 15);
        data.setTpPoints(500);

        assertTrue(data.purchaseSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertTrue(data.purchaseSkill(SkillRegistry.TAIJUTSU_FURACAO));
    }

    @Test
    void invalidSkillAndPassiveIdsAreRejected() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        assertFalse(data.unlockSkill("skill_que_nao_existe"));
        assertFalse(data.unlockPassive("passiva_inventada"));
        assertTrue(data.getUnlockedSkills().isEmpty());
        assertTrue(data.getUnlockedPassives().isEmpty());
    }

    @Test
    void changingClanRefundsIncompatibleNodesAndClearsInvalidSelection() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.UCHIHA);
        data.setTpPoints(10);

        assertTrue(data.unlockPassive(PassiveRegistry.MOLDAGEM_BASICA));
        assertTrue(data.unlockPassive(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ));
        assertTrue(data.unlockSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertTrue(data.unlockSkill(SkillRegistry.UCHIHA_SHARINGAN));
        assertTrue(data.unlockSkill(SkillRegistry.UCHIHA_CHIDORI));

        data.setSelectedSkillId(SkillRegistry.UCHIHA_CHIDORI);
        data.setSharinganActive(true);

        int refunded = data.switchClanAndRefundIncompatible(ClanType.HYUGA);

        assertEquals(35 + 50 + 380, refunded);
        assertEquals(10 + 465, data.getTpPoints());
        assertEquals(ClanType.HYUGA, data.getClan());
        assertTrue(data.hasPassive(PassiveRegistry.MOLDAGEM_BASICA));
        assertFalse(data.hasPassive(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ));
        assertTrue(data.hasSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertFalse(data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN));
        assertFalse(data.isSharinganActive());
        assertEquals("", data.getSelectedSkillId());
    }

    @Test
    void playerElementalResistanceRespectsConfigurableCap() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setBaseElementalResistancePercent(NinjaElement.KATON, 60.0F);
        data.setItemElementalResistanceBonus(NinjaElement.KATON, 30.0F);
        assertEquals(75.0F, data.getElementalResistancePercent(NinjaElement.KATON), 0.001F);

        data.setBaseElementalResistancePercent(NinjaElement.FISICO, 40.0F);
        assertEquals(40.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);
    }

    @Test
    void legacyNpcElementNbtWithNenhumOrEmptyDefaultsToFisico() {
        NpcElementData npcData = new NpcElementData();
        CompoundNBT legacyNbt = new CompoundNBT();
        legacyNbt.putString("DamageElement", "nenhum");
        npcData.deserializeNBT(legacyNbt);
        assertEquals(NinjaElement.FISICO, npcData.getDamageElement());

        CompoundNBT emptyNbt = new CompoundNBT();
        npcData.deserializeNBT(emptyNbt);
        assertEquals(NinjaElement.FISICO, npcData.getDamageElement());
    }

    @Test
    void buildSimulatorMatchesPhase3aFormulasAndSingleTargetPhoenix() {
        BuildSimulator.BuildReport report = BuildSimulator.simulate(
            0, 100, 0, 0, 0,
            ClanType.SEM_CLA,
            java.util.Collections.emptySet(),
            false,
            2, 2, 1
        );
        // 30 + 100*1.25 = 155 HP; TAI=100 -> curva 66.6667 -> punho = 1 + (1 + 66.6667*0.13) = 10.6667
        double curved100 = NinjaFormulas.calculateCurvedStatPoints(100);
        double expectedFist = 1.0D + (1.0D + curved100 * 0.13D);
        assertEquals(155.0D, report.maxHealth, 0.001D);
        assertEquals(expectedFist, report.meleeHitFist, 0.001D);
        assertEquals(expectedFist * 4.0D, report.meleeDpsFistTheoretical, 0.001D);
        assertEquals(expectedFist * 2.0D, report.meleeDpsFistEffective, 0.001D);
        assertEquals(2650, report.totalTpCost);

        BuildSimulator.JutsuSimulation phoenix = report.jutsus.stream()
            .filter(j -> SkillRegistry.KATON_FLOR_FENIX.equals(j.id))
            .findFirst()
            .orElseThrow(AssertionError::new);
        assertEquals(7.2F * report.ninjutsuMultiplier, phoenix.damagePerCast, 0.001F);
    }

    @Test
    void scaledClanBonusPoolDistributesProportionallyAndPreservesTotal() {
        assertEquals(6, ClanType.UCHIHA.getBonusPoolForPoints(50));
        assertEquals(8, ClanType.HYUGA.getBonusPoolForPoints(100));
        assertEquals(12, ClanType.UZUMAKI.getBonusPoolForPoints(200));
        assertEquals(20, ClanType.SENJU.getBonusPoolForPoints(400));

        for (ClanType clan : new ClanType[]{ClanType.UCHIHA, ClanType.HYUGA, ClanType.UZUMAKI, ClanType.SENJU}) {
            int sum = 0;
            for (NinjaStat stat : NinjaStat.values()) {
                sum += clan.getScaledStatBonus(stat, 200, 4, 0.04D);
            }
            assertEquals(12, sum);
        }
    }

    @Test
    void semClaFreeBonusAllocationAndUniversalTpDiscountHaveZeroRefundExploit() {
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.SEM_CLA);
        data.setBaseStat(NinjaStat.NINJUTSU, 50);
        data.setBaseStat(NinjaStat.ESPIRITO, 50); // total 100 pts -> pool = 4 + 4 = 8 pontos livres

        assertEquals(8, data.getFreeStatBonusPool());
        assertEquals(8, data.getUnspentFreeStatBonuses());
        assertEquals(5, data.allocateFreeStatBonus(NinjaStat.TAIJUTSU, 5));
        assertEquals(3, data.allocateFreeStatBonus(NinjaStat.AGILIDADE, 10)); // cap no restante (3)
        assertEquals(0, data.getUnspentFreeStatBonuses());
        assertEquals(5, data.getEffectiveStat(NinjaStat.TAIJUTSU));
        assertEquals(3, data.getEffectiveStat(NinjaStat.AGILIDADE));

        // Desconto de -20% na árvore universal e reembolso exato (sem inflar após troca de clã)
        data.setTpPoints(100);
        assertTrue(data.purchasePassive(PassiveRegistry.MOLDAGEM_BASICA)); // base 5 -> paga 4
        assertTrue(data.purchaseSkill(SkillRegistry.KATON_BOLA_FOGO));    // base 25 -> paga 20
        assertEquals(100 - 4 - 20, data.getTpPoints());

        data.switchClanAndRefundIncompatible(ClanType.UCHIHA);
        assertEquals(0, data.getAllocatedFreeStatBonuses()); // bônus livre zerado ao entrar em clã
        assertEquals(24, data.resetPassivesAndRefundTp() + data.resetSkillsAndRefundTp());
        assertEquals(100, data.getTpPoints());
    }

    @Test
    void gentleFistCapSenjuScalingAndNinjutsuSuppressionWorkCorrectly() {
        // Punho Gentil 0.46% de 500 HP = 2.3; vs Boss 20.000 HP = teto 25.0
        assertEquals(2.3F, NinjaFormulas.calculateGentleFistInternalDamage(500.0F, 0.0046F, 25.0F), 0.001F);
        assertEquals(25.0F, NinjaFormulas.calculateGentleFistInternalDamage(20_000.0F, 0.0046F, 25.0F), 0.001F);

        // Supressão NIN -24% sobre mult 3.0 -> 2.28
        assertEquals(2.28F, NinjaFormulas.applyNinjutsuSuppression(3.0F, 24.0F), 0.001F);

        // Senju custo escalonado (18 + 2% de 1000 = 38) e cura percentual (40 NIN -> curva 33.3333)
        assertEquals(38.0F, NinjaFormulas.calculateSenjuVitalityCost(18.0F, 0.02F, 1000.0F), 0.001F);
        double curved40 = NinjaFormulas.calculateCurvedStatPoints(40);
        assertEquals(500.0F * (0.072F + (float) curved40 * 0.00025F),
            NinjaFormulas.calculateSenjuHealAmount(500.0F, 0.072F, 0.020F, 40), 0.001F);

        // Uzumaki +7.5% HP vs Senju +4% HP (50 VIT -> curva 40.0 -> base: 30 + 125 + 40*1.65 = 221.0)
        double uzuHp = NinjaFormulas.calculateTotalMaxHealth(100, 50, false, true, false);
        double senHp = NinjaFormulas.calculateTotalMaxHealth(100, 50, false, false, true);
        assertEquals(221.0D * 1.075D, uzuHp, 0.001D);
        assertEquals(221.0D * 1.04D, senHp, 0.001D);
    }

    @Test
    void diminishingReturnsCurveAppliesToEffectsNotRawRequirementsAndScalesJutsuCost() {
        assertEquals(40.0D, NinjaFormulas.calculateCurvedStatPoints(50), 0.001D);
        assertEquals(100.0D / 1.5D, NinjaFormulas.calculateCurvedStatPoints(100), 0.001D);
        assertEquals(100.0D, NinjaFormulas.calculateCurvedStatPoints(200), 0.001D);
        assertEquals(400.0D / 3.0D, NinjaFormulas.calculateCurvedStatPoints(400), 0.001D);

        // Requisito usa bruto (10 NIN bruto >= 10 -> libera Bola de Fogo), efeito usa curva (9.5238 NIN)
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setBaseStat(NinjaStat.NINJUTSU, 10);
        data.setBaseStat(NinjaStat.AGILIDADE, 100);
        data.setTpPoints(100);
        assertTrue(data.purchaseSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertEquals(10, data.getEffectiveStat(NinjaStat.NINJUTSU));
        assertEquals(1000.0D / 105.0D, data.getCurvedStat(NinjaStat.NINJUTSU), 0.0001D);
        assertEquals(100.0D, data.getCurvedStat(NinjaStat.AGILIDADE), 0.0001D); // AGI fora da curva

        // Custo de chakra dos jutsus = base * (1 + k * (ninMult - 1)), k = 1.0
        float scaledCost = SkillRegistry.getEffectiveChakraCost(SkillRegistry.get(SkillRegistry.KATON_BOLA_FOGO), data);
        float expectedCost = 18.0F * (1.0F + 1.0F * (data.getNinjutsuMultiplier() - 1.0F));
        assertEquals(expectedCost, scaledCost, 0.001F);

        // Regen de combate (25% por 6s = 120 ticks, reinicia em novo cast) e interrupção de carga [C] (1.5s)
        float normalRegen = data.getChakraRegenPerSecond();
        assertEquals(normalRegen, data.getEffectiveChakraRegenPerSecond(500L), 0.001F);
        data.recordJutsuCast(500L);
        assertTrue(data.isInCombatRegenWindow(560L));
        assertEquals(normalRegen * 0.25F, data.getEffectiveChakraRegenPerSecond(620L), 0.001F);
        assertEquals(normalRegen, data.getEffectiveChakraRegenPerSecond(621L), 0.001F);
        data.recordJutsuCast(580L); // reinicia janela (até 700L)
        assertTrue(data.isInCombatRegenWindow(700L));

        data.setChargingChakra(true);
        data.interruptChakraCharge(700L, 30L);
        assertFalse(data.isChargingChakra());
        assertTrue(data.isChargeBlocked(729L));
        assertFalse(data.isChargeBlocked(730L));

        // Penalidade opcional por lançamento seguido (desligada por padrão -> 1.0F)
        assertEquals(1.0F, data.getConsecutiveCastCostMultiplier(100L), 0.001F);
        assertEquals(1.0F, NinjaFormulas.calculateConsecutiveCastMultiplier(2, false, 0.25F), 0.001F);
        assertEquals(1.5F, NinjaFormulas.calculateConsecutiveCastMultiplier(2, true, 0.25F), 0.001F);

        // Conferência das 4 faixas híbridas 25/25/15/15/20 (Sem Clã) via BuildSimulator
        int[][] tiers = {
            {13, 12, 8, 7, 10},
            {25, 25, 15, 15, 20},
            {50, 50, 30, 30, 40},
            {100, 100, 60, 60, 80}
        };
        int[] expectedCasts = {5, 5, 6, 6};
        for (int i = 0; i < tiers.length; i++) {
            int[] t = tiers[i];
            BuildSimulator.BuildReport r = BuildSimulator.simulate(
                t[0], t[1], t[2], t[3], t[4],
                ClanType.SEM_CLA, java.util.Collections.emptySet(), false, 2, 2, 1
            );
            BuildSimulator.JutsuSimulation fb = r.jutsus.stream()
                .filter(j -> SkillRegistry.KATON_BOLA_FOGO.equals(j.id))
                .findFirst().orElseThrow(AssertionError::new);
            assertEquals(expectedCasts[i], fb.maxCastsFromPool);
            assertTrue(fb.combatRegenDuringCd <= fb.effectiveChakraCost * 0.10F);
        }
    }

    @Test
    void tenNewUniversalSkillsHaveExactCostsReqsFormulasAndStates() {
        String[] newIds = {
            SkillRegistry.FUTON_LAMINA_VENTO,
            SkillRegistry.FUTON_GRANDE_AVANCO,
            SkillRegistry.DOTON_ARMADURA_PEDRA,
            SkillRegistry.DOTON_TREMOR,
            SkillRegistry.RAITON_DESCARGA_ESTATICA,
            SkillRegistry.RAITON_LANCA_RELAMPAGO,
            SkillRegistry.SHUNSHIN,
            SkillRegistry.SUITON_DRAGAO_AGUA,
            SkillRegistry.KAI,
            SkillRegistry.TAIJUTSU_SHURIKEN
        };
        for (String id : newIds) {
            assertNotNull(SkillRegistry.get(id), "Skill ausente: " + id);
        }

        // Custos de TP e dependências
        assertEquals(60, SkillRegistry.get(SkillRegistry.FUTON_LAMINA_VENTO).getTpCost());
        assertEquals(110, SkillRegistry.get(SkillRegistry.FUTON_GRANDE_AVANCO).getTpCost());
        assertEquals(110, SkillRegistry.get(SkillRegistry.DOTON_ARMADURA_PEDRA).getTpCost());
        assertEquals(110, SkillRegistry.get(SkillRegistry.DOTON_TREMOR).getTpCost());
        assertEquals(90, SkillRegistry.get(SkillRegistry.RAITON_DESCARGA_ESTATICA).getTpCost());
        assertEquals(350, SkillRegistry.get(SkillRegistry.RAITON_LANCA_RELAMPAGO).getTpCost());
        assertEquals(130, SkillRegistry.get(SkillRegistry.SHUNSHIN).getTpCost());
        assertEquals(300, SkillRegistry.get(SkillRegistry.SUITON_DRAGAO_AGUA).getTpCost());
        assertEquals(SkillRegistry.SUITON_BALA_AGUA, SkillRegistry.get(SkillRegistry.SUITON_DRAGAO_AGUA).getParentId());
        assertEquals(150, SkillRegistry.get(SkillRegistry.KAI).getTpCost());
        assertEquals(50, SkillRegistry.get(SkillRegistry.TAIJUTSU_SHURIKEN).getTpCost());

        // Fórmulas de dano
        float ninMult = 2.5F;
        assertEquals(5.2F * ninMult, NinjaFormulas.calculateWindBladeDamage(ninMult), 0.001F);
        assertEquals(3.0F * ninMult, NinjaFormulas.calculateGreatBreakthroughDamage(ninMult), 0.001F);
        assertEquals(4.0F * ninMult, NinjaFormulas.calculateEarthTremorDamage(ninMult), 0.001F);
        assertEquals(6.8F * ninMult, NinjaFormulas.calculateLightningDischargeDamage(ninMult), 0.001F);
        assertEquals(13.0F * ninMult, NinjaFormulas.calculateLightningLanceDamage(ninMult), 0.001F);
        assertEquals(10.5F * ninMult, NinjaFormulas.calculateWaterDragonDamage(ninMult), 0.001F);

        double curved50 = NinjaFormulas.calculateCurvedStatPoints(50);
        assertEquals((4.5F + (float) curved50 * 0.12F) * 1.10F,
            NinjaFormulas.calculateShurikenDamage(50, 1.10D), 0.001F);

        // Armadura de Pedra concede +10% resistência Física e Shunshin expira corretamente
        NinjaData data = createTestData(2, 2, 1, 75.0F);
        assertEquals(0.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);
        data.setStoneArmorActive(true);
        assertEquals(10.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);
        data.setStoneArmorActive(false);
        assertEquals(0.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);

        data.setShunshinExpireTick(240L);
        assertTrue(data.isShunshinReady(239L));
        assertFalse(data.isShunshinReady(240L));

        // Dragão de Água exige Suiton: Bala de Água desbloqueada
        data.setBaseStat(NinjaStat.NINJUTSU, 70);
        data.setBaseStat(NinjaStat.ESPIRITO, 45);
        data.setTpPoints(1000);
        assertFalse(data.purchaseSkill(SkillRegistry.SUITON_DRAGAO_AGUA));
        assertTrue(data.purchaseSkill(SkillRegistry.SUITON_BALA_AGUA));
        assertTrue(data.purchaseSkill(SkillRegistry.SUITON_DRAGAO_AGUA));
    }

    @Test
    void tenNewUniversalPassivesHaveExactCostsReqsFormulasAndStates() {
        String[] newPassiveIds = {
            PassiveRegistry.PELE_DE_PEDRA,
            PassiveRegistry.VEU_CHAKRA_ELEMENTAL,
            PassiveRegistry.FOCO_ELEMENTAL,
            PassiveRegistry.RETORNO_CHAKRA,
            PassiveRegistry.INSTINTO_SOBREVIVENCIA,
            PassiveRegistry.CONTRA_GOLPE,
            PassiveRegistry.GOLPE_DECISIVO,
            PassiveRegistry.PRESSAO_CONSTANTE,
            PassiveRegistry.MENTE_CALMA,
            PassiveRegistry.RESPIRACAO_CONTROLADA
        };
        for (String id : newPassiveIds) {
            assertNotNull(PassiveRegistry.get(id), "Passiva ausente: " + id);
        }

        assertEquals(100, PassiveRegistry.get(PassiveRegistry.PELE_DE_PEDRA).getTpCost());
        assertEquals(100, PassiveRegistry.get(PassiveRegistry.VEU_CHAKRA_ELEMENTAL).getTpCost());
        assertEquals(120, PassiveRegistry.get(PassiveRegistry.FOCO_ELEMENTAL).getTpCost());
        assertEquals(140, PassiveRegistry.get(PassiveRegistry.RETORNO_CHAKRA).getTpCost());
        assertEquals(180, PassiveRegistry.get(PassiveRegistry.INSTINTO_SOBREVIVENCIA).getTpCost());
        assertEquals(150, PassiveRegistry.get(PassiveRegistry.CONTRA_GOLPE).getTpCost());
        assertEquals(200, PassiveRegistry.get(PassiveRegistry.GOLPE_DECISIVO).getTpCost());
        assertEquals(160, PassiveRegistry.get(PassiveRegistry.PRESSAO_CONSTANTE).getTpCost());
        assertEquals(120, PassiveRegistry.get(PassiveRegistry.MENTE_CALMA).getTpCost());
        assertEquals(50, PassiveRegistry.get(PassiveRegistry.RESPIRACAO_CONTROLADA).getTpCost());

        NinjaData data = createTestData(2, 2, 1, 75.0F);
        assertTrue(data.unlockPassive(PassiveRegistry.PELE_DE_PEDRA));
        assertTrue(data.unlockPassive(PassiveRegistry.VEU_CHAKRA_ELEMENTAL));
        assertTrue(data.unlockPassive(PassiveRegistry.FOCO_ELEMENTAL));
        assertTrue(data.unlockPassive(PassiveRegistry.RETORNO_CHAKRA));
        assertTrue(data.unlockPassive(PassiveRegistry.INSTINTO_SOBREVIVENCIA));
        assertTrue(data.unlockPassive(PassiveRegistry.CONTRA_GOLPE));
        assertTrue(data.unlockPassive(PassiveRegistry.GOLPE_DECISIVO));
        assertTrue(data.unlockPassive(PassiveRegistry.PRESSAO_CONSTANTE));
        assertTrue(data.unlockPassive(PassiveRegistry.MENTE_CALMA));
        assertTrue(data.unlockPassive(PassiveRegistry.RESPIRACAO_CONTROLADA));

        // Resistências e bônus elementais passivos
        assertEquals(4.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);
        data.setStoneArmorActive(true);
        assertEquals(14.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);
        for (NinjaElement elem : new NinjaElement[]{NinjaElement.KATON, NinjaElement.SUITON, NinjaElement.FUTON, NinjaElement.DOTON, NinjaElement.RAITON}) {
            assertEquals(8.0F, data.getElementalResistancePercent(elem), 0.001F);
            assertEquals(6.0F, data.getElementalDamageBonusPercent(elem), 0.001F);
        }
        assertEquals(0.0F, data.getElementalDamageBonusPercent(NinjaElement.FISICO), 0.001F);

        // Retorno de Chakra: +30% regen passiva abaixo de 25% CK
        data.setCurrentChakra(data.getMaxChakra() * 0.50F);
        float normalRegen = data.getChakraRegenPerSecond();
        data.setCurrentChakra(data.getMaxChakra() * 0.20F);
        assertEquals(normalRegen * 1.30F, data.getChakraRegenPerSecond(), 0.001F);

        // Respiração Controlada (-30% custo Caminhar Água/Parede) e Mente Calma (-25% duração debuff)
        assertEquals(0.70F, data.getChakraControlCostMultiplier(), 0.001F);
        assertEquals(60, NinjaFormulas.calculateReducedDebuffDurationTicks(80, true, 25.0F));

        // Instinto de Sobrevivência (5s ativo, 60s CD) e Contra-golpe (3s após esquiva)
        assertTrue(data.canTriggerSurvivalInstinct(1000L));
        data.triggerSurvivalInstinct(1000L, 100L, 1200L);
        assertTrue(data.isSurvivalInstinctActive(1099L));
        assertFalse(data.isSurvivalInstinctActive(1100L));
        assertFalse(data.canTriggerSurvivalInstinct(2199L));
        assertTrue(data.canTriggerSurvivalInstinct(2200L));

        data.setCounterStrikeExpireTick(560L);
        assertTrue(data.isCounterStrikeReady(559L));
        assertFalse(data.isCounterStrikeReady(560L));

        // Golpe Decisivo (+10% melee < 35% HP) e Pressão Constante (+2%/golpe em 3s, máx +10%)
        assertEquals(1.10D, NinjaFormulas.calculateDecisiveStrikeMultiplier(30.0D, 100.0D, true, 35.0D, 10.0D), 0.001D);
        assertEquals(1.00D, NinjaFormulas.calculateDecisiveStrikeMultiplier(35.0D, 100.0D, true, 35.0D, 10.0D), 0.001D);

        java.util.UUID targetA = java.util.UUID.randomUUID();
        java.util.UUID targetB = java.util.UUID.randomUUID();
        assertEquals(0, data.updateConstantPressureHit(targetA, 100L, 60L, 5));
        assertEquals(1, data.updateConstantPressureHit(targetA, 120L, 60L, 5));
        assertEquals(2, data.updateConstantPressureHit(targetA, 140L, 60L, 5));
        assertEquals(3, data.updateConstantPressureHit(targetA, 160L, 60L, 5));
        assertEquals(4, data.updateConstantPressureHit(targetA, 180L, 60L, 5));
        assertEquals(5, data.updateConstantPressureHit(targetA, 200L, 60L, 5));
        assertEquals(5, data.updateConstantPressureHit(targetA, 220L, 60L, 5)); // cap 5 (+10%)
        assertEquals(1.10D, NinjaFormulas.calculateConstantPressureMultiplier(5, true, 2.0D, 10.0D), 0.001D);
        assertEquals(0, data.updateConstantPressureHit(targetB, 230L, 60L, 5)); // troca de alvo reseta
        assertEquals(0, data.updateConstantPressureHit(targetB, 300L, 60L, 5)); // expirou 3s reseta

        // BuildSimulator aplica +6% de Foco Elemental nos jutsus elementais
        BuildSimulator.BuildReport baseReport = BuildSimulator.simulate(0, 0, 0, 0, 40, ClanType.SEM_CLA, java.util.Collections.emptySet(), false, 2, 2, 1);
        BuildSimulator.BuildReport focusReport = BuildSimulator.simulate(0, 0, 0, 0, 40, ClanType.SEM_CLA, java.util.Collections.singleton(PassiveRegistry.FOCO_ELEMENTAL), false, 2, 2, 1);
        float baseFb = baseReport.jutsus.stream().filter(j -> SkillRegistry.KATON_BOLA_FOGO.equals(j.id)).findFirst().orElseThrow(AssertionError::new).damagePerCast;
        float focusFb = focusReport.jutsus.stream().filter(j -> SkillRegistry.KATON_BOLA_FOGO.equals(j.id)).findFirst().orElseThrow(AssertionError::new).damagePerCast;
        assertEquals(baseFb * 1.06F, focusFb, 0.001F);
    }

    @Test
    void uchihaNewSkillsAndPassivesWorkCorrectlyAndAreClanExclusive() {
        String[] uchihaSkills = {
            SkillRegistry.UCHIHA_SHARINGAN_2,
            SkillRegistry.UCHIHA_GENJUTSU_ILUSAO,
            SkillRegistry.KATON_DRAGAO_FOGO,
            SkillRegistry.UCHIHA_ESPELHO_CHAKRA,
            SkillRegistry.UCHIHA_CHIDORI
        };
        for (String id : uchihaSkills) {
            assertNotNull(SkillRegistry.get(id));
            assertEquals(ClanType.UCHIHA, SkillRegistry.get(id).getRequiredClan());
        }
        assertEquals(SkillRegistry.KATON_FLOR_FENIX, SkillRegistry.get(SkillRegistry.KATON_DRAGAO_FOGO).getParentId());
        assertEquals(250, SkillRegistry.get(SkillRegistry.UCHIHA_SHARINGAN_2).getTpCost());
        assertEquals(220, SkillRegistry.get(SkillRegistry.UCHIHA_GENJUTSU_ILUSAO).getTpCost());
        assertEquals(300, SkillRegistry.get(SkillRegistry.KATON_DRAGAO_FOGO).getTpCost());
        assertEquals(200, SkillRegistry.get(SkillRegistry.UCHIHA_ESPELHO_CHAKRA).getTpCost());
        assertEquals(380, SkillRegistry.get(SkillRegistry.UCHIHA_CHIDORI).getTpCost());

        String[] uchihaPassives = {
            PassiveRegistry.UCHIHA_OLHOS_LEEM,
            PassiveRegistry.UCHIHA_CHAKRA_FOGO,
            PassiveRegistry.UCHIHA_AFINIDADE_FOGO_RAIO,
            PassiveRegistry.UCHIHA_EFICIENCIA_SHARINGAN,
            PassiveRegistry.UCHIHA_SANGUE_DESPERTO
        };
        for (String id : uchihaPassives) {
            assertNotNull(PassiveRegistry.get(id));
            assertEquals(ClanType.UCHIHA, PassiveRegistry.get(id).getRequiredClan());
        }

        // Fórmulas de Sharingan upkeep, custo Katon, Espelho de Chakra e dano de Dragão de Fogo / Chidori
        assertEquals((1.2F + 0.5F) * 0.75F,
            NinjaFormulas.calculateSharinganUpkeepPerSecond(1.2F, true, 0.5F, true, 25.0F), 0.001F);
        assertEquals(0.85F, NinjaFormulas.calculateKatonCostMultiplier(true, 15.0F), 0.001F);
        assertEquals(20.0F, NinjaFormulas.calculateChakraMirrorReflectDamage(50.0F, 100.0F, 20.0F), 0.001F);
        assertEquals(12.0F, NinjaFormulas.calculateChakraMirrorReflectDamage(12.0F, 100.0F, 20.0F), 0.001F);
        assertEquals(23.0F, NinjaFormulas.calculateFireDragonDamage(2.0F), 0.001F);
        assertEquals(24.0F, NinjaFormulas.calculateChidoriDamage(2.0F), 0.001F);

        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.SEM_CLA);
        data.setBaseStat(NinjaStat.NINJUTSU, 80);
        data.setBaseStat(NinjaStat.ESPIRITO, 60);
        data.setBaseStat(NinjaStat.AGILIDADE, 50);
        data.setBaseStat(NinjaStat.VITALIDADE, 20);
        data.setTpPoints(5000);
        assertFalse(data.purchaseSkill(SkillRegistry.UCHIHA_CHIDORI)); // Sem Clã não compra skill Uchiha

        data.setClan(ClanType.UCHIHA);
        assertTrue(data.unlockSkill(SkillRegistry.UCHIHA_SHARINGAN));
        assertTrue(data.unlockSkill(SkillRegistry.UCHIHA_SHARINGAN_2));
        assertTrue(data.unlockSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertTrue(data.unlockPassive(PassiveRegistry.UCHIHA_OLHOS_LEEM));
        assertTrue(data.unlockPassive(PassiveRegistry.UCHIHA_CHAKRA_FOGO));
        assertTrue(data.unlockPassive(PassiveRegistry.UCHIHA_AFINIDADE_FOGO_RAIO));
        assertTrue(data.unlockPassive(PassiveRegistry.UCHIHA_SANGUE_DESPERTO));

        // Sharingan 2 Tomoe soma +0.10 ninMult e +8% esquiva vs projéteis/jutsus (+6% Olhos que Leem)
        float ninOff = data.getNinjutsuMultiplier();
        data.setSharinganActive(true);
        assertEquals(ninOff * 1.12F + 0.10F, data.getNinjutsuMultiplier(), 0.001F);

        double meleeDodge = data.getDodgeChance(false);
        double projDodge = data.getDodgeChance(true);
        assertEquals(meleeDodge + 0.08D + 0.06D, projDodge, 0.001D);

        // Sangue Desperto (+12% ninMult por 6s)
        data.triggerAwakenedBlood(100L, 120L, 1800L);
        assertTrue(data.isAwakenedBloodActive(219L));
        assertFalse(data.isAwakenedBloodActive(220L));
        assertEquals(data.getNinjutsuMultiplier() * 1.12F, data.getEffectiveNinjutsuMultiplier(150L), 0.001F);

        // Chakra do Fogo (-15% custo Katon, +8% dano Katon) & Afinidade (+10% dano Raiton, +10% res Katon/Raiton)
        assertEquals(8.0F, data.getElementalDamageBonusPercent(NinjaElement.KATON), 0.001F);
        assertEquals(10.0F, data.getElementalDamageBonusPercent(NinjaElement.RAITON), 0.001F);
        assertEquals(10.0F, data.getElementalResistancePercent(NinjaElement.KATON), 0.001F);
        assertEquals(10.0F, data.getElementalResistancePercent(NinjaElement.RAITON), 0.001F);

        float fbCost = SkillRegistry.getEffectiveChakraCost(SkillRegistry.get(SkillRegistry.KATON_BOLA_FOGO), data);
        float expectedFbCost = NinjaFormulas.calculateScaledJutsuChakraCost(18.0F * 0.85F, data.getNinjutsuMultiplier(), 1.0D);
        assertEquals(expectedFbCost, fbCost, 0.001F);

        // Troca de clã remove e reembolsa todas as novas exclusivas Uchiha
        data.setChakraMirrorExpireTick(500L);
        int refunded = data.switchClanAndRefundIncompatible(ClanType.SENJU);
        assertTrue(refunded > 0);
        assertFalse(data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN_2));
        assertFalse(data.hasPassive(PassiveRegistry.UCHIHA_SANGUE_DESPERTO));
    }

    @Test
    void hyugaNewSkillsAndPassivesWorkCorrectlyAndAreClanExclusive() {
        String[] hyugaSkills = {
            SkillRegistry.HYUGA_PALMA_SELAMENTO,
            SkillRegistry.HYUGA_64_PALMAS,
            SkillRegistry.HYUGA_KAITEN,
            SkillRegistry.HYUGA_PALMA_VACUO,
            SkillRegistry.HYUGA_VISAO_TOTAL
        };
        for (String id : hyugaSkills) {
            assertNotNull(SkillRegistry.get(id));
            assertEquals(ClanType.HYUGA, SkillRegistry.get(id).getRequiredClan());
        }
        assertEquals(SkillRegistry.HYUGA_BYAKUGAN, SkillRegistry.get(SkillRegistry.HYUGA_PALMA_SELAMENTO).getParentId());
        assertEquals(SkillRegistry.HYUGA_PALMA_SELAMENTO, SkillRegistry.get(SkillRegistry.HYUGA_64_PALMAS).getParentId());
        assertEquals(SkillRegistry.HYUGA_BYAKUGAN, SkillRegistry.get(SkillRegistry.HYUGA_VISAO_TOTAL).getParentId());

        String[] hyugaPassives = {
            PassiveRegistry.HYUGA_PRECISAO_CIRURGICA,
            PassiveRegistry.HYUGA_POSTURA_GENTIL,
            PassiveRegistry.HYUGA_CHAKRA_REFINADO,
            PassiveRegistry.HYUGA_AVANCO_GENTIL,
            PassiveRegistry.HYUGA_MARCA_TENKETSU
        };
        for (String id : hyugaPassives) {
            assertNotNull(PassiveRegistry.get(id));
            assertEquals(ClanType.HYUGA, PassiveRegistry.get(id).getRequiredClan());
        }

        // Fórmulas Hyuga: Palma de Vácuo & Precisão Cirúrgica
        double curved30 = NinjaFormulas.calculateCurvedStatPoints(30);
        assertEquals((5.0F + (float) curved30 * 0.15F) * 1.15F,
            NinjaFormulas.calculateVacuumPalmDamage(30, 1.15D), 0.001F);
        assertEquals(1.08D, NinjaFormulas.calculateSurgicalPrecisionMultiplier(30.0D, 100.0D, true, 40.0D, 8.0D), 0.001D);
        assertEquals(1.00D, NinjaFormulas.calculateSurgicalPrecisionMultiplier(40.0D, 100.0D, true, 40.0D, 8.0D), 0.001D);

        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.HYUGA);
        data.setBaseStat(NinjaStat.TAIJUTSU, 40);
        data.setBaseStat(NinjaStat.ESPIRITO, 40);
        data.setBaseStat(NinjaStat.AGILIDADE, 30);

        float baseMaxCk = data.getMaxChakra();
        float baseRegen = data.getChakraRegenPerSecond();
        assertTrue(data.unlockPassive(PassiveRegistry.HYUGA_CHAKRA_REFINADO));
        assertEquals(baseMaxCk * 1.10F, data.getMaxChakra(), 0.01F);
        assertEquals(baseRegen + 0.8F, data.getChakraRegenPerSecond(), 0.01F);

        // Postura Gentil (+8% esquiva melee apenas com Byakugan ativo)
        assertTrue(data.unlockPassive(PassiveRegistry.HYUGA_POSTURA_GENTIL));
        double noByaMeleeDodge = data.getDodgeChance(false);
        data.setByakuganActive(true);
        assertEquals(noByaMeleeDodge + 0.08D, data.getDodgeChance(false), 0.001D);
        assertEquals(noByaMeleeDodge, data.getDodgeChance(true), 0.001D); // não aplica em projétil

        // Kaiten: 0.8s (16t) imunidade, depois 1.5s (30t) vulnerável
        data.triggerKaiten(100L, 16L, 30L);
        assertTrue(data.isKaitenActive(115L));
        assertFalse(data.isKaitenVulnerable(115L));
        assertFalse(data.isKaitenActive(116L));
        assertTrue(data.isKaitenVulnerable(116L));
        assertTrue(data.isKaitenVulnerable(145L));
        assertFalse(data.isKaitenVulnerable(146L));

        // 64 Palmas e Avanço Gentil
        data.startPalmas64(200L, 40L, 3, 211L, java.util.UUID.randomUUID());
        assertTrue(data.isPalmas64Active(239L));
        assertFalse(data.isPalmas64Active(240L));
        assertEquals(3, data.getPalmas64RemainingHits());
        data.consumePalmas64Hit(222L);
        assertEquals(2, data.getPalmas64RemainingHits());

        assertTrue(data.canTriggerGentleStep(500L));
        data.triggerGentleStep(500L, 40L, 120L);
        assertTrue(data.isGentleStepActive(539L));
        assertFalse(data.isGentleStepActive(540L));
        assertFalse(data.canTriggerGentleStep(619L));
        assertTrue(data.canTriggerGentleStep(620L));
    }

    @Test
    void uzumakiNewSkillsAndPassivesWorkCorrectlyAndAreClanExclusive() {
        String[] uzumakiSkills = {
            SkillRegistry.UZUMAKI_SELO_CONTENCAO,
            SkillRegistry.UZUMAKI_ANCORAGEM,
            SkillRegistry.UZUMAKI_SELO_ABSORCAO,
            SkillRegistry.UZUMAKI_RASENGAN_GIGANTE,
            SkillRegistry.UZUMAKI_FOLEGO
        };
        for (String id : uzumakiSkills) {
            assertNotNull(SkillRegistry.get(id));
            assertEquals(ClanType.UZUMAKI, SkillRegistry.get(id).getRequiredClan());
        }
        assertEquals(SkillRegistry.UZUMAKI_CORRENTES, SkillRegistry.get(SkillRegistry.UZUMAKI_ANCORAGEM).getParentId());
        assertEquals(180, SkillRegistry.get(SkillRegistry.UZUMAKI_SELO_CONTENCAO).getTpCost());
        assertEquals(200, SkillRegistry.get(SkillRegistry.UZUMAKI_ANCORAGEM).getTpCost());
        assertEquals(150, SkillRegistry.get(SkillRegistry.UZUMAKI_SELO_ABSORCAO).getTpCost());
        assertEquals(420, SkillRegistry.get(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE).getTpCost());
        assertEquals(200, SkillRegistry.get(SkillRegistry.UZUMAKI_FOLEGO).getTpCost());

        String[] uzumakiPassives = {
            PassiveRegistry.UZUMAKI_CHAKRA_DENSO,
            PassiveRegistry.UZUMAKI_SELOS_APRIMORADOS,
            PassiveRegistry.UZUMAKI_VONTADE_INABALAVEL,
            PassiveRegistry.UZUMAKI_LONGA_JORNADA,
            PassiveRegistry.UZUMAKI_MESTRE_SELOS
        };
        for (String id : uzumakiPassives) {
            assertNotNull(PassiveRegistry.get(id));
            assertEquals(ClanType.UZUMAKI, PassiveRegistry.get(id).getRequiredClan());
        }

        // Fórmulas Uzumaki: Selos Aprimorados, Mestre dos Selos, Longa Jornada
        assertEquals(96, NinjaFormulas.calculateExtendedControlDurationTicks(80, true, 20.0F));
        assertEquals(0.85F, NinjaFormulas.calculateControlCooldownMultiplier(true, 15.0F), 0.001F);
        assertEquals(0.0F, NinjaFormulas.calculateLongaJornadaDamageReductionPercent(200L, true, 10.0D, 5.0D, 1.0D, 6.0D), 0.001F);
        assertEquals(1.0F, NinjaFormulas.calculateLongaJornadaDamageReductionPercent(300L, true, 10.0D, 5.0D, 1.0D, 6.0D), 0.001F);
        assertEquals(3.0F, NinjaFormulas.calculateLongaJornadaDamageReductionPercent(500L, true, 10.0D, 5.0D, 1.0D, 6.0D), 0.001F);
        assertEquals(6.0F, NinjaFormulas.calculateLongaJornadaDamageReductionPercent(1000L, true, 10.0D, 5.0D, 1.0D, 6.0D), 0.001F);

        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.UZUMAKI);
        data.setBaseStat(NinjaStat.ESPIRITO, 70);
        data.setBaseStat(NinjaStat.VITALIDADE, 50);
        data.setBaseStat(NinjaStat.NINJUTSU, 60);

        float baseMaxCk = data.getMaxChakra();
        float baseRegen = data.getChakraRegenPerSecond();
        assertTrue(data.unlockPassive(PassiveRegistry.UZUMAKI_CHAKRA_DENSO));
        assertEquals(baseMaxCk * 1.10F, data.getMaxChakra(), 0.01F);
        assertEquals(baseRegen * 1.20F, data.getChakraRegenPerSecond(), 0.01F);

        assertTrue(data.unlockPassive(PassiveRegistry.UZUMAKI_VONTADE_INABALAVEL));
        assertEquals(4.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);

        assertTrue(data.unlockPassive(PassiveRegistry.UZUMAKI_MESTRE_SELOS));
        assertTrue(SkillRegistry.isControlSkill(SkillRegistry.UZUMAKI_SELO_CONTENCAO));
        assertFalse(SkillRegistry.isControlSkill(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE));
        assertEquals(data.getCooldownMultiplier() * 0.85F, data.getEffectiveCooldownMultiplierForSkill(SkillRegistry.UZUMAKI_SELO_CONTENCAO), 0.001F);
        assertEquals(data.getCooldownMultiplier(), data.getEffectiveCooldownMultiplierForSkill(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE), 0.001F);

        assertTrue(data.unlockPassive(PassiveRegistry.UZUMAKI_LONGA_JORNADA));
        for (long t = 1000L; t <= 1300L; t += 100L) {
            data.markInCombat(t, 200L);
        }
        // 300 ticks = 15s em combate contínuo (10s + 5s -> +1%)
        assertEquals(1.0F, data.getLongaJornadaDamageReductionPercent(1300L), 0.001F);
        for (long t = 1400L; t <= 1800L; t += 100L) {
            data.markInCombat(t, 200L);
        }
        // 800 ticks = 40s em combate contínuo -> cap 6%
        assertEquals(6.0F, data.getLongaJornadaDamageReductionPercent(1800L), 0.001F);
        assertEquals(0.0F, data.getLongaJornadaDamageReductionPercent(2100L), 0.001F); // expirou combate (>10s)

        // Rasengan Gigante e Fôlego Uzumaki states + BuildSimulator
        data.setGiantRasenganExpireTick(520L);
        assertTrue(data.isGiantRasenganReady(519L));
        assertFalse(data.isGiantRasenganReady(520L));
        data.startUzumakiBreath(100L, 80L);
        assertTrue(data.isUzumakiBreathActive(179L));
        assertFalse(data.isUzumakiBreathActive(180L));

        BuildSimulator.BuildReport sim = BuildSimulator.simulate(
            30, 0, 0, 50, 60, ClanType.UZUMAKI,
            java.util.Collections.singleton(PassiveRegistry.UZUMAKI_CHAKRA_DENSO),
            false, 2, 2, 1
        );
        assertTrue(sim.jutsus.stream().anyMatch(j -> SkillRegistry.UZUMAKI_RASENGAN_GIGANTE.equals(j.id)));
    }

    @Test
    void dojutsusUseDedicatedToggleAndPersistActiveStateInNbt() {
        assertTrue(SkillRegistry.get(SkillRegistry.UCHIHA_SHARINGAN).isDojutsuToggle());
        assertFalse(SkillRegistry.get(SkillRegistry.UCHIHA_SHARINGAN).isSelectable());
        assertTrue(SkillRegistry.get(SkillRegistry.HYUGA_BYAKUGAN).isDojutsuToggle());
        assertFalse(SkillRegistry.get(SkillRegistry.HYUGA_BYAKUGAN).isSelectable());

        NinjaData uchiha = createTestData(2, 2, 1, 75.0F);
        uchiha.setClan(ClanType.UCHIHA);
        assertTrue(uchiha.unlockSkill(SkillRegistry.UCHIHA_SHARINGAN));
        uchiha.setSelectedSkillId(SkillRegistry.UCHIHA_SHARINGAN);
        assertEquals("", uchiha.getSelectedSkillId());
        uchiha.setSharinganActive(true);

        CompoundNBT saved = uchiha.serializeNBT();
        NinjaData loaded = createTestData(2, 2, 1, 75.0F);
        loaded.deserializeNBT(saved);
        assertTrue(loaded.isSharinganActive());
        assertEquals(0L, loaded.getSharinganExpireTick());

        // Se outro clã tentar carregar o flag sem possuir o clã/skill, não ativa
        NinjaData hyuga = createTestData(2, 2, 1, 75.0F);
        hyuga.setClan(ClanType.HYUGA);
        assertTrue(hyuga.unlockSkill(SkillRegistry.HYUGA_BYAKUGAN));
        hyuga.setByakuganActive(true);
        CompoundNBT hyugaNbt = hyuga.serializeNBT();
        NinjaData hyugaLoaded = createTestData(2, 2, 1, 75.0F);
        hyugaLoaded.deserializeNBT(hyugaNbt);
        assertTrue(hyugaLoaded.isByakuganActive());
    }

    @Test
    void senjuNewSkillsPassivesAndBalanceCapsWorkCorrectly() {
        String[] senjuSkills = {
            SkillRegistry.SENJU_MOKUTON_RAIZES,
            SkillRegistry.SENJU_MOKUTON_ESCUDO,
            SkillRegistry.SENJU_MOKUTON_LANCA,
            SkillRegistry.SENJU_MOKUTON_FLORESTA,
            SkillRegistry.SENJU_MODO_ASHURA
        };
        for (String id : senjuSkills) {
            assertNotNull(SkillRegistry.get(id));
            assertEquals(ClanType.SENJU, SkillRegistry.get(id).getRequiredClan());
        }
        assertEquals(SkillRegistry.SENJU_VITALIDADE_FLORESTA, SkillRegistry.get(SkillRegistry.SENJU_MODO_ASHURA).getParentId());
        assertEquals(220, SkillRegistry.get(SkillRegistry.SENJU_MOKUTON_RAIZES).getTpCost());
        assertEquals(190, SkillRegistry.get(SkillRegistry.SENJU_MOKUTON_ESCUDO).getTpCost());
        assertEquals(130, SkillRegistry.get(SkillRegistry.SENJU_MOKUTON_LANCA).getTpCost());
        assertEquals(360, SkillRegistry.get(SkillRegistry.SENJU_MOKUTON_FLORESTA).getTpCost());
        assertEquals(420, SkillRegistry.get(SkillRegistry.SENJU_MODO_ASHURA).getTpCost());

        String[] senjuPassives = {
            PassiveRegistry.SENJU_FIBRA_MADEIRA,
            PassiveRegistry.SENJU_SEIVA_VITAL,
            PassiveRegistry.SENJU_RAIZES_PROFUNDAS,
            PassiveRegistry.SENJU_HARMONIA_NATURAL,
            PassiveRegistry.SENJU_MENTE_SERENA
        };
        for (String id : senjuPassives) {
            assertNotNull(PassiveRegistry.get(id));
            assertEquals(ClanType.SENJU, PassiveRegistry.get(id).getRequiredClan());
        }

        // Teto 50% somado para redução de debuffs (Mente Calma 25% + Mente Serena 20% = 45%; valores maiores travam em 50%)
        assertEquals(45.0F, NinjaFormulas.calculateCombinedDebuffReductionPercent(true, 25.0F, true, 20.0F, 50.0F), 0.001F);
        assertEquals(50.0F, NinjaFormulas.calculateCombinedDebuffReductionPercent(true, 35.0F, true, 30.0F, 50.0F), 0.001F);
        assertEquals(50, NinjaFormulas.calculateCombinedReducedDebuffDurationTicks(100, 65.0F, 50.0F));
        assertEquals(125, NinjaFormulas.calculateExtendedPositiveDurationTicks(100, true, 25.0F));

        // Tetos Senju: Escudo de Madeira, Seiva Vital, Raízes Profundas e redução condicional de dano (40%)
        assertEquals(30.0F, NinjaFormulas.calculateWoodShieldCapacity(200.0F, 15.0F, 45.0F), 0.001F);
        assertEquals(45.0F, NinjaFormulas.calculateWoodShieldCapacity(600.0F, 15.0F, 45.0F), 0.001F); // teto 45 HP
        assertEquals(12.0F, NinjaFormulas.calculateBoostedHealAmount(10.0F, true, 20.0F, 8.0F), 0.001F);
        assertEquals(108.0F, NinjaFormulas.calculateBoostedHealAmount(100.0F, true, 20.0F, 8.0F), 0.001F); // teto +8 HP
        assertEquals(5.75D, NinjaFormulas.calculateExpandedAreaRadius(5.0D, true, 15.0D, 1.5D), 0.001D);
        assertEquals(13.5D, NinjaFormulas.calculateExpandedAreaRadius(12.0D, true, 15.0D, 1.5D), 0.001D); // teto +1.5 blocos
        assertEquals(15.0F, NinjaFormulas.calculateWoodLanceDamage(2.0F), 0.001F);
        // Buffs somados (20%, 10%, 9%, 10%, 6% -> multiplicativo seria 0.5535 -> limitado ao teto 40% => 0.60x)
        assertEquals(60.0F, NinjaFormulas.applyCappedConditionalDamageReductionWithCap(100.0F, 40.0F, 20.0F, 10.0F, 9.0F, 10.0F, 6.0F), 0.001F);

        NinjaData data = createTestData(2, 2, 1, 75.0F);
        data.setClan(ClanType.SENJU);
        data.setBaseStat(NinjaStat.VITALIDADE, 70);
        data.setBaseStat(NinjaStat.NINJUTSU, 50);
        data.setBaseStat(NinjaStat.ESPIRITO, 30);

        assertTrue(data.unlockPassive(PassiveRegistry.SENJU_FIBRA_MADEIRA));
        assertEquals(6.0F, data.getElementalResistancePercent(NinjaElement.FISICO), 0.001F);

        // Escudo de Madeira, Floresta, Modo Ashura e Harmonia Natural fora de combate
        data.activateMokutonShield(40.0F, 300L);
        assertEquals(40.0F, data.getMokutonShieldRemaining(200L), 0.001F);
        assertEquals(25.0F, data.consumeMokutonShield(25.0F, 210L), 0.001F);
        assertEquals(15.0F, data.getMokutonShieldRemaining(210L), 0.001F);
        assertEquals(0.0F, data.getMokutonShieldRemaining(300L), 0.001F);

        data.startWoodForest(10.0D, 64.0D, -5.0D, 5.75D, 500L);
        assertTrue(data.isWoodForestActive(499L));
        assertFalse(data.isWoodForestActive(500L));

        assertTrue(data.isOutOfCombatFor(1000L, 100L));
        data.markInCombat(1000L, 200L);
        assertFalse(data.isOutOfCombatFor(1099L, 100L));
        assertTrue(data.isOutOfCombatFor(1100L, 100L));

        BuildSimulator.BuildReport sim = BuildSimulator.simulate(
            70, 0, 0, 30, 50, ClanType.SENJU,
            java.util.Collections.singleton(PassiveRegistry.SENJU_SEIVA_VITAL),
            false, 2, 2, 1
        );
        assertTrue(sim.jutsus.stream().anyMatch(j -> SkillRegistry.SENJU_MOKUTON_LANCA.equals(j.id)));
    }

    @Test
    void foodHealingAndNaturalRegenScaleCleanlyWithRpgMaxHealth() {
        // Bife (nutrição 8) em personagem com 500 HP e 0.5%/ponto => 4% de 500 = 20 HP
        assertEquals(20.0F, NinjaFormulas.calculateFoodEatHeal(500.0F, 8, 0.50F), 0.001F);
        // Pão (nutrição 5) em personagem inicial 20 HP => piso mínimo 0.25*5 = 1.25 HP (percentual seria 0.5 HP)
        assertEquals(1.25F, NinjaFormulas.calculateFoodEatHeal(20.0F, 5, 0.50F), 0.001F);
        assertEquals(0.0F, NinjaFormulas.calculateFoodEatHeal(500.0F, 0, 0.50F), 0.001F);

        // Regeneração natural da fome: 20 HP mantém 1.0 HP vanilla; 500 HP com fator 0.15 => 3.75 HP por pulso
        assertEquals(1.0F, NinjaFormulas.calculateScaledFoodNaturalRegen(1.0F, 20.0F, 0.15F), 0.001F);
        assertEquals(3.75F, NinjaFormulas.calculateScaledFoodNaturalRegen(1.0F, 500.0F, 0.15F), 0.001F);
        assertEquals(1.0F, NinjaFormulas.calculateScaledFoodNaturalRegen(1.0F, 500.0F, 0.0F), 0.001F);
    }
}
