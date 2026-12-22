package com.auromoria.naruto.core;

import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.nbt.CompoundNBT;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaminaSystemTest {

    private static NinjaData createTestData(final float customBaseMax) {
        return new NinjaData() {
            @Override
            protected float getBaseMaxStamina() {
                return customBaseMax;
            }
        };
    }

    @Test
    void startsFullAndInitializesRespectingConfiguredMax() {
        NinjaData data = createTestData(150.0F);
        assertFalse(data.isStaminaExhausted());
        data.ensureStaminaInitialized();
        assertEquals(150.0F, data.getMaxStamina(), 0.001F);
        assertEquals(150.0F, data.getCurrentStamina(), 0.001F);
        assertFalse(data.isStaminaExhausted());
    }

    @Test
    void sprintJumpAndMeleeCostsMatchApprovedDefaults() {
        NinjaData data = createTestData(NinjaFormulas.DEFAULT_BASE_MAX_STAMINA);
        data.ensureStaminaInitialized();

        // 1 segundo (20 ticks) de corrida a 4.0/s
        float perTick = NinjaFormulas.DEFAULT_STAMINA_SPRINT_COST_PER_SEC / 20.0F;
        for (int t = 1; t <= 20; t++) {
            data.consumeStamina(perTick, t);
        }
        assertEquals(96.0F, data.getCurrentStamina(), 0.01F);

        // Pulo único (2.5) e bloqueio de duplicata no mesmo tick
        assertTrue(data.tryConsumeJumpStamina(21L, NinjaFormulas.DEFAULT_STAMINA_JUMP_COST));
        assertFalse(data.tryConsumeJumpStamina(21L, NinjaFormulas.DEFAULT_STAMINA_JUMP_COST));
        assertEquals(93.5F, data.getCurrentStamina(), 0.01F);

        // Ataque físico direto (4.5) + cooldown anti-spam (10 ticks)
        assertTrue(data.canConsumeMeleeStamina(30L, NinjaFormulas.DEFAULT_STAMINA_MELEE_COOLDOWN_TICKS));
        data.recordMeleeStaminaUse(30L);
        data.consumeStamina(NinjaFormulas.DEFAULT_STAMINA_MELEE_COST, 30L);
        assertEquals(89.0F, data.getCurrentStamina(), 0.01F);

        assertFalse(data.canConsumeMeleeStamina(35L, NinjaFormulas.DEFAULT_STAMINA_MELEE_COOLDOWN_TICKS));
        assertTrue(data.canConsumeMeleeStamina(40L, NinjaFormulas.DEFAULT_STAMINA_MELEE_COOLDOWN_TICKS));
    }

    @Test
    void exhaustionTriggersAtZeroAndOnlyClearsAtThreshold() {
        NinjaData data = createTestData(100.0F);
        data.ensureStaminaInitialized();

        // Ficar baixo sem zerar (ex.: 10 pontos) não ativa exaustão
        data.setCurrentStamina(10.0F);
        assertFalse(data.isStaminaExhausted());

        // Zerar ativa exaustão
        data.consumeStamina(15.0F, 100L);
        assertEquals(0.0F, data.getCurrentStamina(), 0.001F);
        assertTrue(data.isStaminaExhausted());

        // Ainda é possível continuar esforçando no 0 e renovar o atraso de regeneração
        data.consumeStamina(4.5F, 110L);
        assertEquals(0.0F, data.getCurrentStamina(), 0.001F);
        assertEquals(110L, data.getLastStaminaUseTick());
        assertTrue(data.isStaminaExhausted());

        // Recuperar até 14.9 mantém exausto; atingir 15.0 encerra a exaustão
        data.setCurrentStamina(14.9F);
        assertTrue(data.isStaminaExhausted());

        data.setCurrentStamina(15.0F);
        assertFalse(data.isStaminaExhausted());
    }

    @Test
    void regenDelayAndRateAreIndependentFromChakra() {
        NinjaData data = createTestData(100.0F);
        data.ensureStaminaInitialized();
        data.setChargingChakra(true);
        data.recordJutsuCast(100L);
        data.consumeStamina(50.0F, 100L);

        // 1.5s = 30 ticks de atraso
        assertFalse(data.canRegenerateStamina(129L));
        assertTrue(data.canRegenerateStamina(130L));

        // 2 segundos (40 ticks) regenerando a 9.0/s => +18.0
        float regenPerTick = data.getStaminaRegenPerSecond() / 20.0F;
        for (int t = 130; t < 170; t++) {
            data.addStamina(regenPerTick);
        }
        assertEquals(68.0F, data.getCurrentStamina(), 0.02F);
    }

    @Test
    void nbtBackwardsCompatibilityAndKeepProgressCopyWorkCorrectly() {
        NinjaData oldSaveData = new NinjaData();
        oldSaveData.setClan(ClanType.UCHIHA);
        oldSaveData.setHasChosenClan(true);
        oldSaveData.setTpPoints(250);
        oldSaveData.setBaseStat(NinjaStat.TAIJUTSU, 12);
        oldSaveData.unlockSkill(SkillRegistry.KATON_BOLA_FOGO);
        oldSaveData.unlockPassive(PassiveRegistry.FORCA_EXPLOSIVA);

        CompoundNBT legacyNbt = oldSaveData.serializeNBT();
        legacyNbt.remove("CurrentStamina");
        legacyNbt.remove("StaminaExhausted");
        legacyNbt.remove("StaminaInitialized");

        NinjaData migrated = createTestData(120.0F);
        migrated.deserializeNBT(legacyNbt);
        migrated.ensureStaminaInitialized();
        assertEquals(120.0F, migrated.getCurrentStamina(), 0.001F);
        assertFalse(migrated.isStaminaExhausted());

        // Simula morte com keepProgress=true: copia tudo sem apagar stats/TP/clã e refaz refill da stamina
        migrated.consumeStamina(120.0F, 50L);
        assertTrue(migrated.isStaminaExhausted());

        NinjaData clone = createTestData(120.0F);
        clone.copyFrom(migrated);
        clone.refillStamina();

        assertEquals(ClanType.UCHIHA, clone.getClan());
        assertEquals(250, clone.getTpPoints());
        assertEquals(12, clone.getBaseStat(NinjaStat.TAIJUTSU));
        assertTrue(clone.hasSkill(SkillRegistry.KATON_BOLA_FOGO));
        assertTrue(clone.hasPassive(PassiveRegistry.FORCA_EXPLOSIVA));
        assertEquals(120.0F, clone.getCurrentStamina(), 0.001F);
        assertFalse(clone.isStaminaExhausted());
    }

    @Test
    void zeroStaminaImposesNoSpeedOrPhysicalDamagePenalty() {
        NinjaData full = new NinjaData();
        full.setBaseStat(NinjaStat.TAIJUTSU, 30);
        full.setBaseStat(NinjaStat.AGILIDADE, 30);
        full.ensureStaminaInitialized();

        NinjaData exhausted = new NinjaData();
        exhausted.setBaseStat(NinjaStat.TAIJUTSU, 30);
        exhausted.setBaseStat(NinjaStat.AGILIDADE, 30);
        exhausted.consumeStamina(200.0F, 10L);
        assertEquals(0.0F, exhausted.getCurrentStamina(), 0.001F);
        assertTrue(exhausted.isStaminaExhausted());

        assertEquals(
            NinjaStatApplier.getAttackDamageBonus(full.getCurvedStat(NinjaStat.TAIJUTSU)),
            NinjaStatApplier.getAttackDamageBonus(exhausted.getCurvedStat(NinjaStat.TAIJUTSU)),
            0.0001D
        );
        assertEquals(full.getMeleeDamageMultiplier(), exhausted.getMeleeDamageMultiplier(), 0.0001D);
        assertEquals(
            NinjaStatApplier.getMoveSpeedBonus(
                full.getStatWithItemBonus(NinjaStat.AGILIDADE),
                false, false, false
            ),
            NinjaStatApplier.getMoveSpeedBonus(
                exhausted.getStatWithItemBonus(NinjaStat.AGILIDADE),
                false, false, false
            ),
            0.0001D
        );
    }

    @Test
    void transientItemMaxStaminaHookIsNotPersistedInNbt() {
        NinjaData data = new NinjaData();
        data.ensureStaminaInitialized();
        data.setItemMaxStaminaBonus(40.0F);
        assertEquals(140.0F, data.getMaxStamina(), 0.001F);
        data.setCurrentStamina(135.0F);

        CompoundNBT nbt = data.serializeNBT();
        NinjaData loaded = new NinjaData();
        loaded.deserializeNBT(nbt);
        assertEquals(0.0F, loaded.getItemMaxStaminaBonus(), 0.001F);
        assertEquals(100.0F, loaded.getMaxStamina(), 0.001F);
        assertEquals(100.0F, loaded.getCurrentStamina(), 0.001F);
    }

    @Test
    void rejectsNonDirectAndModAbilityDamageSources() {
        // Ataque corpo a corpo direto válido do jogador
        assertTrue(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "player", true, true, false,
            false, false, false, false, false, false, false, false
        ));

        // Rejeita Leaf Hurricane (escopo de skill do mod), jutsus, projéteis, magia, espinhos e efeitos secundários
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "player", true, true, false,
            false, false, false, false, false, false, false, true
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "auromoria_palmas_64", true, true, false,
            true, false, false, false, false, false, false, false
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "indirectMagic", true, true, false,
            true, true, true, false, false, false, false, false
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "thorns", true, true, false,
            false, false, true, false, false, false, true, false
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "onFire", false, false, false,
            false, false, false, false, true, false, false, false
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "player", true, false, false,
            false, false, false, false, false, false, false, false
        ));
        assertFalse(NinjaFormulas.isDirectPhysicalPlayerAttack(
            "player", true, true, true,
            false, false, false, false, false, false, false, false
        ));
    }
}
