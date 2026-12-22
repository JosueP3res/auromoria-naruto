package com.auromoria.naruto.tools;

import com.auromoria.naruto.core.BuildSimulator;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillRegistry;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfileExporterTest {

    @Test
    void profilesJsonLoadsAndExportsExpectedGrid() throws Exception {
        Path profilesPath = Paths.get("balanceamento/profiles.json");
        assertTrue(Files.exists(profilesPath), "balanceamento/profiles.json deve existir");

        ProfileExporter.ProfilesConfig cfg = ProfileExporter.readProfilesConfig(profilesPath);
        assertEquals(0, cfg.pointsMin);
        assertEquals(400, cfg.pointsMax);
        assertEquals(5, cfg.pointsStep);
        assertEquals(5, cfg.clans.size());
        assertEquals(10, cfg.profiles.size()); // 7 ativos + 3 em branco editáveis

        List<ProfileExporter.ExportRow> rows = ProfileExporter.exportAll(cfg);
        // 7 perfis ativos * 5 clas * 2 modos (none, auto) * 81 faixas (0..400 passo 5) = 5670 linhas
        assertEquals(7 * 5 * 2 * 81, rows.size());

        Path tempCsv = Paths.get("build/tmp/test_profiles_export.csv");
        ProfileExporter.writeCsv(rows, tempCsv);
        assertTrue(Files.exists(tempCsv));
        assertTrue(Files.size(tempCsv) > 100_000L);
    }

    @Test
    void itemStatBonusesAffectEffectsNotRequirementsOrTpCost() {
        ProfileExporter.ProfileSpec hibrido = new ProfileExporter.ProfileSpec();
        hibrido.id = "hibrido";
        hibrido.vit = 25;
        hibrido.tai = 25;
        hibrido.agi = 15;
        hibrido.esp = 15;
        hibrido.nin = 20;

        ProfileExporter.PassiveBudgetSpec budget = new ProfileExporter.PassiveBudgetSpec();
        budget.mode = "scaled_with_progression";
        budget.statsTpShare = 0.60D;
        budget.passiveTpShare = 0.20D;

        ProfileExporter.EquipmentSpec naked = new ProfileExporter.EquipmentSpec();
        ProfileExporter.EquipmentSpec withGear = new ProfileExporter.EquipmentSpec();
        withGear.id = "katana_teste";
        withGear.damage = 1000;
        withGear.defense = 250;
        withGear.taijutsuBonus = 200;
        withGear.vitalidadeBonus = 100;
        withGear.espiritoBonus = 50;

        ProfileExporter.ExportRow baseRow = ProfileExporter.evaluateSingle(40, hibrido, ClanType.SEM_CLA, "auto", budget, naked);
        ProfileExporter.ExportRow gearRow = ProfileExporter.evaluateSingle(40, hibrido, ClanType.SEM_CLA, "auto", budget, withGear);

        // Requisitos, TP e passivas/skills desbloqueadas permanecem idênticos (bônus de item NÃO libera requisito nem altera TP)
        assertEquals(baseRow.tpEmStats, gearRow.tpEmStats);
        assertEquals(baseRow.tpEmPassivas, gearRow.tpEmPassivas);
        assertEquals(baseRow.tpEmSkills, gearRow.tpEmSkills);
        assertEquals(baseRow.passivasAtivas, gearRow.passivasAtivas);
        assertEquals(baseRow.skillsDesbloqueadas, gearRow.skillsDesbloqueadas);

        // Pontos brutos idênticos, pontos de efeito aumentam
        assertEquals(baseRow.taiBruto, gearRow.taiBruto);
        assertEquals(baseRow.taiBruto + 200, gearRow.taiEfeito);

        // Efeitos reais (vida, defesa_X, soco, chakra, DPS) sobem pela curva; item_dano permanece plano separado
        assertTrue(gearRow.vida > baseRow.vida);
        assertTrue(gearRow.soco > baseRow.soco);
        assertTrue(gearRow.chakraMaximo > baseRow.chakraMaximo);
        assertTrue(gearRow.dpsSust20s > baseRow.dpsSust20s);
        assertEquals(1000, gearRow.itemDano);
        assertEquals(250, gearRow.itemDefesa);
    }

    @Test
    void dpsBurstIsAtLeastSustainedAndRespectsIframeAndAutoPassiveOrder() {
        ProfileExporter.ProfileSpec ninPuro = new ProfileExporter.ProfileSpec();
        ninPuro.id = "nin_puro";
        ninPuro.nin = 100;

        ProfileExporter.PassiveBudgetSpec budget = new ProfileExporter.PassiveBudgetSpec();
        budget.mode = "scaled_with_progression";
        budget.statsTpShare = 0.60D;
        budget.passiveTpShare = 0.20D;

        ProfileExporter.ExportRow r100 = ProfileExporter.evaluateSingle(100, ninPuro, ClanType.UCHIHA, "auto", budget, new ProfileExporter.EquipmentSpec());
        assertTrue(r100.dpsRajada5s >= r100.dpsSust20s, "Rajada 5s deve ser >= Sust 20s");
        assertTrue(r100.dpsSust20s >= r100.dpsSust60s, "Sust 20s deve ser >= Sust 60s");
        assertTrue(r100.tpEmPassivas > 0);
        assertTrue(r100.passivasAtivas.contains(PassiveRegistry.MOLDAGEM_BASICA));
        assertTrue(r100.skillsDesbloqueadas.contains(SkillRegistry.KATON_BOLA_FOGO));

        // Compara Híbrido 50 pts (none) com BuildSimulator usando os mesmos pontos efetivos
        ProfileExporter.ProfileSpec hibrido = new ProfileExporter.ProfileSpec();
        hibrido.id = "hibrido";
        hibrido.vit = 25;
        hibrido.tai = 25;
        hibrido.agi = 15;
        hibrido.esp = 15;
        hibrido.nin = 20;

        ProfileExporter.ExportRow h50 = ProfileExporter.evaluateSingle(50, hibrido, ClanType.SEM_CLA, "none", budget, new ProfileExporter.EquipmentSpec());
        // Em 50 pts Sem Clã: pool livre = 4 + round(50*0.04) = 6 -> vit=15, tai=14, agi=8, esp=8, nin=11
        assertEquals(50, h50.pontos);
        assertEquals(15, h50.vitBruto);
        assertEquals(14, h50.taiBruto);
        assertEquals(11, h50.ninBruto);
        assertTrue(h50.jutsuDanos.get("dano_bola_fogo") > 0.0F);
        assertTrue(h50.dpsRajada5s > h50.soco * 2.0D - 0.1D);

        BuildSimulator.BuildReport refBase = BuildSimulator.simulate(13, 13, 7, 7, 10, ClanType.SEM_CLA, Collections.emptySet(), false, 2, 2, 1);
        assertTrue(refBase.maxHealth > 100.0D);

        BuildSimulator.BuildReport refWithFree = BuildSimulator.simulate(13, 13, 7, 7, 10, ClanType.SEM_CLA, Collections.emptySet(), false, 2, 2, 1, true);
        assertEquals(h50.vitBruto, refWithFree.effVit);
        assertEquals(h50.taiBruto, refWithFree.effTai);
        assertEquals(h50.agiBruto, refWithFree.effAgi);
        assertEquals(h50.espBruto, refWithFree.effEsp);
        assertEquals(h50.ninBruto, refWithFree.effNin);
        assertTrue(refWithFree.maxHealth > refBase.maxHealth);
        assertEquals(h50.vida, refWithFree.maxHealth, 0.2D);
        assertEquals(h50.soco, refWithFree.meleeHitFist, 0.01D);
    }
}
