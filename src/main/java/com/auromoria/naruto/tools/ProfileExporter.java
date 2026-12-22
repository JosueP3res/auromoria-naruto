package com.auromoria.naruto.tools;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.NinjaData;
import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.core.NinjaFormulas;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.core.passive.PassiveNode;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Exportador determinístico de perfis x clãs x pontos para CSV usando exclusivamente
 * as classes e fórmulas reais do mod (NinjaData, NinjaFormulas, NarutoConfig, Registries, ClanType).
 */
public final class ProfileExporter {
    public static final class ProfileSpec {
        public String id = "";
        public boolean enabled = true;
        public double vit = 0;
        public double tai = 0;
        public double agi = 0;
        public double esp = 0;
        public double nin = 0;
    }

    public static final class EquipmentSpec {
        public String id = "none";
        public int damage = 0;
        public int defense = 0;
        public int vitalidadeBonus = 0;
        public int taijutsuBonus = 0;
        public int agilidadeBonus = 0;
        public int espiritoBonus = 0;
        public int ninjutsuBonus = 0;
    }

    public static final class PassiveBudgetSpec {
        public String mode = "scaled_with_progression"; // scaled_with_progression | flat_arc
        public double statsTpShare = 0.60D;
        public double passiveTpShare = 0.20D;
        public int arcTpFlat = 1200;
        public List<String> customPassives = new ArrayList<>();
    }

    public static final class ProfilesConfig {
        public int pointsMin = 0;
        public int pointsMax = 400;
        public int pointsStep = 5;
        public List<String> passiveModes = new ArrayList<>();
        public PassiveBudgetSpec passiveBudget = new PassiveBudgetSpec();
        public List<String> clans = new ArrayList<>();
        public List<EquipmentSpec> equipments = new ArrayList<>();
        public List<ProfileSpec> profiles = new ArrayList<>();
    }

    public static final class ExportRow {
        public int pontos;
        public String perfil;
        public String cla;
        public String modoPassivas;
        public String equipamento;
        public String passivasAtivas;
        public String skillsDesbloqueadas;
        public int tpEmStats;
        public int tpEmPassivas;
        public int tpEmSkills;
        public int tpTotalBuild;

        public int vitBruto, taiBruto, agiBruto, espBruto, ninBruto;
        public int vitEfeito, taiEfeito, agiEfeito, espEfeito, ninEfeito;

        public int itemDano;
        public int itemDefesa;

        public double vida;
        public double defesaX;
        public double defesaPct;
        public float resFisicaPct;
        public float resElementalPct;
        public double esquivaPct;
        public double esquivaProjPct;
        public double cdrPct;
        public double velBonusPct;
        public double soco;
        public float chakraMaximo;
        public float regen;
        public float regenCombate;
        public float cargaC;
        public float ninMult;

        public final Map<String, Float> jutsuDanos = new LinkedHashMap<>();

        public double dpsRajada5s;
        public double dpsSust20s;
        public double dpsSust60s;

        public double efeitoEscudoHp;
        public double efeitoCuraBurstHp;
        public double efeitoCuraSustHps;
        public double efeitoMitigacaoCondPct;
        public double efeitoImunidadeS;
        public double efeitoLentidaoPct;
        public double efeitoLentidaoS;
        public double efeitoImobilizacaoS;
        public double efeitoSilencioSealS;
    }

    private ProfileExporter() {
    }

    public static void main(String[] args) throws IOException {
        Path profilesPath = Paths.get("balanceamento/profiles.json");
        Path tomlPath = Paths.get("D:/servidor_pausa_final/config/auromoria_naruto-common.toml");
        Path outPath = Paths.get("balanceamento/profiles_export.csv");

        for (int i = 0; i < args.length - 1; i++) {
            if ("--profiles".equals(args[i])) {
                profilesPath = Paths.get(args[++i]);
            } else if ("--toml".equals(args[i])) {
                tomlPath = Paths.get(args[++i]);
            } else if ("--out".equals(args[i])) {
                outPath = Paths.get(args[++i]);
            }
        }

        if (!Files.exists(tomlPath)) {
            Path fallbackToml = Paths.get("run/config/auromoria_naruto-common.toml");
            if (Files.exists(fallbackToml)) {
                tomlPath = fallbackToml;
            }
        }
        loadTomlIfPresent(tomlPath);

        ProfilesConfig config = readProfilesConfig(profilesPath);
        List<ExportRow> rows = exportAll(config);
        writeCsv(rows, outPath);

        System.out.println(String.format(
            Locale.ROOT,
            "[ProfileExporter] Exportadas %d linhas para %s (toml=%s)",
            rows.size(), outPath.toAbsolutePath(), Files.exists(tomlPath) ? tomlPath.toAbsolutePath().toString() : "defaults"
        ));
    }

    public static void loadTomlIfPresent(Path tomlPath) {
        if (tomlPath == null || !Files.exists(tomlPath)) {
            return;
        }
        CommentedFileConfig fileConfig = CommentedFileConfig.builder(tomlPath).sync().build();
        fileConfig.load();
        if (!NarutoConfig.SPEC.isCorrect(fileConfig)) {
            NarutoConfig.SPEC.correct(fileConfig);
        }
        NarutoConfig.SPEC.setConfig(fileConfig);
    }

    public static ProfilesConfig readProfilesConfig(Path path) throws IOException {
        Gson gson = new GsonBuilder().create();
        String json = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        ProfilesConfig cfg = gson.fromJson(json, ProfilesConfig.class);
        if (cfg.passiveModes == null || cfg.passiveModes.isEmpty()) {
            cfg.passiveModes = new ArrayList<>();
            cfg.passiveModes.add("none");
            cfg.passiveModes.add("auto");
        }
        if (cfg.passiveBudget == null) {
            cfg.passiveBudget = new PassiveBudgetSpec();
        }
        if (cfg.equipments == null || cfg.equipments.isEmpty()) {
            cfg.equipments = Collections.singletonList(new EquipmentSpec());
        }
        return cfg;
    }

    public static List<ExportRow> exportAll(ProfilesConfig cfg) {
        List<ExportRow> rows = new ArrayList<>();
        int step = Math.max(1, cfg.pointsStep);
        for (EquipmentSpec eq : cfg.equipments) {
            for (ProfileSpec profile : cfg.profiles) {
                if (!profile.enabled) {
                    continue;
                }
                double sumWeights = Math.max(0.0D, profile.vit) + Math.max(0.0D, profile.tai)
                    + Math.max(0.0D, profile.agi) + Math.max(0.0D, profile.esp) + Math.max(0.0D, profile.nin);
                if (sumWeights <= 0.0D) {
                    continue;
                }
                for (String clanId : cfg.clans) {
                    ClanType clan = ClanType.byId(clanId);
                    for (String mode : cfg.passiveModes) {
                        for (int pts = cfg.pointsMin; pts <= cfg.pointsMax; pts += step) {
                            rows.add(evaluateSingle(pts, profile, clan, mode, cfg.passiveBudget, eq));
                        }
                    }
                }
            }
        }
        return rows;
    }

