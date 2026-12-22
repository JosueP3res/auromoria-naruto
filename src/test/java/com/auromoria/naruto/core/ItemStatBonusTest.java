package com.auromoria.naruto.core;

import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.nbt.CompoundNBT;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ItemStatBonusTest {

    private static NinjaData createConfigurableData(int capPercent, int capMin) {
        return new NinjaData() {
            @Override protected int getStatUpgradeCostBase() { return 2; }
            @Override protected int getStatUpgradeCostInterval() { return 2; }
            @Override protected int getStatUpgradeCostIncrease() { return 1; }
            @Override protected float getMaxElementalResistanceCap() { return 75.0F; }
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
            @Override protected int getItemStatBonusCapPercent() { return capPercent; }
            @Override protected int getItemStatBonusCapMin() { return capMin; }
        };
    }

    @Test
    void transientItemStatBonusIsNotSavedInNbtAndDoesNotAffectTotalUpadoOrRequirements() {
        NinjaData data = createConfigurableData(0, 20);
        data.setBaseStat(NinjaStat.TAIJUTSU, 10);
        data.setBaseStat(NinjaStat.VITALIDADE, 20);
        data.setBaseStat(NinjaStat.ESPIRITO, 15);
        data.setTpPoints(500);

        int totalBefore = data.getTotalAllocatedStats();
        int nextCostBefore = data.getNextStatUpgradeCost();
        double healthBefore = NinjaStatApplier.getHealthBonus(data);
        float maxChakraBefore = data.getMaxChakra();

        // Aplica bônus transientes em todos os status
        data.setItemStatBonus(NinjaStat.TAIJUTSU, 50);
        data.setItemStatBonus(NinjaStat.VITALIDADE, 40);
        data.setItemStatBonus(NinjaStat.ESPIRITO, 30);
        data.setItemStatBonus(NinjaStat.AGILIDADE, 60);
        data.setItemStatBonus(NinjaStat.NINJUTSU, 45);

        // Não afeta totalUpado nem custo de TP
        assertEquals(totalBefore, data.getTotalAllocatedStats());
        assertEquals(nextCostBefore, data.getNextStatUpgradeCost());
        // Pontos para requisitos continuam sendo os pontos brutos (base + clã/livre)
        assertEquals(10, data.getEffectiveStat(NinjaStat.TAIJUTSU));
        assertEquals(60, data.getStatWithItemBonus(NinjaStat.TAIJUTSU));

        // Passiva que exige TAI 20 NÃO pode ser liberada com TAI base 10 + item 50
        assertFalse(PassiveRegistry.get(PassiveRegistry.FORCA_EXPLOSIVA).meetsStatRequirements(data));
        assertFalse(data.purchasePassive(PassiveRegistry.FORCA_EXPLOSIVA));

        // Efeitos reais sobem com a curva de retorno decrescente
        assertTrue(NinjaStatApplier.getHealthBonus(data) > healthBefore);
        assertTrue(data.getMaxChakra() > maxChakraBefore);
        assertTrue(data.getDodgeChance() > 0.0D);
        assertTrue(data.getCooldownReduction() > 0.0D);
        assertTrue(data.getNinjutsuMultiplier() > 1.0F);

        // Termo de vida por ponto gasto (totalAllocated) não muda mesmo com VIT de item:
        double expectedHpMod = NinjaFormulas.calculateHealthAttributeModifier(
            totalBefore,
            NinjaFormulas.calculateCurvedStatPoints(20 + 40, 100.0D, 0.5D),
            NinjaFormulas.DEFAULT_BASE_HEALTH,
            NinjaFormulas.DEFAULT_HP_PER_TOTAL_STAT,
            NinjaFormulas.DEFAULT_HP_PER_VIT,
            false, 0.05D, false, 0.075D, false, 0.04D
        );
        assertEquals(expectedHpMod, NinjaStatApplier.getHealthBonus(data), 0.001D);

        // Não é salvo em NBT
        CompoundNBT saved = data.serializeNBT();
        NinjaData loaded = createConfigurableData(0, 20);
        loaded.deserializeNBT(saved);
        for (NinjaStat stat : NinjaStat.values()) {
            assertEquals(0, loaded.getItemStatBonus(stat));
        }

        // clearItemStatBonuses zera tudo
        data.clearItemStatBonuses();
        for (NinjaStat stat : NinjaStat.values()) {
            assertEquals(0, data.getItemStatBonus(stat));
        }
        assertEquals(healthBefore, NinjaStatApplier.getHealthBonus(data), 0.001D);
        assertEquals(maxChakraBefore, data.getMaxChakra(), 0.001F);
    }

    @Test
    void optionalCapOnlyAppliesWhenPercentGreaterThanZero() {
        // capPercent = 0 -> sem teto mesmo com capMin = 20
        NinjaData uncapped = createConfigurableData(0, 20);
        uncapped.setBaseStat(NinjaStat.TAIJUTSU, 10);
        uncapped.setItemStatBonus(NinjaStat.TAIJUTSU, 525);
        assertEquals(525, uncapped.getEffectiveItemStatBonus(NinjaStat.TAIJUTSU));
        assertEquals(535, uncapped.getStatWithItemBonus(NinjaStat.TAIJUTSU));

        // capPercent = 50, capMin = 20, raw = 10 -> 50% de 10 = 5 < min(20) -> teto = 20
        NinjaData cappedMin = createConfigurableData(50, 20);
        cappedMin.setBaseStat(NinjaStat.TAIJUTSU, 10);
        cappedMin.setItemStatBonus(NinjaStat.TAIJUTSU, 50);
        assertEquals(20, cappedMin.getEffectiveItemStatBonus(NinjaStat.TAIJUTSU));
        assertEquals(30, cappedMin.getStatWithItemBonus(NinjaStat.TAIJUTSU));

        // capPercent = 50, capMin = 20, raw = 100 -> 50% de 100 = 50 > min(20) -> teto = 50
        NinjaData cappedPct = createConfigurableData(50, 20);
        cappedPct.setBaseStat(NinjaStat.TAIJUTSU, 100);
        cappedPct.setItemStatBonus(NinjaStat.TAIJUTSU, 80);
        assertEquals(50, cappedPct.getEffectiveItemStatBonus(NinjaStat.TAIJUTSU));
        assertEquals(150, cappedPct.getStatWithItemBonus(NinjaStat.TAIJUTSU));
    }

    @Test
    void item8PunchDamageWithTaijutsu37AndItemBonus525MatchesCurvedFormula() {
        // Sem clã e sem bônus livre alocado: pontos brutos = 37 TAI
        NinjaData data = createConfigurableData(0, 20);
        data.setBaseStat(NinjaStat.TAIJUTSU, 37);

        double dmgModBefore = NinjaStatApplier.getAttackDamageBonus(data.getCurvedStat(NinjaStat.TAIJUTSU));
        double totalFistBefore = 1.0D + dmgModBefore; // atributo base 1.0 do jogador + modificador do mod

        // Esperado antes: curved(37) = 3700 / 118.5 = 31.2236 -> 1.0 + 31.2236 * 0.13 = 5.0591 mod -> 6.0591 punho total
        assertEquals(5.0591D, dmgModBefore, 0.001D);
        assertEquals(6.0591D, totalFistBefore, 0.001D);

        // Segurando item com taijutsu_bonus = 525 -> 37 + 525 = 562
        data.setItemStatBonus(NinjaStat.TAIJUTSU, 525);
        double dmgModAfter = NinjaStatApplier.getAttackDamageBonus(data.getCurvedStat(NinjaStat.TAIJUTSU));
        double totalFistAfter = 1.0D + dmgModAfter;

        // Esperado depois: curved(562) = 56200 / 381 = 147.5066 -> 1.0 + 147.5066 * 0.13 = 20.1759 mod -> 21.1759 punho total
        assertEquals(20.1759D, dmgModAfter, 0.001D);
        assertEquals(21.1759D, totalFistAfter, 0.001D);
    }

    @Test
    void item9ClanAndFreeBonusCountForRequirementsWhileItemBonusDoesNot() {
        // Bônus de clã conta normalmente no requisito
        NinjaData uchiha = createConfigurableData(0, 20);
        uchiha.setClan(ClanType.UCHIHA); // base bonus +4 distribuído (inclui AGI/NIN/ESP)
        uchiha.setBaseStat(NinjaStat.TAIJUTSU, 18);
        uchiha.setBaseStat(NinjaStat.VITALIDADE, 20);
        uchiha.setBaseStat(NinjaStat.AGILIDADE, 20);
        uchiha.setBaseStat(NinjaStat.ESPIRITO, 20);
        uchiha.setBaseStat(NinjaStat.NINJUTSU, 22);
        // Com total = 100, bônus de clã adiciona pontos extras em AGI/NIN/ESP (ex.: Uchiha tem 40% share em NIN -> +3)
        int ninClanBonus = uchiha.getClanOrFreeStatBonus(NinjaStat.NINJUTSU);
        assertEquals(3, ninClanBonus);
        assertEquals(22 + 3, uchiha.getEffectiveStat(NinjaStat.NINJUTSU));
        // Skill que exige NIN 25 passa com base 22 + bônus de clã 3 (= 25)
        uchiha.setBaseStat(NinjaStat.TAIJUTSU, 0);
        uchiha.setBaseStat(NinjaStat.NINJUTSU, 25); // agora NIN efetivo = 25 + 3 = 28
        assertEquals(28, uchiha.getEffectiveStat(NinjaStat.NINJUTSU));
        assertTrue(SkillRegistry.get(SkillRegistry.KATON_FLOR_FENIX).meetsStatRequirements(uchiha)); // exige NIN 28

        // Bônus livre do Sem Clã conta normalmente no requisito:
        NinjaData semCla = createConfigurableData(0, 20);
        semCla.setClan(ClanType.SEM_CLA);
        semCla.setBaseStat(NinjaStat.TAIJUTSU, 16); // pool = 4 + round(16 * 0.04) = 5
        assertEquals(5, semCla.getUnspentFreeStatBonuses());
        assertFalse(PassiveRegistry.get(PassiveRegistry.FORCA_EXPLOSIVA).meetsStatRequirements(semCla)); // exige TAI 20

        // Alocar +4 livre em TAI -> 16 + 4 = 20 -> requisito atendido
        assertEquals(4, semCla.allocateFreeStatBonus(NinjaStat.TAIJUTSU, 4));
        assertEquals(20, semCla.getEffectiveStat(NinjaStat.TAIJUTSU));
        assertTrue(PassiveRegistry.get(PassiveRegistry.FORCA_EXPLOSIVA).meetsStatRequirements(semCla));

        // Bônus de item não libera requisito nem para outro skill/passiva:
        NinjaData comItem = createConfigurableData(0, 20);
        comItem.setBaseStat(NinjaStat.TAIJUTSU, 10);
        comItem.setItemStatBonus(NinjaStat.TAIJUTSU, 500);
        SkillNode furacao = SkillRegistry.get(SkillRegistry.TAIJUTSU_FURACAO); // exige TAI 16, AGI 10
        comItem.setBaseStat(NinjaStat.AGILIDADE, 10);
        assertFalse(furacao.meetsStatRequirements(comItem));
        comItem.setBaseStat(NinjaStat.TAIJUTSU, 16);
        assertTrue(furacao.meetsStatRequirements(comItem));
    }
}