    public static ExportRow evaluateSingle(
        int totalPoints,
        ProfileSpec profile,
        ClanType clan,
        String passiveMode,
        PassiveBudgetSpec budgetSpec,
        EquipmentSpec equipment
    ) {
        NinjaData data = new NinjaData();
        ClanType safeClan = clan == null ? ClanType.SEM_CLA : clan;
        data.setClan(safeClan);

        double[] shares = new double[]{
            Math.max(0.0D, profile.vit),
            Math.max(0.0D, profile.tai),
            Math.max(0.0D, profile.agi),
            Math.max(0.0D, profile.esp),
            Math.max(0.0D, profile.nin)
        };
        NinjaStat[] stats = NinjaStat.values();
        int[] baseDist = NinjaFormulas.distributeBonusPool(Math.max(0, totalPoints), shares);
        for (int i = 0; i < stats.length; i++) {
            data.setBaseStat(stats[i], baseDist[i]);
        }

        if (safeClan == ClanType.SEM_CLA) {
            int freePool = data.getFreeStatBonusPool();
            int[] freeDist = NinjaFormulas.distributeBonusPool(freePool, shares);
            for (int i = 0; i < stats.length; i++) {
                if (freeDist[i] > 0) {
                    data.allocateFreeStatBonus(stats[i], freeDist[i]);
                }
            }
        }

        int costBase = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.STAT_COST_BASE.get() : 2;
        int costInt = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.STAT_COST_STEP_INTERVAL.get() : 2;
        int costInc = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.STAT_COST_STEP_INCREASE.get() : 1;
        int tpInStats = NinjaFormulas.calculateTotalRefund(data.getTotalAllocatedStats(), costBase, costInt, costInc);

        int tpInPassives = applyPassives(data, tpInStats, passiveMode, budgetSpec);
        int tpInSkills = unlockEligibleSkills(data);

        // Ativa Dōjutsu se desbloqueado (modelagem real de clã)
        boolean sharinganOn = safeClan == ClanType.UCHIHA && data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN);
        boolean byakuganOn = safeClan == ClanType.HYUGA && data.hasSkill(SkillRegistry.HYUGA_BYAKUGAN);
        data.setSharinganActive(sharinganOn);
        data.setByakuganActive(byakuganOn);

        EquipmentSpec eq = equipment == null ? new EquipmentSpec() : equipment;
        data.setItemStatBonus(NinjaStat.VITALIDADE, eq.vitalidadeBonus);
        data.setItemStatBonus(NinjaStat.TAIJUTSU, eq.taijutsuBonus);
        data.setItemStatBonus(NinjaStat.AGILIDADE, eq.agilidadeBonus);
        data.setItemStatBonus(NinjaStat.ESPIRITO, eq.espiritoBonus);
        data.setItemStatBonus(NinjaStat.NINJUTSU, eq.ninjutsuBonus);

        ExportRow row = new ExportRow();
        row.pontos = data.getTotalAllocatedStats();
        row.perfil = profile.id;
        row.cla = safeClan.getId();
        row.modoPassivas = passiveMode;
        row.equipamento = eq.id;
        row.passivasAtivas = joinSortedIds(data.getUnlockedPassives());
        row.skillsDesbloqueadas = joinSortedIds(data.getUnlockedSkills());
        row.tpEmStats = tpInStats;
        row.tpEmPassivas = tpInPassives;
        row.tpEmSkills = tpInSkills;
        row.tpTotalBuild = tpInStats + tpInPassives + tpInSkills;

        row.vitBruto = data.getEffectiveStat(NinjaStat.VITALIDADE);
        row.taiBruto = data.getEffectiveStat(NinjaStat.TAIJUTSU);
        row.agiBruto = data.getEffectiveStat(NinjaStat.AGILIDADE);
        row.espBruto = data.getEffectiveStat(NinjaStat.ESPIRITO);
        row.ninBruto = data.getEffectiveStat(NinjaStat.NINJUTSU);

        row.vitEfeito = data.getStatWithItemBonus(NinjaStat.VITALIDADE);
        row.taiEfeito = data.getStatWithItemBonus(NinjaStat.TAIJUTSU);
        row.agiEfeito = data.getStatWithItemBonus(NinjaStat.AGILIDADE);
        row.espEfeito = data.getStatWithItemBonus(NinjaStat.ESPIRITO);
        row.ninEfeito = data.getStatWithItemBonus(NinjaStat.NINJUTSU);

        row.itemDano = eq.damage;
        row.itemDefesa = eq.defense;

        row.vida = NinjaFormulas.VANILLA_BASE_PLAYER_HEALTH + NinjaStatApplier.getHealthBonus(data);
        row.defesaX = data.getDefenseFactorX();
        row.defesaPct = (1.0D - data.getDamageReductionMultiplier()) * 100.0D;
        row.resFisicaPct = data.getElementalResistancePercent(NinjaElement.FISICO);
        row.resElementalPct = data.getElementalResistancePercent(NinjaElement.KATON);
        row.esquivaPct = data.getDodgeChance(false) * 100.0D;
        row.esquivaProjPct = data.getDodgeChance(true) * 100.0D;
        row.cdrPct = data.getCooldownReduction() * 100.0D;
        row.velBonusPct = NinjaStatApplier.getMoveSpeedBonus(
            row.agiEfeito,
            data.hasPassive(PassiveRegistry.PASSO_SILENCIOSO),
            data.isSharinganActive(),
            data.isByakuganActive()
        ) * 100.0D;

        double atkBonus = NinjaStatApplier.getAttackDamageBonus(data.getCurvedStat(NinjaStat.TAIJUTSU));
        row.soco = (1.0D + atkBonus) * data.getMeleeDamageMultiplier();
        row.chakraMaximo = data.getMaxChakra();
        row.regen = data.getChakraRegenPerSecond();
        float combatRegenMult = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.COMBAT_REGEN_MULT.get().floatValue() : NinjaFormulas.DEFAULT_COMBAT_REGEN_MULT;
        row.regenCombate = NinjaFormulas.calculateCombatChakraRegenPerSecond(row.regen, true, combatRegenMult);
        row.cargaC = data.getChakraChargePerSecond();
        row.ninMult = data.getNinjutsuMultiplier();

        List<SimSkill> offensiveSkills = buildOffensiveSkillsAndFillRow(data, row);

        row.dpsRajada5s = simulateDps(data, row, offensiveSkills, 100);
        row.dpsSust20s = simulateDps(data, row, offensiveSkills, 400);
        row.dpsSust60s = simulateDps(data, row, offensiveSkills, 1200);

        fillDefensiveAndControlEffects(data, row);
        return row;
    }

    private static int applyPassives(NinjaData data, int tpInStats, String mode, PassiveBudgetSpec budgetSpec) {
        if ("none".equalsIgnoreCase(mode)) {
            return 0;
        }
        int spent = 0;
        if ("lista".equalsIgnoreCase(mode)) {
            if (budgetSpec != null && budgetSpec.customPassives != null) {
                boolean progress = true;
                while (progress) {
                    progress = false;
                    for (String id : budgetSpec.customPassives) {
                        PassiveNode node = PassiveRegistry.get(id);
                        if (node == null || data.hasPassive(id)) {
                            continue;
                        }
                        if (node.meetsClanRequirement(data) && node.hasParentUnlocked(data) && node.meetsStatRequirements(data)) {
                            int cost = data.getEffectivePassiveTpCost(node);
                            if (data.unlockPassive(id)) {
                                spent += cost;
                                progress = true;
                            }
                        }
                    }
                }
            }
            return spent;
        }

        // Modo "auto": em ordem crescente de custo efetivo de TP, respeitando pai, requisito bruto e orçamento
        int budget = computePassiveBudget(tpInStats, budgetSpec);
        boolean progress = true;
        while (progress) {
            progress = false;
            PassiveNode best = null;
            int bestCost = Integer.MAX_VALUE;
            for (PassiveNode node : PassiveRegistry.all()) {
                if (data.hasPassive(node.getId())) {
                    continue;
                }
                if (!node.meetsClanRequirement(data) || !node.hasParentUnlocked(data) || !node.meetsStatRequirements(data)) {
                    continue;
                }
                int cost = data.getEffectivePassiveTpCost(node);
                if (spent + cost <= budget && cost < bestCost) {
                    bestCost = cost;
                    best = node;
                }
            }
            if (best != null && data.unlockPassive(best.getId())) {
                spent += bestCost;
                progress = true;
            }
        }
        return spent;
    }

    private static int computePassiveBudget(int tpInStats, PassiveBudgetSpec spec) {
        if (spec == null) {
            return 0;
        }
        if ("flat_arc".equalsIgnoreCase(spec.mode)) {
            return Math.max(0, (int) Math.round(spec.arcTpFlat * Math.max(0.0D, spec.passiveTpShare)));
        }
        double statsShare = Math.max(0.05D, spec.statsTpShare);
        double passiveShare = Math.max(0.0D, spec.passiveTpShare);
        int startTp = NarutoConfig.SPEC.isLoaded() ? NarutoConfig.STARTING_TP.get() : 0;
        double totalEstimatedTp = (tpInStats / statsShare) + startTp;
        return Math.max(0, (int) Math.round(totalEstimatedTp * passiveShare));
    }

    private static int unlockEligibleSkills(NinjaData data) {
        int spent = 0;
        boolean progress = true;
        while (progress) {
            progress = false;
            for (SkillNode node : SkillRegistry.all()) {
                if (data.hasSkill(node.getId())) {
                    continue;
                }
                if (node.meetsClanRequirement(data) && node.hasParentUnlocked(data) && node.meetsStatRequirements(data)) {
                    int cost = data.getEffectiveSkillTpCost(node);
                    if (data.unlockSkill(node.getId())) {
                        spent += cost;
                        progress = true;
                    }
                }
            }
        }
        return spent;
    }

    private static final class SimSkill {
        final String id;
        final float directDamage;
        final float fireResidual;
        final float totalDamage;
        final float chakraCost;
        final int cooldownTicks;
        final boolean isRasenganBuff;
        final boolean isPalmas64;

        SimSkill(String id, float directDamage, float fireResidual, float chakraCost, int cooldownTicks, boolean isRasenganBuff, boolean isPalmas64) {
            this.id = id;
            this.directDamage = directDamage;
            this.fireResidual = fireResidual;
            this.totalDamage = directDamage + fireResidual;
            this.chakraCost = chakraCost;
            this.cooldownTicks = cooldownTicks;
            this.isRasenganBuff = isRasenganBuff;
            this.isPalmas64 = isPalmas64;
        }
    }

    private static float getElementalOffenseMult(NinjaData data, NinjaElement elem) {
        if (elem == null || !elem.isCombatType() || elem == NinjaElement.FISICO) {
            return 1.0F;
        }
        return 1.0F + (data.getElementalDamageBonusPercent(elem) / 100.0F);
    }

    private static float getSkillEffectiveCost(NinjaData data, String skillId) {
        SkillNode node = SkillRegistry.get(skillId);
        if (node == null) {
            return 0.0F;
        }
        return SkillRegistry.getEffectiveChakraCost(node, data) * data.getChakraCostMultiplier();
    }

    private static int getSkillEffectiveCdTicks(NinjaData data, String skillId) {
        SkillNode node = SkillRegistry.get(skillId);
        if (node == null) {
            return 20;
        }
        int baseTicks = SkillRegistry.getEffectiveCooldownTicks(node);
        return Math.max(10, Math.round(baseTicks * data.getEffectiveCooldownMultiplierForSkill(skillId)));
    }

    private static List<SimSkill> buildOffensiveSkillsAndFillRow(NinjaData data, ExportRow row) {
        boolean cfg = NarutoConfig.SPEC.isLoaded();
        float ninMult = data.getNinjutsuMultiplier();
        float passiveNinFlat = data.getPassiveNinjutsuFlatMultiplier();
        double meleeMult = data.getMeleeDamageMultiplier();
        double curvedTai = data.getCurvedStat(NinjaStat.TAIJUTSU);
        double curvedEsp = data.getCurvedStat(NinjaStat.ESPIRITO);
        double curvedNin = data.getCurvedStat(NinjaStat.NINJUTSU);

        float katonMult = getElementalOffenseMult(data, NinjaElement.KATON);
        float suitonMult = getElementalOffenseMult(data, NinjaElement.SUITON);
        float futonMult = getElementalOffenseMult(data, NinjaElement.FUTON);
        float dotonMult = getElementalOffenseMult(data, NinjaElement.DOTON);
        float raitonMult = getElementalOffenseMult(data, NinjaElement.RAITON);

        List<SimSkill> activeList = new ArrayList<>();

        // 1. Bola de Fogo
        float fb = data.hasSkill(SkillRegistry.KATON_BOLA_FOGO)
            ? NinjaFormulas.calculateFireballDamage(cfg ? NarutoConfig.FIREBALL_DAMAGE_BASE.get().floatValue() : 6.0F, ninMult) * katonMult
            : 0.0F;
        float fbFire = fb > 0.0F ? (cfg ? Math.max(0, NarutoConfig.FIREBALL_FIRE_SECONDS.get() - 1) : 2.0F) : 0.0F;
        row.jutsuDanos.put("dano_bola_fogo", fb);
        if (fb > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.KATON_BOLA_FOGO, fb, fbFire, false, false));

        // 2. Flor da Fênix
        float ph = data.hasSkill(SkillRegistry.KATON_FLOR_FENIX)
            ? NinjaFormulas.calculatePhoenixBallDamage(cfg ? NarutoConfig.PHOENIX_DAMAGE_PER_HIT.get().floatValue() : 7.2F, ninMult) * katonMult
            : 0.0F;
        float phFire = ph > 0.0F ? (cfg ? Math.max(0, NarutoConfig.PHOENIX_FIRE_SECONDS.get() - 1) : 2.0F) : 0.0F;
        row.jutsuDanos.put("dano_flor_fenix", ph);
        if (ph > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.KATON_FLOR_FENIX, ph, phFire, false, false));

        // 3. Dragão de Fogo (Uchiha)
        float fd = data.hasSkill(SkillRegistry.KATON_DRAGAO_FOGO)
            ? NinjaFormulas.calculateFireDragonDamage(cfg ? NarutoConfig.FIRE_DRAGON_DAMAGE_BASE.get().floatValue() : 11.5F, ninMult) * katonMult
            : 0.0F;
        float fdFire = fd > 0.0F ? (cfg ? Math.max(0, NarutoConfig.FIRE_DRAGON_FIRE_SECONDS.get() - 1) : 1.0F) : 0.0F;
        row.jutsuDanos.put("dano_dragao_fogo", fd);
        if (fd > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.KATON_DRAGAO_FOGO, fd, fdFire, false, false));

        // 4. Bala de Água
        float wb = data.hasSkill(SkillRegistry.SUITON_BALA_AGUA)
            ? NinjaFormulas.calculateWaterBallDamage(cfg ? NarutoConfig.WATER_BALL_DAMAGE_BASE.get().floatValue() : 5.6F, ninMult) * suitonMult
            : 0.0F;
        row.jutsuDanos.put("dano_bala_agua", wb);
        if (wb > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.SUITON_BALA_AGUA, wb, 0.0F, false, false));

        // 5. Dragão de Água
        float wd = data.hasSkill(SkillRegistry.SUITON_DRAGAO_AGUA)
            ? NinjaFormulas.calculateWaterDragonDamage(cfg ? NarutoConfig.WATER_DRAGON_DAMAGE_BASE.get().floatValue() : 10.5F, ninMult) * suitonMult
            : 0.0F;
        row.jutsuDanos.put("dano_dragao_agua", wd);
        if (wd > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.SUITON_DRAGAO_AGUA, wd, 0.0F, false, false));

        // 6. Fūton: Lâmina de Vento
        float lv = data.hasSkill(SkillRegistry.FUTON_LAMINA_VENTO)
            ? NinjaFormulas.calculateWindBladeDamage(cfg ? NarutoConfig.WIND_BLADE_DAMAGE_BASE.get().floatValue() : 5.2F, ninMult) * futonMult
            : 0.0F;
        row.jutsuDanos.put("dano_lamina_vento", lv);
        if (lv > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.FUTON_LAMINA_VENTO, lv, 0.0F, false, false));

        // 7. Fūton: Grande Avanço
        float ga = data.hasSkill(SkillRegistry.FUTON_GRANDE_AVANCO)
            ? NinjaFormulas.calculateGreatBreakthroughDamage(cfg ? NarutoConfig.GREAT_BREAKTHROUGH_DAMAGE_BASE.get().floatValue() : 3.0F, ninMult) * futonMult
            : 0.0F;
        row.jutsuDanos.put("dano_grande_avanco", ga);
        if (ga > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.FUTON_GRANDE_AVANCO, ga, 0.0F, false, false));

        // 8. Doton: Tremor
        float tr = data.hasSkill(SkillRegistry.DOTON_TREMOR)
            ? NinjaFormulas.calculateEarthTremorDamage(cfg ? NarutoConfig.EARTH_TREMOR_DAMAGE_BASE.get().floatValue() : 4.0F, ninMult) * dotonMult
            : 0.0F;
        row.jutsuDanos.put("dano_tremor", tr);
        if (tr > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.DOTON_TREMOR, tr, 0.0F, false, false));

        // 9. Raiton: Descarga Estática
        float de = data.hasSkill(SkillRegistry.RAITON_DESCARGA_ESTATICA)
            ? NinjaFormulas.calculateLightningDischargeDamage(cfg ? NarutoConfig.LIGHTNING_DISCHARGE_DAMAGE_BASE.get().floatValue() : 6.8F, ninMult) * raitonMult
            : 0.0F;
        row.jutsuDanos.put("dano_descarga_estatica", de);
        if (de > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.RAITON_DESCARGA_ESTATICA, de, 0.0F, false, false));

        // 10. Raiton: Lança de Relâmpago
        float lr = data.hasSkill(SkillRegistry.RAITON_LANCA_RELAMPAGO)
            ? NinjaFormulas.calculateLightningLanceDamage(cfg ? NarutoConfig.LIGHTNING_LANCE_DAMAGE_BASE.get().floatValue() : 13.0F, ninMult) * raitonMult
            : 0.0F;
        row.jutsuDanos.put("dano_lanca_relampago", lr);
        if (lr > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.RAITON_LANCA_RELAMPAGO, lr, 0.0F, false, false));

        // 11. Chidori (Uchiha)
        float ch = data.hasSkill(SkillRegistry.UCHIHA_CHIDORI)
            ? NinjaFormulas.calculateChidoriDamage(cfg ? NarutoConfig.CHIDORI_DAMAGE_BASE.get().floatValue() : 12.0F, ninMult) * raitonMult
            : 0.0F;
        row.jutsuDanos.put("dano_chidori", ch);
        if (ch > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.UCHIHA_CHIDORI, ch, 0.0F, false, false));

        // 12. Shuriken
        float sh = data.hasSkill(SkillRegistry.TAIJUTSU_SHURIKEN)
            ? NinjaFormulas.calculateShurikenDamage(
                cfg ? NarutoConfig.SHURIKEN_DAMAGE_BASE.get().floatValue() : 4.5F,
                cfg ? NarutoConfig.SHURIKEN_TAI_COEF.get().floatValue() : 0.12F,
                curvedTai, meleeMult)
            : 0.0F;
        row.jutsuDanos.put("dano_shuriken", sh);
        if (sh > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.TAIJUTSU_SHURIKEN, sh, 0.0F, false, false));

        // 13. Furacão da Folha
        float lh = data.hasSkill(SkillRegistry.TAIJUTSU_FURACAO)
            ? NinjaFormulas.calculateLeafHurricaneDamage(
                cfg ? NarutoConfig.LEAF_HURRICANE_DAMAGE_BASE.get().floatValue() : 6.5F,
                cfg ? NarutoConfig.LEAF_HURRICANE_TAI_COEF.get().floatValue() : 0.17F,
                curvedTai, meleeMult)
            : 0.0F;
        row.jutsuDanos.put("dano_furacao", lh);
        if (lh > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.TAIJUTSU_FURACAO, lh, 0.0F, false, false));

        // 14. Rasengan (bônus somado ao soco)
        float rs = data.hasSkill(SkillRegistry.RASENGAN)
            ? NinjaFormulas.calculateRasenganBonusDamage(
                cfg ? NarutoConfig.RASENGAN_DAMAGE_BASE.get().floatValue() : 9.0F,
                cfg ? NarutoConfig.RASENGAN_ESP_COEF.get().floatValue() : 0.18F,
                cfg ? NarutoConfig.RASENGAN_NIN_COEF.get().floatValue() : 0.24F,
                curvedEsp, curvedNin, passiveNinFlat)
            : 0.0F;
        row.jutsuDanos.put("dano_rasengan_bonus", rs);
        if (rs > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.RASENGAN, rs, 0.0F, true, false));

        // 15. Hyuga: Palma de Vácuo
        float pv = data.hasSkill(SkillRegistry.HYUGA_PALMA_VACUO)
            ? NinjaFormulas.calculateVacuumPalmDamage(
                cfg ? NarutoConfig.VACUUM_PALM_DAMAGE_BASE.get().floatValue() : 5.0F,
                cfg ? NarutoConfig.VACUUM_PALM_TAI_COEF.get().floatValue() : 0.15F,
                curvedTai, meleeMult)
            : 0.0F;
        row.jutsuDanos.put("dano_palma_vacuo", pv);
        if (pv > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.HYUGA_PALMA_VACUO, pv, 0.0F, false, false));

        // 16. Hyuga: 64 Palmas (4 golpes * 40% soco em 2s)
        float p64HitFrac = (cfg ? NarutoConfig.PALMAS_64_MELEE_HIT_PERCENT.get().floatValue() : 40.0F) / 100.0F;
        int p64Hits = cfg ? NarutoConfig.PALMAS_64_HITS.get() : 4;
        float p64Total = data.hasSkill(SkillRegistry.HYUGA_64_PALMAS)
            ? (float) (row.soco * p64HitFrac * p64Hits)
            : 0.0F;
        row.jutsuDanos.put("dano_palmas_64_total", p64Total);
        if (p64Total > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.HYUGA_64_PALMAS, p64Total, 0.0F, false, true));

        // 17. Hyuga: Palma de Selamento (1.0 base)
        float ps = data.hasSkill(SkillRegistry.HYUGA_PALMA_SELAMENTO) ? 1.0F : 0.0F;
        row.jutsuDanos.put("dano_palma_selamento", ps);

        // 18. Uzumaki: Correntes Adamantinas
        float cor = data.hasSkill(SkillRegistry.UZUMAKI_CORRENTES)
            ? NinjaFormulas.calculateUzumakiChainsDamage(
                cfg ? NarutoConfig.UZUMAKI_CHAINS_DAMAGE_BASE.get().floatValue() : 4.5F,
                cfg ? NarutoConfig.UZUMAKI_CHAINS_ESP_COEF.get().floatValue() : 0.18F,
                cfg ? NarutoConfig.UZUMAKI_CHAINS_NIN_COEF.get().floatValue() : 0.18F,
                curvedEsp, curvedNin, passiveNinFlat)
            : 0.0F;
        row.jutsuDanos.put("dano_correntes", cor);
        if (cor > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.UZUMAKI_CORRENTES, cor, 0.0F, false, false));

        // 19. Uzumaki: Rasengan Gigante (1.5x Rasengan)
        float giantMult = cfg ? NarutoConfig.UZUMAKI_RASENGAN_GIGANTE_MULT.get().floatValue() : 1.5F;
        float rg = data.hasSkill(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE)
            ? NinjaFormulas.calculateRasenganBonusDamage(
                cfg ? NarutoConfig.RASENGAN_DAMAGE_BASE.get().floatValue() : 9.0F,
                cfg ? NarutoConfig.RASENGAN_ESP_COEF.get().floatValue() : 0.18F,
                cfg ? NarutoConfig.RASENGAN_NIN_COEF.get().floatValue() : 0.24F,
                curvedEsp, curvedNin, passiveNinFlat) * giantMult
            : 0.0F;
        row.jutsuDanos.put("dano_rasengan_gigante_bonus", rg);
        if (rg > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.UZUMAKI_RASENGAN_GIGANTE, rg, 0.0F, true, false));

        // 20. Uzumaki: Selo de Absorção (1.0 base)
        float sa = data.hasSkill(SkillRegistry.UZUMAKI_SELO_ABSORCAO) ? 1.0F : 0.0F;
        row.jutsuDanos.put("dano_selo_absorcao", sa);

        // 21. Senju: Mokuton Lança de Madeira (físico 7.5 * ninMult)
        float ml = data.hasSkill(SkillRegistry.SENJU_MOKUTON_LANCA)
            ? NinjaFormulas.calculateWoodLanceDamage(
                cfg ? NarutoConfig.SENJU_MOKUTON_LANCA_DAMAGE_BASE.get().floatValue() : 7.5F,
                ninMult)
            : 0.0F;
        row.jutsuDanos.put("dano_mokuton_lanca", ml);
        if (ml > 0.0F) activeList.add(makeSimSkill(data, SkillRegistry.SENJU_MOKUTON_LANCA, ml, 0.0F, false, false));

        return activeList;
    }

    private static SimSkill makeSimSkill(NinjaData data, String id, float direct, float fireRes, boolean isRasengan, boolean isPalmas64) {
        return new SimSkill(id, direct, fireRes, getSkillEffectiveCost(data, id), getSkillEffectiveCdTicks(data, id), isRasengan, isPalmas64);
    }

    /**
     * Simula a rotação determinística tick a tick (20 TPS) com:
     * - janela de i-frames de 10 ticks (0.5s): dentro da janela vale apenas o MAIOR golpe;
     * - pool de chakra, upkeep do Sharingan/Byakugan, regen reduzida em combate por 6s e carga com [C];
     * - 64 Palmas ocupando 40 ticks com 4 golpes (0.40 * soco);
     * - Fôlego Uzumaki recuperando 12% CK máx quando abaixo de 70%.
     */
    private static double simulateDps(NinjaData data, ExportRow row, List<SimSkill> offensiveSkills, int totalTicks) {
        boolean cfg = NarutoConfig.SPEC.isLoaded();
        double maxChakra = row.chakraMaximo;
        double currentChakra = maxChakra;
        double soco = row.soco;
        double regenSec = row.regen;
        double combatRegenSec = row.regenCombate;
        double chargeSec = row.cargaC;
        int combatDelayTicks = (int) Math.round((cfg ? NarutoConfig.COMBAT_REGEN_DELAY_SECONDS.get() : NinjaFormulas.DEFAULT_COMBAT_REGEN_DELAY_SEC) * 20.0D);

        float upkeepPerSec = 0.0F;
        if (data.isSharinganActive()) {
            upkeepPerSec = NinjaFormulas.calculateSharinganUpkeepPerSecond(
                cfg ? NarutoConfig.SHARINGAN_UPKEEP_PER_SEC.get().floatValue() : 1.2F,
                data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN_2),
                cfg ? NarutoConfig.SHARINGAN_2_UPKEEP_PER_SEC.get().floatValue() : 0.5F,
                data.hasPassive(PassiveRegistry.UCHIHA_EFICIENCIA_SHARINGAN),
                cfg ? NarutoConfig.UCHIHA_EFICIENCIA_SHARINGAN_UPKEEP_REDUCTION_PERCENT.get().floatValue() : 25.0F
            ) * data.getChakraCostMultiplier();
        } else if (data.isByakuganActive()) {
            upkeepPerSec = (cfg ? NarutoConfig.BYAKUGAN_UPKEEP_PER_SEC.get().floatValue() : 1.0F) * data.getChakraCostMultiplier();
        }

        boolean hasFolego = data.hasSkill(SkillRegistry.UZUMAKI_FOLEGO);
        int folegoCdTicks = hasFolego ? getSkillEffectiveCdTicks(data, SkillRegistry.UZUMAKI_FOLEGO) : 0;
        double folegoCkPct = (cfg ? NarutoConfig.UZUMAKI_FOLEGO_CHAKRA_RESTORE_PERCENT.get() : 12.0D) / 100.0D;
        int folegoCdUntil = 0;

        Map<String, Integer> cdUntil = new LinkedHashMap<>();
        for (SimSkill s : offensiveSkills) {
            cdUntil.put(s.id, 0);
        }

        double totalDamage = 0.0D;
        int invulTicks = 0;
        double windowMaxHit = 0.0D;
        int lastJutsuCastTick = -1_000_000;
        boolean charging = false;
        double chargeTarget = 0.0D;

        int palmasRootUntil = 0;
        int palmasNextHitTick = -1;
        int palmasHitsLeft = 0;
        double palmasHitDmg = soco * ((cfg ? NarutoConfig.PALMAS_64_MELEE_HIT_PERCENT.get() : 40.0D) / 100.0D);
        int p64TotalHits = cfg ? NarutoConfig.PALMAS_64_HITS.get() : 4;
        int p64DurTicks = (int) Math.max(10L, Math.round((cfg ? NarutoConfig.PALMAS_64_DURATION_SEC.get() : 2.0D) * 20.0D));
        int p64Interval = p64TotalHits > 1 ? Math.max(10, (p64DurTicks - 4) / (p64TotalHits - 1)) : p64DurTicks;

        int fireTicksRemaining = 0;

        for (int t = 0; t < totalTicks; t++) {
            if (invulTicks > 0) {
                invulTicks--;
                if (invulTicks == 0) {
                    windowMaxHit = 0.0D;
                }
            }

            // Upkeep a cada 10 ticks (0.5s)
            if (t > 0 && t % 10 == 0 && upkeepPerSec > 0.0F && currentChakra > 0.0D) {
                currentChakra = Math.max(0.0D, currentChakra - (upkeepPerSec * 0.5D));
            }

            // Fogo residual (1 dano a cada 20 ticks após acerto Katon)
            if (fireTicksRemaining > 0) {
                if (fireTicksRemaining % 20 == 0) {
                    double[] dmgState = applyIframeHit(totalDamage, invulTicks, windowMaxHit, 1.0D);
                    totalDamage = dmgState[0];
                    invulTicks = (int) dmgState[1];
                    windowMaxHit = dmgState[2];
                }
                fireTicksRemaining--;
            }

            // Se está executando 64 Palmas (imóvel durante 2s)
            if (t < palmasRootUntil) {
                if (palmasHitsLeft > 0 && t >= palmasNextHitTick) {
                    double[] dmgState = applyIframeHit(totalDamage, invulTicks, windowMaxHit, palmasHitDmg);
                    totalDamage = dmgState[0];
                    invulTicks = (int) dmgState[1];
                    windowMaxHit = dmgState[2];
                    palmasHitsLeft--;
                    palmasNextHitTick = t + p64Interval;
                }
                continue;
            }

            if (hasFolego && t >= folegoCdUntil && currentChakra < maxChakra * 0.70D) {
                currentChakra = Math.min(maxChakra, currentChakra + maxChakra * folegoCkPct);
                folegoCdUntil = t + folegoCdTicks;
                lastJutsuCastTick = t;
            }

            if (charging) {
                currentChakra = Math.min(maxChakra, currentChakra + (chargeSec / 20.0D));
                if (currentChakra >= chargeTarget - 0.01D || currentChakra >= maxChakra - 0.01D) {
                    charging = false;
                }
                continue;
            }

            // Regeneração passiva a cada 10 ticks (0.5s) quando não está carregando [C]
            if (t > 0 && t % 10 == 0 && currentChakra < maxChakra) {
                double r = (t - lastJutsuCastTick <= combatDelayTicks) ? combatRegenSec : regenSec;
                currentChakra = Math.min(maxChakra, currentChakra + (r * 0.5D));
            }

            // Só dispara ataque quando o alvo não está em i-frame para não desperdiçar golpe/CD dentro da janela
            if (invulTicks > 0) {
                continue;
            }

            // Escolhe a skill ofensiva pronta e pagável de maior dano líquido na janela (desde que supere o soco)
            SimSkill bestReady = null;
            double bestEffectiveHit = 0.0D;
            SimSkill bestOverall = null;
            double bestOverallHit = 0.0D;

            for (SimSkill s : offensiveSkills) {
                double effectiveHit = s.isRasenganBuff ? (soco + s.directDamage) : s.directDamage;
                double effectiveWorth = s.isRasenganBuff ? (soco + s.totalDamage) : s.totalDamage;
                if (effectiveWorth > soco && effectiveWorth > bestOverallHit && s.chakraCost <= maxChakra) {
                    bestOverallHit = effectiveWorth;
                    bestOverall = s;
                }
                if (effectiveWorth > soco && t >= cdUntil.get(s.id) && currentChakra + 0.001D >= s.chakraCost) {
                    if (effectiveHit > bestEffectiveHit) {
                        bestEffectiveHit = effectiveHit;
                        bestReady = s;
                    }
                }
            }

            if (bestReady != null) {
                currentChakra = Math.max(0.0D, currentChakra - bestReady.chakraCost);
                cdUntil.put(bestReady.id, t + bestReady.cooldownTicks);
                lastJutsuCastTick = t;

                if (bestReady.isPalmas64) {
                    double[] dmgState = applyIframeHit(totalDamage, invulTicks, windowMaxHit, palmasHitDmg);
                    totalDamage = dmgState[0];
                    invulTicks = (int) dmgState[1];
                    windowMaxHit = dmgState[2];
                    palmasRootUntil = t + p64DurTicks;
                    palmasHitsLeft = Math.max(0, p64TotalHits - 1);
                    palmasNextHitTick = t + p64Interval;
                } else {
                    double hit = bestReady.isRasenganBuff ? (soco + bestReady.directDamage) : bestReady.directDamage;
                    double[] dmgState = applyIframeHit(totalDamage, invulTicks, windowMaxHit, hit);
                    totalDamage = dmgState[0];
                    invulTicks = (int) dmgState[1];
                    windowMaxHit = dmgState[2];
                    if (bestReady.fireResidual > 0.0F) {
                        fireTicksRemaining = Math.max(fireTicksRemaining, (int) (bestReady.fireResidual * 20));
                    }
                }
                continue;
            }

            // Decide se compensa carregar [C] para soltar o melhor jutsu ao invés de só socar
            if (bestOverall != null && bestOverall.chakraCost > 0.0F && currentChakra < bestOverall.chakraCost) {
                double punchDps = soco * 2.0D; // 2 golpes/s limite de i-frame
                double chargeValuePerSec = (bestOverallHit / bestOverall.chakraCost) * chargeSec;
                int waitTicks = Math.max(0, cdUntil.get(bestOverall.id) - t);
                double needCk = bestOverall.chakraCost - currentChakra;
                int ticksToCharge = (int) Math.ceil((needCk / Math.max(0.1D, chargeSec)) * 20.0D);
                if (chargeValuePerSec > punchDps * 0.85D && t + Math.max(waitTicks, ticksToCharge) < totalTicks) {
                    charging = true;
                    chargeTarget = bestOverall.chakraCost;
                    continue;
                }
            }

            // Golpe melee padrão (soco)
            double[] dmgState = applyIframeHit(totalDamage, invulTicks, windowMaxHit, soco);
            totalDamage = dmgState[0];
            invulTicks = (int) dmgState[1];
            windowMaxHit = dmgState[2];
        }

        return totalDamage / (totalTicks / 20.0D);
    }

    private static double[] applyIframeHit(double totalDamage, int invulTicks, double windowMaxHit, double hitDamage) {
        if (invulTicks <= 0) {
            return new double[]{totalDamage + hitDamage, 10, hitDamage};
        }
        if (hitDamage > windowMaxHit) {
            return new double[]{totalDamage + (hitDamage - windowMaxHit), invulTicks, hitDamage};
        }
        return new double[]{totalDamage, invulTicks, windowMaxHit};
    }

    private static void fillDefensiveAndControlEffects(NinjaData data, ExportRow row) {
        boolean cfg = NarutoConfig.SPEC.isLoaded();
        double maxHp = row.vida;

        // Escudo (Mokuton: Escudo de Madeira)
        if (data.hasSkill(SkillRegistry.SENJU_MOKUTON_ESCUDO)) {
            row.efeitoEscudoHp = NinjaFormulas.calculateWoodShieldCapacity(
                (float) maxHp,
                cfg ? NarutoConfig.SENJU_MOKUTON_ESCUDO_HP_PERCENT.get().floatValue() : 15.0F,
                cfg ? NarutoConfig.SENJU_MOKUTON_ESCUDO_MAX_ABSORB.get().floatValue() : 45.0F
            );
        }

        // Cura instantânea/burst por uso (Vitalidade Senju + Fôlego Uzumaki + Floresta total)
        double burstHeal = 0.0D;
        boolean hasSeiva = data.hasPassive(PassiveRegistry.SENJU_SEIVA_VITAL);
        float seivaPct = cfg ? NarutoConfig.SENJU_SEIVA_VITAL_HEAL_BONUS_PERCENT.get().floatValue() : 20.0F;
        float seivaCap = cfg ? NarutoConfig.SENJU_SEIVA_VITAL_MAX_BONUS_HP_PER_HEAL.get().floatValue() : 8.0F;
        if (data.hasSkill(SkillRegistry.SENJU_VITALIDADE_FLORESTA)) {
            float instant = NinjaFormulas.calculateSenjuHealAmount(
                (float) maxHp,
                cfg ? NarutoConfig.SENJU_VITALITY_HEAL_BASE_PERCENT.get().floatValue() : 0.072F,
                cfg ? NarutoConfig.SENJU_VITALITY_HEAL_NIN_MAX_PERCENT.get().floatValue() : 0.020F,
                data.getCurvedStat(NinjaStat.NINJUTSU)
            );
            instant = NinjaFormulas.calculateBoostedHealAmount(instant, hasSeiva, seivaPct, seivaCap);
            double dur = cfg ? NarutoConfig.SENJU_VITALITY_BUFF_DURATION_SEC.get() : 5.0D;
            double regenPct = cfg ? NarutoConfig.SENJU_VITALITY_REGEN_PERCENT_PER_SEC.get() : 0.006D;
            burstHeal += instant + (maxHp * regenPct * dur);
        }
        if (data.hasSkill(SkillRegistry.UZUMAKI_FOLEGO)) {
            double folegoPct = (cfg ? NarutoConfig.UZUMAKI_FOLEGO_HP_RESTORE_PERCENT.get() : 5.0D) / 100.0D;
            burstHeal += maxHp * folegoPct;
        }
        if (data.hasSkill(SkillRegistry.SENJU_MOKUTON_FLORESTA)) {
            double dur = cfg ? NarutoConfig.SENJU_MOKUTON_FLORESTA_DURATION_SEC.get() : 6.0D;
            double pctSec = (cfg ? NarutoConfig.SENJU_MOKUTON_FLORESTA_HEAL_PERCENT_PER_SEC.get() : 1.0D) / 100.0D;
            double maxSec = cfg ? NarutoConfig.SENJU_MOKUTON_FLORESTA_MAX_HEAL_PER_SEC.get() : 6.0D;
            double perSec = Math.min(maxSec, maxHp * pctSec);
            burstHeal += NinjaFormulas.calculateBoostedHealAmount((float) (perSec * dur), hasSeiva, seivaPct, seivaCap);
        }
        row.efeitoCuraBurstHp = burstHeal;

        // Cura sustentada/s (Vigor Shinobi + Modo Ashura)
        double sustHps = 0.0D;
        if (data.hasPassive(PassiveRegistry.REGENERACAO_CELULAR)) {
            double per2s = maxHp * (cfg ? NarutoConfig.VIGOR_SHINOBI_REGEN_PERCENT_PER_2S.get() : 0.005D);
            sustHps += NinjaFormulas.calculateBoostedHealAmount((float) per2s, hasSeiva, seivaPct, seivaCap) / 2.0D;
        }
        if (data.hasSkill(SkillRegistry.SENJU_MODO_ASHURA)) {
            double ashPct = (cfg ? NarutoConfig.SENJU_ASHURA_HEAL_PERCENT_PER_SEC.get() : 0.5D) / 100.0D;
            double ashCap = cfg ? NarutoConfig.SENJU_ASHURA_MAX_HEAL_PER_SEC.get() : 4.0D;
            double perSec = Math.min(ashCap, maxHp * ashPct);
            sustHps += NinjaFormulas.calculateBoostedHealAmount((float) perSec, hasSeiva, seivaPct, seivaCap);
        }
        row.efeitoCuraSustHps = sustHps;

        // Mitigação condicional máxima (com teto 40% do mod)
        float stonePct = data.hasSkill(SkillRegistry.DOTON_ARMADURA_PEDRA) ? (cfg ? NarutoConfig.STONE_ARMOR_DMG_REDUCTION_PERCENT.get().floatValue() : 20.0F) : 0.0F;
        float instPct = data.hasPassive(PassiveRegistry.INSTINTO_SOBREVIVENCIA) ? (cfg ? NarutoConfig.INSTINTO_SOBREVIVENCIA_DMG_RED_PERCENT.get().floatValue() : 10.0F) : 0.0F;
        float ljPct = data.hasPassive(PassiveRegistry.UZUMAKI_LONGA_JORNADA) ? (cfg ? NarutoConfig.UZUMAKI_LONGA_JORNADA_MAX_PERCENT.get().floatValue() : 6.0F) : 0.0F;
        float vitSenjuPct = data.hasSkill(SkillRegistry.SENJU_VITALIDADE_FLORESTA) ? (cfg ? NarutoConfig.SENJU_VITALITY_DAMAGE_REDUCTION_PERCENT.get().floatValue() : 9.0F) : 0.0F;
        float ashuraPct = data.hasSkill(SkillRegistry.SENJU_MODO_ASHURA) ? (cfg ? NarutoConfig.SENJU_ASHURA_DAMAGE_REDUCTION_PERCENT.get().floatValue() : 10.0F) : 0.0F;
        float maxCondCap = cfg ? NarutoConfig.MAX_CONDITIONAL_DAMAGE_REDUCTION_PERCENT.get().floatValue() : 40.0F;
        float remainingAfterCond = NinjaFormulas.applyCappedConditionalDamageReductionWithCap(100.0F, maxCondCap, stonePct, instPct, ljPct, vitSenjuPct, ashuraPct);
        row.efeitoMitigacaoCondPct = Math.max(0.0D, 100.0D - remainingAfterCond);

        // Imunidade / anulação de dano
        double immuneS = 0.0D;
        if (data.hasSkill(SkillRegistry.HYUGA_KAITEN)) {
            immuneS = Math.max(immuneS, cfg ? NarutoConfig.KAITEN_IMMUNITY_SEC.get() : 0.8D);
        }
        if (data.hasSkill(SkillRegistry.UCHIHA_ESPELHO_CHAKRA)) {
            immuneS = Math.max(immuneS, cfg ? NarutoConfig.CHAKRA_MIRROR_DURATION_SEC.get() : 2.5D);
        }
        row.efeitoImunidadeS = immuneS;

        // Controles: Selos Aprimorados +20% duração para Uzumaki
        double ctrlMult = (data.hasPassive(PassiveRegistry.UZUMAKI_SELOS_APRIMORADOS))
            ? (1.0D + (cfg ? NarutoConfig.UZUMAKI_SELOS_APRIMORADOS_DURATION_BONUS_PERCENT.get() : 20.0D) / 100.0D)
            : 1.0D;

        double maxSlowPct = 0.0D;
        double maxSlowS = 0.0D;
        if (data.hasSkill(SkillRegistry.SUITON_BALA_AGUA)) {
            maxSlowPct = Math.max(maxSlowPct, 30.0D); // Slowness II vanilla (-30%)
            maxSlowS = Math.max(maxSlowS, ((cfg ? NarutoConfig.WATER_BALL_SLOW_TICKS.get() : 30) / 20.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.SUITON_DRAGAO_AGUA)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.WATER_DRAGON_SLOW_PERCENT.get() : 25.0D);
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.WATER_DRAGON_SLOW_SEC.get() : 2.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.DOTON_TREMOR)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.EARTH_TREMOR_SLOW_PERCENT.get() : 25.0D);
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.EARTH_TREMOR_SLOW_SEC.get() : 2.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.RAITON_DESCARGA_ESTATICA)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.LIGHTNING_DISCHARGE_SLOW_PERCENT.get() : 15.0D);
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.LIGHTNING_DISCHARGE_SLOW_SEC.get() : 1.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.UCHIHA_GENJUTSU_ILUSAO)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.GENJUTSU_ILUSAO_SLOW_PERCENT.get() : 20.0D);
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.GENJUTSU_ILUSAO_SLOW_SEC.get() : 3.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.UZUMAKI_CORRENTES)) {
            maxSlowPct = Math.max(maxSlowPct, 45.0D); // Slowness III vanilla (-45%)
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.UZUMAKI_CHAINS_DEBUFF_DURATION_SEC.get() : 4.5D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.UZUMAKI_SELO_CONTENCAO)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.UZUMAKI_SELO_CONTENCAO_SLOW_PERCENT.get() : 15.0D);
            maxSlowS = Math.max(maxSlowS, (cfg ? NarutoConfig.UZUMAKI_SELO_CONTENCAO_DURATION_SEC.get() : 4.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.SENJU_MOKUTON_RAIZES)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.SENJU_MOKUTON_RAIZES_SLOW_PERCENT.get() : 20.0D);
            maxSlowS = Math.max(maxSlowS, cfg ? NarutoConfig.SENJU_MOKUTON_RAIZES_SLOW_SEC.get() : 2.0D);
        }
        if (data.hasSkill(SkillRegistry.SENJU_MOKUTON_FLORESTA)) {
            maxSlowPct = Math.max(maxSlowPct, cfg ? NarutoConfig.SENJU_MOKUTON_FLORESTA_SLOW_PERCENT.get() : 25.0D);
            maxSlowS = Math.max(maxSlowS, cfg ? NarutoConfig.SENJU_MOKUTON_FLORESTA_DURATION_SEC.get() : 6.0D);
        }
        row.efeitoLentidaoPct = maxSlowPct;
        row.efeitoLentidaoS = maxSlowS;

        // Imobilização / Cegueira
        double imobS = 0.0D;
        if (data.hasSkill(SkillRegistry.SENJU_MOKUTON_RAIZES)) {
            imobS = Math.max(imobS, cfg ? NarutoConfig.SENJU_MOKUTON_RAIZES_ROOT_SEC.get() : 1.2D);
        }
        if (data.hasSkill(SkillRegistry.UZUMAKI_ANCORAGEM)) {
            imobS = Math.max(imobS, (cfg ? NarutoConfig.UZUMAKI_ANCORAGEM_DURATION_SEC.get() : 4.0D) * ctrlMult);
        }
        row.efeitoImobilizacaoS = imobS;

        // Selamento de habilidades / bloqueio de regen de chakra
        double sealS = 0.0D;
        if (data.hasSkill(SkillRegistry.UZUMAKI_SELO_CONTENCAO)) {
            sealS = Math.max(sealS, (cfg ? NarutoConfig.UZUMAKI_SELO_CONTENCAO_DURATION_SEC.get() : 4.0D) * ctrlMult);
        }
        if (data.hasSkill(SkillRegistry.HYUGA_PALMA_SELAMENTO)) {
            sealS = Math.max(sealS, cfg ? NarutoConfig.SEALING_PALM_REGEN_BLOCK_SEC.get() : 2.5D);
        }
        if (data.isByakuganActive()) {
            sealS = Math.max(sealS, cfg ? NarutoConfig.TENKETSU_SEAL_DURATION_SEC.get() : 1.4D);
        }
        row.efeitoSilencioSealS = sealS;
    }

    private static String joinSortedIds(java.util.Set<String> set) {
        if (set == null || set.isEmpty()) {
            return "nenhuma";
        }
        List<String> list = new ArrayList<>(set);
        Collections.sort(list);
        return String.join(";", list);
    }

    public static void writeCsv(List<ExportRow> rows, Path outPath) throws IOException {
        if (outPath.getParent() != null) {
            Files.createDirectories(outPath.getParent());
        }
        List<String> jutsuCols = rows.isEmpty()
            ? Collections.emptyList()
            : new ArrayList<>(rows.get(0).jutsuDanos.keySet());

        try (BufferedWriter w = Files.newBufferedWriter(outPath, StandardCharsets.UTF_8)) {
            List<String> headers = new ArrayList<>();
            Collections.addAll(headers,
                "pontos", "perfil", "cla", "modo_passivas", "equipamento",
                "passivas_ativas", "skills_desbloqueadas",
                "TP_em_stats", "TP_em_passivas", "TP_em_skills", "TP_total_build",
                "vit_bruto", "tai_bruto", "agi_bruto", "esp_bruto", "nin_bruto",
                "vit_efeito", "tai_efeito", "agi_efeito", "esp_efeito", "nin_efeito",
                "item_dano", "item_defesa",
                "vida", "defesa_X", "defesa_pct", "res_fisica_pct", "res_elemental_pct",
                "esquiva_pct", "esquiva_proj_pct", "cdr_pct", "vel_bonus_pct",
                "soco", "chakra_maximo", "regen", "regen_combate", "carga_C", "nin_mult"
            );
            headers.addAll(jutsuCols);
            Collections.addAll(headers,
                "DPS_rajada", "DPS_sust20", "DPS_sust60",
                "efeito_escudo_hp", "efeito_cura_burst_hp", "efeito_cura_sust_hps",
                "efeito_mitigacao_cond_pct", "efeito_imunidade_s",
                "efeito_lentidao_pct", "efeito_lentidao_s",
                "efeito_imobilizacao_s", "efeito_silencio_seal_s"
            );
            w.write(String.join(",", headers));
            w.newLine();

            for (ExportRow r : rows) {
                List<String> cols = new ArrayList<>();
                Collections.addAll(cols,
                    Integer.toString(r.pontos),
                    csvEscape(r.perfil),
                    csvEscape(r.cla),
                    csvEscape(r.modoPassivas),
                    csvEscape(r.equipamento),
                    csvEscape(r.passivasAtivas),
                    csvEscape(r.skillsDesbloqueadas),
                    Integer.toString(r.tpEmStats),
                    Integer.toString(r.tpEmPassivas),
                    Integer.toString(r.tpEmSkills),
                    Integer.toString(r.tpTotalBuild),
                    Integer.toString(r.vitBruto),
                    Integer.toString(r.taiBruto),
                    Integer.toString(r.agiBruto),
                    Integer.toString(r.espBruto),
                    Integer.toString(r.ninBruto),
                    Integer.toString(r.vitEfeito),
                    Integer.toString(r.taiEfeito),
                    Integer.toString(r.agiEfeito),
                    Integer.toString(r.espEfeito),
                    Integer.toString(r.ninEfeito),
                    Integer.toString(r.itemDano),
                    Integer.toString(r.itemDefesa),
                    fmt(r.vida),
                    fmt(r.defesaX),
                    fmt(r.defesaPct),
                    fmt(r.resFisicaPct),
                    fmt(r.resElementalPct),
                    fmt(r.esquivaPct),
                    fmt(r.esquivaProjPct),
                    fmt(r.cdrPct),
                    fmt(r.velBonusPct),
                    fmt(r.soco),
                    fmt(r.chakraMaximo),
                    fmt(r.regen),
                    fmt(r.regenCombate),
                    fmt(r.cargaC),
                    fmt(r.ninMult)
                );
                for (String jc : jutsuCols) {
                    cols.add(fmt(r.jutsuDanos.getOrDefault(jc, 0.0F)));
                }
                Collections.addAll(cols,
                    fmt(r.dpsRajada5s),
                    fmt(r.dpsSust20s),
                    fmt(r.dpsSust60s),
                    fmt(r.efeitoEscudoHp),
                    fmt(r.efeitoCuraBurstHp),
                    fmt(r.efeitoCuraSustHps),
                    fmt(r.efeitoMitigacaoCondPct),
                    fmt(r.efeitoImunidadeS),
                    fmt(r.efeitoLentidaoPct),
                    fmt(r.efeitoLentidaoS),
                    fmt(r.efeitoImobilizacaoS),
                    fmt(r.efeitoSilencioSealS)
                );
                w.write(String.join(",", cols));
                w.newLine();
            }
        }
    }

    private static String fmt(double val) {
        return String.format(Locale.ROOT, "%.4f", val);
    }

    private static String csvEscape(String s) {
        if (s == null) {
            return "";
        }
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
