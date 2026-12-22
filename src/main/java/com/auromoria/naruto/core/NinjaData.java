package com.auromoria.naruto.core;

import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.passive.PassiveNode;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class NinjaData implements INinjaData {
    private static final String KEY_TP = "TpPoints";
    private static final String KEY_CLAN = "Clan";
    private static final String KEY_CHOSEN_CLAN = "HasChosenClan";
    private static final String KEY_STARTER_TP = "StarterTpGranted";
    private static final String KEY_STATS = "Stats";
    private static final String KEY_CHAKRA = "CurrentChakra";
    private static final String KEY_SKILLS = "UnlockedSkills";
    private static final String KEY_SELECTED_SKILL = "SelectedSkill";
    private static final String KEY_PASSIVES = "UnlockedPassives";
    private static final String KEY_ELEM_RES = "ElementalResistances";
    private static final String KEY_ELEM_DMG = "ElementalDamageBonus";
    private static final String KEY_FREE_BONUSES = "SemClaFreeStats";
    private static final String KEY_PAID_SKILL_TP = "PaidSkillTp";
    private static final String KEY_PAID_PASSIVE_TP = "PaidPassiveTp";
    private static final String KEY_SHARINGAN_ACTIVE = "SharinganActive";
    private static final String KEY_BYAKUGAN_ACTIVE = "ByakuganActive";
    private static final String KEY_STAMINA = "CurrentStamina";
    private static final String KEY_STAMINA_EXHAUSTED = "StaminaExhausted";
    private static final String KEY_STAMINA_INITIALIZED = "StaminaInitialized";

    private int tpPoints = 0;
    private ClanType clan = ClanType.SEM_CLA;
    private boolean hasChosenClan = false;
    private boolean starterTpGranted = false;
    private final Map<NinjaStat, Integer> baseStats = new EnumMap<>(NinjaStat.class);
    private final Map<NinjaStat, Integer> semClaFreeBonuses = new EnumMap<>(NinjaStat.class);
    private float currentChakra = 100.0F;
    private boolean chargingChakra = false;
    private float currentStamina = NinjaFormulas.DEFAULT_BASE_MAX_STAMINA;
    private boolean staminaExhausted = false;
    private boolean staminaInitialized = false;
    private transient float itemMaxStaminaBonus = 0.0F;
    private transient long lastStaminaUseTick = -1_000_000L;
    private transient long lastMeleeStaminaTick = -1_000_000L;
    private transient long lastJumpStaminaTick = -1_000_000L;
    private transient float lastSyncedStamina = -1.0F;
    private transient boolean lastSyncedStaminaExhausted = false;
    private boolean sharinganActive = false;
    private long sharinganExpireTick = 0L;
    private boolean byakuganActive = false;
    private long rasenganExpireTick = 0L;
    private transient boolean stoneArmorActive = false;
    private transient long stoneArmorExpireTick = 0L;
    private transient long shunshinExpireTick = 0L;
    private transient long survivalInstinctExpireTick = 0L;
    private transient long survivalInstinctCdUntilTick = 0L;
    private transient long counterStrikeExpireTick = 0L;
    private transient long chakraMirrorExpireTick = 0L;
    private transient long awakenedBloodExpireTick = 0L;
    private transient long awakenedBloodCdUntilTick = 0L;
    private transient long kaitenExpireTick = 0L;
    private transient long kaitenVulnEndTick = 0L;
    private transient long palmas64EndTick = 0L;
    private transient long palmas64NextHitTick = 0L;
    private transient int palmas64RemainingHits = 0;
    private transient java.util.UUID palmas64TargetUuid = null;
    private transient long gentleStepExpireTick = 0L;
    private transient long gentleStepCdUntilTick = 0L;
    private transient long giantRasenganExpireTick = 0L;
    private transient long uzumakiBreathExpireTick = 0L;
    private transient long longaJornadaCombatStartTick = -1L;
    private transient long longaJornadaLastCombatTick = -1_000_000L;
    private transient boolean ashuraModeActive = false;
    private transient float mokutonShieldRemaining = 0.0F;
    private transient long mokutonShieldExpireTick = 0L;
    private transient long woodForestExpireTick = 0L;
    private transient double woodForestX = 0.0D;
    private transient double woodForestY = 0.0D;
    private transient double woodForestZ = 0.0D;
    private transient double woodForestRadius = 0.0D;
    private transient java.util.UUID constantPressureTargetUuid = null;
    private transient int constantPressureStacks = 0;
    private transient long constantPressureLastTick = -1_000_000L;
    private transient long lastJutsuCastTick = -1_000_000L;
    private transient int consecutiveJutsuCasts = 0;
    private transient long chargeBlockedUntilTick = 0L;
    private final Set<String> unlockedSkills = new HashSet<>();
    private final Map<String, Integer> paidSkillTp = new HashMap<>();
    private String selectedSkillId = "";
    private final Map<String, Long> skillCooldowns = new HashMap<>();
    private final Set<String> unlockedPassives = new HashSet<>();
    private final Map<String, Integer> paidPassiveTp = new HashMap<>();
    private final Map<NinjaElement, Float> baseElementalResistances = new EnumMap<>(NinjaElement.class);
    private final Map<NinjaElement, Float> baseElementalDamageBonus = new EnumMap<>(NinjaElement.class);
    private final Map<NinjaElement, Float> itemElementalResistances = new EnumMap<>(NinjaElement.class);
    private final Map<NinjaElement, Float> itemElementalDamageBonus = new EnumMap<>(NinjaElement.class);
    private transient final Map<NinjaStat, Integer> itemStatBonuses = new EnumMap<>(NinjaStat.class);

    public NinjaData() {
        for (NinjaStat stat : NinjaStat.values()) {
            baseStats.put(stat, 0);
            semClaFreeBonuses.put(stat, 0);
            itemStatBonuses.put(stat, 0);
        }
        for (NinjaElement element : NinjaElement.elementalValues()) {
            baseElementalResistances.put(element, 0.0F);
            baseElementalDamageBonus.put(element, 0.0F);
            itemElementalResistances.put(element, 0.0F);
            itemElementalDamageBonus.put(element, 0.0F);
        }
    }

    @Override
    public int getTpPoints() {
        return tpPoints;
    }

    @Override
    public void setTpPoints(int amount) {
        this.tpPoints = Math.max(0, amount);
    }

    @Override
    public void addTpPoints(int amount) {
        if (amount == 0) {
            return;
        }
        long next = (long) this.tpPoints + amount;
        this.tpPoints = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, next));
    }

    @Override
    public ClanType getClan() {
        return clan;
    }

    @Override
    public void setClan(ClanType clan) {
        ClanType next = clan == null ? ClanType.SEM_CLA : clan;
        if (this.clan != next) {
            resetFreeStatBonuses();
        }
        this.clan = next;
        if (this.clan != ClanType.UCHIHA) {
            this.sharinganActive = false;
            this.sharinganExpireTick = 0L;
        }
        if (this.clan != ClanType.HYUGA) {
            this.byakuganActive = false;
        }
        if (this.clan != ClanType.SENJU) {
            this.ashuraModeActive = false;
            this.mokutonShieldRemaining = 0.0F;
            this.mokutonShieldExpireTick = 0L;
            this.woodForestExpireTick = 0L;
        }
        clampChakra();
    }

    @Override
    public int switchClanAndRefundIncompatible(ClanType newClan) {
        ClanType targetClan = newClan == null ? ClanType.SEM_CLA : newClan;
        int refunded = 0;

        Iterator<String> passiveIt = unlockedPassives.iterator();
        while (passiveIt.hasNext()) {
            String passiveId = passiveIt.next();
            PassiveNode node = PassiveRegistry.get(passiveId);
            if (node != null && node.getRequiredClan() != null && node.getRequiredClan() != targetClan) {
                passiveIt.remove();
                refunded += paidPassiveTp.getOrDefault(passiveId, node.getTpCost());
                paidPassiveTp.remove(passiveId);
            }
        }

        Iterator<String> skillIt = unlockedSkills.iterator();
        while (skillIt.hasNext()) {
            String skillId = skillIt.next();
            SkillNode node = SkillRegistry.get(skillId);
            if (node != null && node.getRequiredClan() != null && node.getRequiredClan() != targetClan) {
                skillIt.remove();
                refunded += paidSkillTp.getOrDefault(skillId, node.getTpCost());
                paidSkillTp.remove(skillId);
            }
        }

        setClan(targetClan);
        if (!selectedSkillId.isEmpty()) {
            SkillNode selected = SkillRegistry.get(selectedSkillId);
            if (!hasSkill(selectedSkillId) || selected == null || !selected.isSelectable() || !selected.meetsClanRequirement(this)) {
                selectedSkillId = "";
            }
        }
        addTpPoints(refunded);
        clampChakra();
        return refunded;
    }

    @Override
    public boolean hasChosenClan() {
        return hasChosenClan;
    }

    @Override
    public void setHasChosenClan(boolean chosen) {
        this.hasChosenClan = chosen;
    }

    @Override
    public boolean isStarterTpGranted() {
        return starterTpGranted;
    }

    @Override
    public void setStarterTpGranted(boolean granted) {
        this.starterTpGranted = granted;
    }

    @Override
    public int getBaseStat(NinjaStat stat) {
        return baseStats.getOrDefault(stat, 0);
    }

    @Override
    public void setBaseStat(NinjaStat stat, int value) {
        int clamped = Math.max(0, Math.min(stat.getMaxBasePoints(), value));
        baseStats.put(stat, clamped);
        if (clan == ClanType.SEM_CLA && getAllocatedFreeStatBonuses() > getFreeStatBonusPool()) {
            resetFreeStatBonuses();
        }
        clampChakra();
    }

    @Override
    public int getEffectiveStat(NinjaStat stat) {
        return getBaseStat(stat) + getClanOrFreeStatBonus(stat);
    }

    @Override
    public int getItemStatBonus(NinjaStat stat) {
        return stat == null ? 0 : Math.max(0, itemStatBonuses.getOrDefault(stat, 0));
    }

    @Override
    public int getEffectiveItemStatBonus(NinjaStat stat) {
        if (stat == null) {
            return 0;
        }
        int rawBonus = getItemStatBonus(stat);
        if (rawBonus <= 0) {
            return 0;
        }
        int capPercent = getItemStatBonusCapPercent();
        if (capPercent <= 0) {
            return rawBonus;
        }
        int rawPoints = Math.max(0, getEffectiveStat(stat));
        int capMin = Math.max(0, getItemStatBonusCapMin());
        int pctCap = (int) Math.round(rawPoints * (capPercent / 100.0D));
        int effectiveCap = Math.max(capMin, pctCap);
        return Math.min(rawBonus, effectiveCap);
    }

    @Override
    public int getStatWithItemBonus(NinjaStat stat) {
        if (stat == null) {
            return 0;
        }
        return getEffectiveStat(stat) + getEffectiveItemStatBonus(stat);
    }

    @Override
    public void setItemStatBonus(NinjaStat stat, int bonus) {
        if (stat == null) {
            return;
        }
        itemStatBonuses.put(stat, Math.max(0, bonus));
        clampChakra();
    }

    @Override
    public void clearItemStatBonuses() {
        for (NinjaStat stat : NinjaStat.values()) {
            itemStatBonuses.put(stat, 0);
        }
        clampChakra();
    }

    @Override
    public double getCurvedStat(NinjaStat stat) {
        if (stat == null) {
            return 0.0D;
        }
        int totalEffective = getStatWithItemBonus(stat);
        if (stat == NinjaStat.AGILIDADE) {
            return totalEffective;
        }
        return NinjaFormulas.calculateCurvedStatPoints(totalEffective, getStatCurveScaleS(), getStatCurveCoefC());
    }

    @Override
    public double getJutsuCostNinScaleK() {
        return NarutoConfig.JUTSU_COST_NIN_SCALE_K.get();
    }

    @Override
    public int getClanOrFreeStatBonus(NinjaStat stat) {
        if (stat == null) {
            return 0;
        }
        if (clan == ClanType.SEM_CLA) {
            return getFreeStatBonus(stat);
        }
        return clan.getScaledStatBonus(stat, getTotalAllocatedStats(), getClanBonusBase(), getClanBonusPercent());
    }

    @Override
    public int getFreeStatBonus(NinjaStat stat) {
        return stat == null ? 0 : semClaFreeBonuses.getOrDefault(stat, 0);
    }

    @Override
    public int getFreeStatBonusPool() {
        if (clan != ClanType.SEM_CLA) {
            return 0;
        }
        return NinjaFormulas.calculateClanStatBonusPool(getTotalAllocatedStats(), getClanBonusBase(), getClanBonusPercent());
    }

    @Override
    public int getAllocatedFreeStatBonuses() {
        int sum = 0;
        for (NinjaStat stat : NinjaStat.values()) {
            sum += getFreeStatBonus(stat);
        }
        return sum;
    }

    @Override
    public int getUnspentFreeStatBonuses() {
        return Math.max(0, getFreeStatBonusPool() - getAllocatedFreeStatBonuses());
    }

    @Override
    public int allocateFreeStatBonus(NinjaStat stat, int requestedAmount) {
        if (stat == null || requestedAmount <= 0 || clan != ClanType.SEM_CLA) {
            return 0;
        }
        int available = getUnspentFreeStatBonuses();
        if (available <= 0) {
            return 0;
        }
        int currentFree = getFreeStatBonus(stat);
        int maxAllowed = Math.max(0, stat.getMaxBasePoints() - getBaseStat(stat) - currentFree);
        int add = Math.min(requestedAmount, Math.min(available, maxAllowed));
        if (add <= 0) {
            return 0;
        }
        semClaFreeBonuses.put(stat, currentFree + add);
        clampChakra();
        return add;
    }

    @Override
    public void resetFreeStatBonuses() {
        for (NinjaStat stat : NinjaStat.values()) {
            semClaFreeBonuses.put(stat, 0);
        }
        clampChakra();
    }

    @Override
    public int getEffectivePassiveTpCost(PassiveNode node) {
        if (node == null) {
            return 0;
        }
        return NinjaFormulas.calculateEffectiveNodeTpCost(
            node.getTpCost(),
            clan == ClanType.SEM_CLA,
            node.getRequiredClan() == null,
            getSemClaUniversalTpDiscount()
        );
    }

    @Override
    public int getEffectiveSkillTpCost(SkillNode node) {
        if (node == null) {
            return 0;
        }
        return NinjaFormulas.calculateEffectiveNodeTpCost(
            node.getTpCost(),
            clan == ClanType.SEM_CLA,
            node.getRequiredClan() == null,
            getSemClaUniversalTpDiscount()
        );
    }

    @Override
    public int getTotalAllocatedStats() {
        int total = 0;
        for (NinjaStat stat : NinjaStat.values()) {
            total += getBaseStat(stat);
        }
        return total;
    }

    @Override
    public int getNextStatUpgradeCost() {
        return getStatUpgradeCostForTotal(getTotalAllocatedStats());
    }

    @Override
    public int upgradeStat(NinjaStat stat, int requestedAmount) {
        if (requestedAmount <= 0) {
            return 0;
        }
        int upgraded = 0;
        int totalAllocated = getTotalAllocatedStats();
        for (int i = 0; i < requestedAmount; i++) {
            int current = getBaseStat(stat);
            if (current >= stat.getMaxBasePoints()) {
                break;
            }
            int cost = getStatUpgradeCostForTotal(totalAllocated);
            if (tpPoints < cost) {
                break;
            }
            tpPoints -= cost;
            baseStats.put(stat, current + 1);
            totalAllocated++;
            upgraded++;
        }
        clampChakra();
        return upgraded;
    }

    @Override
    public void wipeStatsNoRefund() {
        for (NinjaStat stat : NinjaStat.values()) {
            baseStats.put(stat, 0);
        }
        resetFreeStatBonuses();
        clampChakra();
    }

    @Override
    public int resetStatsAndRefundTp() {
        int refunded = NinjaFormulas.calculateTotalRefund(
            getTotalAllocatedStats(),
            getStatUpgradeCostBase(),
            getStatUpgradeCostInterval(),
            getStatUpgradeCostIncrease()
        );
        for (NinjaStat stat : NinjaStat.values()) {
            baseStats.put(stat, 0);
        }
        resetFreeStatBonuses();
        addTpPoints(refunded);
        clampChakra();
        return refunded;
    }

    protected int getStatUpgradeCostBase() {
        return NarutoConfig.STAT_COST_BASE.get();
    }

    protected int getStatUpgradeCostInterval() {
        return NarutoConfig.STAT_COST_STEP_INTERVAL.get();
    }

    protected int getStatUpgradeCostIncrease() {
        return NarutoConfig.STAT_COST_STEP_INCREASE.get();
    }

    protected int getStatUpgradeCostForTotal(int totalAllocated) {
        return NinjaFormulas.calculateUpgradeCost(
            totalAllocated,
            getStatUpgradeCostBase(),
            getStatUpgradeCostInterval(),
            getStatUpgradeCostIncrease()
        );
    }

    @Override
    public float getCurrentChakra() {
        return currentChakra;
    }

    @Override
    public void setCurrentChakra(float value) {
        this.currentChakra = Math.max(0.0F, Math.min(getMaxChakra(), value));
    }

    @Override
    public void addChakra(float delta) {
        setCurrentChakra(this.currentChakra + delta);
    }

    @Override
    public boolean consumeChakra(float baseCost) {
        float effectiveCost = Math.max(0.0F, baseCost * getChakraCostMultiplier());
        if (this.currentChakra + 0.001F < effectiveCost) {
            return false;
        }
        setCurrentChakra(this.currentChakra - effectiveCost);
        return true;
    }

    @Override
    public float getMaxChakra() {
        return NinjaFormulas.calculateMaxChakra(
            getCurvedStat(NinjaStat.ESPIRITO),
            getEspMaxChakraPerPoint(),
            hasPassive(PassiveRegistry.MOLDAGEM_BASICA),
            hasPassive(PassiveRegistry.RESERVA_PROFUNDA),
            hasPassive(PassiveRegistry.UZUMAKI_LACOS_VITAIS),
            hasPassive(PassiveRegistry.HYUGA_CHAKRA_REFINADO),
            getHyugaChakraRefinadoMaxCkPercent(),
            hasPassive(PassiveRegistry.UZUMAKI_CHAKRA_DENSO),
            getUzumakiChakraDensoMaxCkPercent()
        );
    }

    @Override
    public float getChakraRegenPerSecond() {
        float baseRegen = NinjaFormulas.calculateChakraRegenPerSecond(
            getCurvedStat(NinjaStat.ESPIRITO),
            hasPassive(PassiveRegistry.CONTROLE_REFINADO),
            getChakraRegenBase(),
            getChakraRegenPerEspirito(),
            getControleRefinadoRegenBonus()
        );
        if (hasPassive(PassiveRegistry.HYUGA_CHAKRA_REFINADO)) {
            baseRegen += getHyugaChakraRefinadoRegenBonus();
        }
        if (hasPassive(PassiveRegistry.UZUMAKI_CHAKRA_DENSO)) {
            baseRegen *= (1.0F + (getUzumakiChakraDensoRegenBonusPercent() / 100.0F));
        }
        return NinjaFormulas.applyLowChakraRegenBonus(
            baseRegen,
            currentChakra,
            getMaxChakra(),
            hasPassive(PassiveRegistry.RETORNO_CHAKRA),
            getRetornoChakraThresholdPercent(),
            getRetornoChakraRegenBonusPercent()
        );
    }

    @Override
    public boolean isInCombatRegenWindow(long currentGameTime) {
        long delayTicks = Math.round(getCombatRegenDelaySeconds() * 20.0D);
        return delayTicks > 0L
            && lastJutsuCastTick >= 0L
            && currentGameTime >= lastJutsuCastTick
            && (currentGameTime - lastJutsuCastTick) <= delayTicks;
    }

    @Override
    public float getEffectiveChakraRegenPerSecond(long currentGameTime) {
        return NinjaFormulas.calculateCombatChakraRegenPerSecond(
            getChakraRegenPerSecond(),
            isInCombatRegenWindow(currentGameTime),
            getCombatRegenMult()
        );
    }

    @Override
    public float getChakraChargePerSecond() {
        return NinjaFormulas.calculateChakraChargePerSecond(
            getCurvedStat(NinjaStat.ESPIRITO),
            hasPassive(PassiveRegistry.MOLDAGEM_BASICA),
            hasPassive(PassiveRegistry.CONCENTRACAO_SHINOBI),
            getChakraChargeBase(),
            getChakraChargePerEspirito(),
            getChargeRateMult()
        );
    }

    @Override
    public float getChakraCostMultiplier() {
        return NinjaFormulas.calculateChakraCostMultiplier(
            hasPassive(PassiveRegistry.CONTROLE_REFINADO),
            hasPassive(PassiveRegistry.MAESTRIA_ELEMENTAL),
            hasPassive(PassiveRegistry.HYUGA_FLUXO_TENKETSU)
        );
    }

    @Override
    public float getChakraControlCostMultiplier() {
        return NinjaFormulas.calculateChakraControlCostMultiplier(
            hasPassive(PassiveRegistry.RESPIRACAO_CONTROLADA),
            getRespiracaoControladaCostReductionPercent()
        );
    }

    @Override
    public boolean isChargeBlocked(long currentGameTime) {
        return currentGameTime < chargeBlockedUntilTick;
    }

    @Override
    public void interruptChakraCharge(long currentGameTime, long blockTicks) {
        this.chargingChakra = false;
        if (blockTicks > 0L) {
            this.chargeBlockedUntilTick = Math.max(this.chargeBlockedUntilTick, currentGameTime + blockTicks);
        }
    }

    @Override
    public void clearChargeInterrupt() {
        this.chargeBlockedUntilTick = 0L;
    }

    @Override
    public float getConsecutiveCastCostMultiplier(long currentGameTime) {
        if (!isConsecutiveCastPenaltyEnabled()) {
            return 1.0F;
        }
        long windowTicks = Math.max(1L, Math.round(getConsecutiveCastWindowSeconds() * 20.0D));
        int priorCasts = (lastJutsuCastTick >= 0L && (currentGameTime - lastJutsuCastTick) <= windowTicks)
            ? consecutiveJutsuCasts
            : 0;
        return NinjaFormulas.calculateConsecutiveCastMultiplier(priorCasts, true, getConsecutiveCastPenaltyPercent());
    }

    @Override
    public void recordJutsuCast(long currentGameTime) {
        if (isConsecutiveCastPenaltyEnabled()) {
            long windowTicks = Math.max(1L, Math.round(getConsecutiveCastWindowSeconds() * 20.0D));
            if (lastJutsuCastTick >= 0L && (currentGameTime - lastJutsuCastTick) <= windowTicks) {
                consecutiveJutsuCasts = Math.min(20, consecutiveJutsuCasts + 1);
            } else {
                consecutiveJutsuCasts = 1;
            }
        } else {
            consecutiveJutsuCasts = 0;
        }
        lastJutsuCastTick = currentGameTime;
    }

    @Override
    public void resetConsecutiveCastTracker() {
        lastJutsuCastTick = -1_000_000L;
        consecutiveJutsuCasts = 0;
        chargeBlockedUntilTick = 0L;
    }

    @Override
    public boolean isChargingChakra() {
        return chargingChakra;
    }

    @Override
    public void setChargingChakra(boolean charging) {
        this.chargingChakra = charging;
    }

    @Override
    public float getCurrentStamina() {
        return currentStamina;
    }

    @Override
    public void setCurrentStamina(float value) {
        float max = getMaxStamina();
        this.currentStamina = NinjaFormulas.clampStamina(value, max);
        this.staminaExhausted = NinjaFormulas.updateExhaustedState(
            this.currentStamina,
            this.staminaExhausted,
            max,
            getStaminaExhaustedRecoveryThreshold()
        );
        this.staminaInitialized = true;
    }

    @Override
    public void addStamina(float delta) {
        setCurrentStamina(this.currentStamina + delta);
    }

    @Override
    public float getMaxStamina() {
        return NinjaFormulas.calculateMaxStamina(
            getBaseMaxStamina(),
            getAttributeOrPassiveMaxStaminaBonus(),
            itemMaxStaminaBonus
        );
    }

    @Override
    public void consumeStamina(float cost, long currentGameTime) {
        this.lastStaminaUseTick = currentGameTime;
        if (cost > 0.0F) {
            setCurrentStamina(this.currentStamina - cost);
        } else {
            this.staminaInitialized = true;
        }
    }

    @Override
    public boolean isStaminaExhausted() {
        return staminaExhausted;
    }

    @Override
    public void setStaminaExhausted(boolean exhausted) {
        this.staminaExhausted = exhausted;
    }

    @Override
    public float getStaminaRegenPerSecond() {
        return NinjaFormulas.calculateStaminaRegenPerSecond(
            getBaseStaminaRegenPerSec(),
            getStaminaRegenBonusPercent(),
            getStaminaRegenFlatBonus()
        );
    }

    @Override
    public boolean canRegenerateStamina(long currentGameTime) {
        return NinjaFormulas.canRegenerateStamina(
            currentGameTime,
            lastStaminaUseTick,
            getStaminaRegenDelaySeconds()
        );
    }

    @Override
    public long getLastStaminaUseTick() {
        return lastStaminaUseTick;
    }

    @Override
    public boolean canConsumeMeleeStamina(long currentGameTime, int cooldownTicks) {
        if (lastMeleeStaminaTick < 0L || currentGameTime < lastMeleeStaminaTick) {
            return true;
        }
        return (currentGameTime - lastMeleeStaminaTick) >= Math.max(0, cooldownTicks);
    }

    @Override
    public void recordMeleeStaminaUse(long currentGameTime) {
        this.lastMeleeStaminaTick = currentGameTime;
    }

    @Override
    public boolean tryConsumeJumpStamina(long currentGameTime, float cost) {
        if (currentGameTime == lastJumpStaminaTick) {
            return false;
        }
        this.lastJumpStaminaTick = currentGameTime;
        consumeStamina(cost, currentGameTime);
        return true;
    }

    @Override
    public float getItemMaxStaminaBonus() {
        return itemMaxStaminaBonus;
    }

    @Override
    public void setItemMaxStaminaBonus(float bonus) {
        this.itemMaxStaminaBonus = Float.isFinite(bonus) ? bonus : 0.0F;
        clampStamina();
    }

    @Override
    public void clearItemStaminaBonus() {
        this.itemMaxStaminaBonus = 0.0F;
        clampStamina();
    }

    @Override
    public void ensureStaminaInitialized() {
        if (!staminaInitialized) {
            this.currentStamina = getMaxStamina();
            this.staminaExhausted = false;
            this.staminaInitialized = true;
        }
    }

    @Override
    public void refillStamina() {
        this.currentStamina = getMaxStamina();
        this.staminaExhausted = false;
        this.staminaInitialized = true;
        resetStaminaTimers();
    }

    @Override
    public void resetStaminaTimers() {
        this.lastStaminaUseTick = -1_000_000L;
        this.lastMeleeStaminaTick = -1_000_000L;
        this.lastJumpStaminaTick = -1_000_000L;
    }

    @Override
    public boolean shouldSyncStamina() {
        float max = getMaxStamina();
        if (lastSyncedStamina < 0.0F) {
            return true;
        }
        if (staminaExhausted != lastSyncedStaminaExhausted) {
            return true;
        }
        if (currentStamina <= 0.0F && lastSyncedStamina > 0.0F) {
            return true;
        }
        if (currentStamina >= max && lastSyncedStamina < max) {
            return true;
        }
        return Math.abs(currentStamina - lastSyncedStamina) >= 0.45F;
    }

    @Override
    public void markStaminaSynced() {
        this.lastSyncedStamina = this.currentStamina;
        this.lastSyncedStaminaExhausted = this.staminaExhausted;
    }

    @Override
    public boolean isSharinganActive() {
        return sharinganActive;
    }

    @Override
    public void setSharinganActive(boolean active) {
        this.sharinganActive = active;
        if (!active) {
            this.sharinganExpireTick = 0L;
        }
    }

    @Override
    public long getSharinganExpireTick() {
        return sharinganExpireTick;
    }

    @Override
    public void setSharinganExpireTick(long gameTime) {
        this.sharinganExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public boolean isByakuganActive() {
        return byakuganActive;
    }

    @Override
    public void setByakuganActive(boolean active) {
        this.byakuganActive = active;
    }

    @Override
    public long getRasenganExpireTick() {
        return rasenganExpireTick;
    }

    @Override
    public void setRasenganExpireTick(long gameTime) {
        this.rasenganExpireTick = gameTime;
    }

    @Override
    public boolean isRasenganReady(long currentGameTime) {
        return rasenganExpireTick > currentGameTime;
    }

    @Override
    public boolean isStoneArmorActive() {
        return stoneArmorActive;
    }

    @Override
    public void setStoneArmorActive(boolean active) {
        this.stoneArmorActive = active;
        if (!active) {
            this.stoneArmorExpireTick = 0L;
        }
    }

    @Override
    public long getStoneArmorExpireTick() {
        return stoneArmorExpireTick;
    }

    @Override
    public void setStoneArmorExpireTick(long gameTime) {
        this.stoneArmorExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public long getShunshinExpireTick() {
        return shunshinExpireTick;
    }

    @Override
    public void setShunshinExpireTick(long gameTime) {
        this.shunshinExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public boolean isShunshinReady(long currentGameTime) {
        return shunshinExpireTick > currentGameTime;
    }

    @Override
    public boolean isSurvivalInstinctActive(long currentGameTime) {
        return survivalInstinctExpireTick > currentGameTime;
    }

    @Override
    public boolean canTriggerSurvivalInstinct(long currentGameTime) {
        return currentGameTime >= survivalInstinctCdUntilTick;
    }

    @Override
    public void triggerSurvivalInstinct(long currentGameTime, long durationTicks, long cooldownTicks) {
        this.survivalInstinctExpireTick = currentGameTime + Math.max(1L, durationTicks);
        this.survivalInstinctCdUntilTick = currentGameTime + Math.max(1L, cooldownTicks);
    }

    @Override
    public long getCounterStrikeExpireTick() {
        return counterStrikeExpireTick;
    }

    @Override
    public void setCounterStrikeExpireTick(long gameTime) {
        this.counterStrikeExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public boolean isCounterStrikeReady(long currentGameTime) {
        return counterStrikeExpireTick > currentGameTime;
    }

    @Override
    public int updateConstantPressureHit(java.util.UUID targetUuid, long currentGameTime, long windowTicks, int maxStacks) {
        if (targetUuid == null) {
            this.constantPressureTargetUuid = null;
            this.constantPressureStacks = 0;
            this.constantPressureLastTick = currentGameTime;
            return 0;
        }
        if (targetUuid.equals(this.constantPressureTargetUuid)
            && currentGameTime >= this.constantPressureLastTick
            && (currentGameTime - this.constantPressureLastTick) <= windowTicks) {
            this.constantPressureStacks = Math.min(Math.max(0, maxStacks), this.constantPressureStacks + 1);
        } else {
            this.constantPressureTargetUuid = targetUuid;
            this.constantPressureStacks = 0;
        }
        this.constantPressureLastTick = currentGameTime;
        return this.constantPressureStacks;
    }

    @Override
    public void resetCombatPassiveTimers() {
        this.survivalInstinctExpireTick = 0L;
        this.survivalInstinctCdUntilTick = 0L;
        this.counterStrikeExpireTick = 0L;
        this.chakraMirrorExpireTick = 0L;
        this.awakenedBloodExpireTick = 0L;
        this.awakenedBloodCdUntilTick = 0L;
        this.kaitenExpireTick = 0L;
        this.kaitenVulnEndTick = 0L;
        this.palmas64EndTick = 0L;
        this.palmas64NextHitTick = 0L;
        this.palmas64RemainingHits = 0;
        this.palmas64TargetUuid = null;
        this.gentleStepExpireTick = 0L;
        this.gentleStepCdUntilTick = 0L;
        this.giantRasenganExpireTick = 0L;
        this.uzumakiBreathExpireTick = 0L;
        this.longaJornadaCombatStartTick = -1L;
        this.longaJornadaLastCombatTick = -1_000_000L;
        this.ashuraModeActive = false;
        this.mokutonShieldRemaining = 0.0F;
        this.mokutonShieldExpireTick = 0L;
        this.woodForestExpireTick = 0L;
        this.constantPressureTargetUuid = null;
        this.constantPressureStacks = 0;
        this.constantPressureLastTick = -1_000_000L;
    }

    @Override
    public long getGiantRasenganExpireTick() {
        return giantRasenganExpireTick;
    }

    @Override
    public void setGiantRasenganExpireTick(long gameTime) {
        this.giantRasenganExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public boolean isGiantRasenganReady(long currentGameTime) {
        return giantRasenganExpireTick > currentGameTime;
    }

    @Override
    public long getUzumakiBreathExpireTick() {
        return uzumakiBreathExpireTick;
    }

    @Override
    public void startUzumakiBreath(long currentGameTime, long durationTicks) {
        this.uzumakiBreathExpireTick = currentGameTime + Math.max(1L, durationTicks);
    }

    @Override
    public boolean isUzumakiBreathActive(long currentGameTime) {
        return uzumakiBreathExpireTick > currentGameTime;
    }

    @Override
    public void clearUzumakiBreath() {
        this.uzumakiBreathExpireTick = 0L;
    }

    @Override
    public void markInCombat(long currentGameTime, long combatTimeoutTicks) {
        if (longaJornadaCombatStartTick < 0L
            || currentGameTime < longaJornadaLastCombatTick
            || (currentGameTime - longaJornadaLastCombatTick) > Math.max(1L, combatTimeoutTicks)) {
            this.longaJornadaCombatStartTick = currentGameTime;
        }
        this.longaJornadaLastCombatTick = currentGameTime;
    }

    @Override
    public long getLongaJornadaElapsedCombatTicks(long currentGameTime, long combatTimeoutTicks) {
        if (longaJornadaCombatStartTick < 0L
            || currentGameTime < longaJornadaLastCombatTick
            || (currentGameTime - longaJornadaLastCombatTick) > Math.max(1L, combatTimeoutTicks)) {
            return 0L;
        }
        return Math.max(0L, currentGameTime - longaJornadaCombatStartTick);
    }

    @Override
    public float getLongaJornadaDamageReductionPercent(long currentGameTime) {
        if (!hasPassive(PassiveRegistry.UZUMAKI_LONGA_JORNADA)) {
            return 0.0F;
        }
        long timeoutTicks = Math.max(20L, Math.round(getUzumakiLongaJornadaTimeoutSec() * 20.0D));
        long elapsed = getLongaJornadaElapsedCombatTicks(currentGameTime, timeoutTicks);
        return NinjaFormulas.calculateLongaJornadaDamageReductionPercent(
            elapsed,
            true,
            getUzumakiLongaJornadaDelaySec(),
            getUzumakiLongaJornadaStepSec(),
            getUzumakiLongaJornadaStepPercent(),
            getUzumakiLongaJornadaMaxPercent()
        );
    }

    @Override
    public boolean isOutOfCombatFor(long currentGameTime, long requiredTicks) {
        if (longaJornadaLastCombatTick < 0L || currentGameTime < longaJornadaLastCombatTick) {
            return true;
        }
        return (currentGameTime - longaJornadaLastCombatTick) >= Math.max(0L, requiredTicks);
    }

    @Override
    public boolean isAshuraModeActive() {
        return ashuraModeActive;
    }

    @Override
    public void setAshuraModeActive(boolean active) {
        this.ashuraModeActive = active;
    }

    @Override
    public float getMokutonShieldRemaining(long currentGameTime) {
        return mokutonShieldExpireTick > currentGameTime ? Math.max(0.0F, mokutonShieldRemaining) : 0.0F;
    }

    @Override
    public long getMokutonShieldExpireTick() {
        return mokutonShieldExpireTick;
    }

    @Override
    public void activateMokutonShield(float amount, long expireTick) {
        this.mokutonShieldRemaining = Math.max(0.0F, amount);
        this.mokutonShieldExpireTick = Math.max(0L, expireTick);
    }

    @Override
    public float consumeMokutonShield(float incomingDamage, long currentGameTime) {
        if (incomingDamage <= 0.0F || mokutonShieldExpireTick <= currentGameTime || mokutonShieldRemaining <= 0.0F) {
            return 0.0F;
        }
        float absorbed = Math.min(mokutonShieldRemaining, incomingDamage);
        mokutonShieldRemaining = Math.max(0.0F, mokutonShieldRemaining - absorbed);
        if (mokutonShieldRemaining <= 0.001F) {
            clearMokutonShield();
        }
        return absorbed;
    }

    @Override
    public void clearMokutonShield() {
        this.mokutonShieldRemaining = 0.0F;
        this.mokutonShieldExpireTick = 0L;
    }

    @Override
    public boolean isWoodForestActive(long currentGameTime) {
        return woodForestExpireTick > currentGameTime;
    }

    @Override
    public long getWoodForestExpireTick() {
        return woodForestExpireTick;
    }

    @Override
    public double getWoodForestX() {
        return woodForestX;
    }

    @Override
    public double getWoodForestY() {
        return woodForestY;
    }

    @Override
    public double getWoodForestZ() {
        return woodForestZ;
    }

    @Override
    public double getWoodForestRadius() {
        return woodForestRadius;
    }

    @Override
    public void startWoodForest(double x, double y, double z, double radius, long expireTick) {
        this.woodForestX = x;
        this.woodForestY = y;
        this.woodForestZ = z;
        this.woodForestRadius = Math.max(0.5D, radius);
        this.woodForestExpireTick = Math.max(0L, expireTick);
    }

    @Override
    public void clearWoodForest() {
        this.woodForestExpireTick = 0L;
    }

    @Override
    public long getKaitenExpireTick() {
        return kaitenExpireTick;
    }

    @Override
    public boolean isKaitenActive(long currentGameTime) {
        return kaitenExpireTick > currentGameTime;
    }

    @Override
    public boolean isKaitenVulnerable(long currentGameTime) {
        return kaitenVulnEndTick > currentGameTime && currentGameTime >= kaitenExpireTick;
    }

    @Override
    public void triggerKaiten(long currentGameTime, long immuneTicks, long vulnTicks) {
        long safeImmune = Math.max(1L, immuneTicks);
        this.kaitenExpireTick = currentGameTime + safeImmune;
        this.kaitenVulnEndTick = this.kaitenExpireTick + Math.max(0L, vulnTicks);
    }

    @Override
    public void clearKaitenState() {
        this.kaitenExpireTick = 0L;
        this.kaitenVulnEndTick = 0L;
    }

    @Override
    public boolean isPalmas64Active(long currentGameTime) {
        return palmas64EndTick > currentGameTime;
    }

    @Override
    public void startPalmas64(long currentGameTime, long totalDurationTicks, int remainingHits, long nextHitTick, java.util.UUID targetUuid) {
        this.palmas64EndTick = currentGameTime + Math.max(1L, totalDurationTicks);
        this.palmas64RemainingHits = Math.max(0, remainingHits);
        this.palmas64NextHitTick = nextHitTick;
        this.palmas64TargetUuid = targetUuid;
    }

    @Override
    public int getPalmas64RemainingHits() {
        return palmas64RemainingHits;
    }

    @Override
    public long getPalmas64NextHitTick() {
        return palmas64NextHitTick;
    }

    @Override
    public long getPalmas64EndTick() {
        return palmas64EndTick;
    }

    @Override
    public java.util.UUID getPalmas64TargetUuid() {
        return palmas64TargetUuid;
    }

    @Override
    public void consumePalmas64Hit(long nextHitTick) {
        if (this.palmas64RemainingHits > 0) {
            this.palmas64RemainingHits--;
        }
        this.palmas64NextHitTick = nextHitTick;
    }

    @Override
    public void clearPalmas64() {
        this.palmas64EndTick = 0L;
        this.palmas64NextHitTick = 0L;
        this.palmas64RemainingHits = 0;
        this.palmas64TargetUuid = null;
    }

    @Override
    public boolean isGentleStepActive(long currentGameTime) {
        return gentleStepExpireTick > currentGameTime;
    }

    @Override
    public boolean canTriggerGentleStep(long currentGameTime) {
        return currentGameTime >= gentleStepCdUntilTick;
    }

    @Override
    public void triggerGentleStep(long currentGameTime, long durationTicks, long cooldownTicks) {
        this.gentleStepExpireTick = currentGameTime + Math.max(1L, durationTicks);
        this.gentleStepCdUntilTick = currentGameTime + Math.max(1L, cooldownTicks);
    }

    @Override
    public void clearGentleStep() {
        this.gentleStepExpireTick = 0L;
    }

    @Override
    public long getChakraMirrorExpireTick() {
        return chakraMirrorExpireTick;
    }

    @Override
    public void setChakraMirrorExpireTick(long gameTime) {
        this.chakraMirrorExpireTick = Math.max(0L, gameTime);
    }

    @Override
    public boolean isChakraMirrorActive(long currentGameTime) {
        return chakraMirrorExpireTick > currentGameTime;
    }

    @Override
    public boolean isAwakenedBloodActive(long currentGameTime) {
        return awakenedBloodExpireTick > currentGameTime;
    }

    @Override
    public boolean canTriggerAwakenedBlood(long currentGameTime) {
        return currentGameTime >= awakenedBloodCdUntilTick;
    }

    @Override
    public void triggerAwakenedBlood(long currentGameTime, long durationTicks, long cooldownTicks) {
        this.awakenedBloodExpireTick = currentGameTime + Math.max(1L, durationTicks);
        this.awakenedBloodCdUntilTick = currentGameTime + Math.max(1L, cooldownTicks);
    }

    @Override
    public float getPassiveNinjutsuFlatMultiplier() {
        return NinjaFormulas.calculatePassiveNinjutsuFlatMultiplier(
            hasPassive(PassiveRegistry.SELO_RAPIDO), getSeloRapidoNinjutsuBonus(),
            hasPassive(PassiveRegistry.MAESTRIA_ELEMENTAL), getMaestriaElementalNinjutsuBonus(),
            hasPassive(PassiveRegistry.FLUXO_CHAKRA_ARMA), getFluxoArmaNinjutsuBonus(),
            hasPassive(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ), getUchihaInstintoNinjutsuBonus(),
            sharinganActive, getSharinganNinjutsuBonus()
        );
    }

    @Override
    public float getEffectivePassiveNinjutsuFlatMultiplier(long currentGameTime) {
        float flat = getPassiveNinjutsuFlatMultiplier();
        if (isAwakenedBloodActive(currentGameTime)) {
            flat *= (1.0F + (getSangueDespertoNinBonusPercent() / 100.0F));
        }
        return flat;
    }

    @Override
    public float getNinjutsuMultiplier() {
        float mult = NinjaFormulas.calculateNinjutsuMultiplier(
            getCurvedStat(NinjaStat.NINJUTSU),
            getNinjutsuMultiplierPerPoint(),
            hasPassive(PassiveRegistry.SELO_RAPIDO), getSeloRapidoNinjutsuBonus(),
            hasPassive(PassiveRegistry.MAESTRIA_ELEMENTAL), getMaestriaElementalNinjutsuBonus(),
            hasPassive(PassiveRegistry.FLUXO_CHAKRA_ARMA), getFluxoArmaNinjutsuBonus(),
            hasPassive(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ), getUchihaInstintoNinjutsuBonus(),
            sharinganActive, getSharinganNinjutsuBonus()
        );
        if (sharinganActive && hasSkill(SkillRegistry.UCHIHA_SHARINGAN_2)) {
            mult += getSharingan2NinjutsuMultAdd();
        }
        return mult;
    }

    @Override
    public float getEffectiveNinjutsuMultiplier(long currentGameTime) {
        float mult = getNinjutsuMultiplier();
        if (isAwakenedBloodActive(currentGameTime)) {
            mult *= (1.0F + (getSangueDespertoNinBonusPercent() / 100.0F));
        }
        return mult;
    }

    @Override
    public double getMeleeDamageMultiplier() {
        return NinjaFormulas.calculateMeleeDamageMultiplier(
            hasPassive(PassiveRegistry.FORCA_EXPLOSIVA),
            hasPassive(PassiveRegistry.FLUXO_CHAKRA_ARMA),
            hasPassive(PassiveRegistry.HYUGA_FLUXO_TENKETSU),
            byakuganActive,
            getByakuganMeleeBonus()
        );
    }

    @Override
    public double getDefenseFactorX() {
        return NinjaFormulas.calculateDefenseFactorX(
            getCurvedStat(NinjaStat.VITALIDADE),
            getVitalidadeDefenseCoef(),
            hasPassive(PassiveRegistry.CORPO_CALEJADO),
            getCorpoCalejadoDefenseX(),
            hasPassive(PassiveRegistry.SENJU_HERANCA_ASHURA),
            getSenjuHerancaDefenseX()
        );
    }

    @Override
    public double getDamageReductionMultiplier() {
        return NinjaFormulas.calculateDamageReductionMultiplier(
            getCurvedStat(NinjaStat.VITALIDADE),
            getVitalidadeDefenseCoef(),
            hasPassive(PassiveRegistry.CORPO_CALEJADO),
            getCorpoCalejadoDefenseX(),
            hasPassive(PassiveRegistry.SENJU_HERANCA_ASHURA),
            getSenjuHerancaDefenseX()
        );
    }

    @Override
    public double getDodgeChance() {
        return getDodgeChance(false);
    }

    @Override
    public double getDodgeChance(boolean isProjectileOrJutsu) {
        return NinjaFormulas.calculateDodgeChance(
            getStatWithItemBonus(NinjaStat.AGILIDADE),
            getAgiDodgeAsymptote(),
            getAgiDodgeHalfScale(),
            getMaxDodgeChance(),
            hasPassive(PassiveRegistry.REFLEXO_ANBU),
            getReflexoAnbuDodgeBonus(),
            hasPassive(PassiveRegistry.UCHIHA_OLHO_PERSPICAZ),
            getUchihaInstintoDodgeBonus(),
            sharinganActive,
            getSharinganDodgeBonus(),
            isProjectileOrJutsu,
            sharinganActive && hasSkill(SkillRegistry.UCHIHA_SHARINGAN_2),
            getSharingan2ProjectileDodgeBonus(),
            hasPassive(PassiveRegistry.UCHIHA_OLHOS_LEEM),
            getUchihaOlhosLeemDodgeBonus(),
            getMaxProjectileJutsuDodgeChance(),
            byakuganActive && hasPassive(PassiveRegistry.HYUGA_POSTURA_GENTIL),
            getHyugaPosturaGentilMeleeDodgeBonus()
        );
    }

    @Override
    public double getCooldownReduction() {
        return NinjaFormulas.calculateCooldownReduction(
            getStatWithItemBonus(NinjaStat.AGILIDADE),
            getAgiCdrMax(),
            getAgiCdrHalfScale()
        );
    }

    @Override
    public float getCooldownMultiplier() {
        return NinjaFormulas.calculateCooldownMultiplier(
            getStatWithItemBonus(NinjaStat.AGILIDADE),
            getAgiCdrMax(),
            getAgiCdrHalfScale()
        );
    }

    @Override
    public float getEffectiveCooldownMultiplierForSkill(String skillId) {
        float base = getCooldownMultiplier();
        if (hasPassive(PassiveRegistry.UZUMAKI_MESTRE_SELOS) && SkillRegistry.isControlSkill(skillId)) {
            base *= NinjaFormulas.calculateControlCooldownMultiplier(true, getUzumakiMestreSelosCdReductionPercent());
        }
        return Math.max(0.15F, base);
    }

    @Override
    public float getFallDamageMultiplier() {
        return NinjaFormulas.calculateFallDamageMultiplier(hasPassive(PassiveRegistry.PASSO_SILENCIOSO));
    }

    protected int getClanBonusBase() { return NarutoConfig.CLAN_STAT_BONUS_BASE.get(); }
    protected double getClanBonusPercent() { return NarutoConfig.CLAN_STAT_BONUS_PERCENT.get(); }
    protected double getSemClaUniversalTpDiscount() { return NarutoConfig.SEM_CLA_UNIVERSAL_TP_DISCOUNT.get(); }
    protected double getStatCurveScaleS() { return NarutoConfig.STAT_CURVE_SCALE_S.get(); }
    protected double getStatCurveCoefC() { return NarutoConfig.STAT_CURVE_COEF_C.get(); }
    protected boolean isConsecutiveCastPenaltyEnabled() { return NarutoConfig.CONSECUTIVE_CAST_PENALTY_ENABLED.get(); }
    protected float getConsecutiveCastPenaltyPercent() { return NarutoConfig.CONSECUTIVE_CAST_PENALTY_PERCENT.get().floatValue(); }
    protected double getConsecutiveCastWindowSeconds() { return NarutoConfig.CONSECUTIVE_CAST_WINDOW_SEC.get(); }
    protected float getEspMaxChakraPerPoint() { return NarutoConfig.ESP_MAX_CHAKRA_PER_POINT.get().floatValue(); }
    protected float getCombatRegenMult() { return NarutoConfig.COMBAT_REGEN_MULT.get().floatValue(); }
    protected double getCombatRegenDelaySeconds() { return NarutoConfig.COMBAT_REGEN_DELAY_SECONDS.get(); }
    protected float getChargeRateMult() { return NarutoConfig.CHARGE_RATE_MULT.get().floatValue(); }
    protected float getChakraRegenBase() { return NarutoConfig.CHAKRA_REGEN_BASE.get().floatValue(); }
    protected float getChakraRegenPerEspirito() { return NarutoConfig.CHAKRA_REGEN_PER_ESPIRITO.get().floatValue(); }
    protected float getControleRefinadoRegenBonus() { return NarutoConfig.CONTROLE_REFINADO_REGEN_BONUS.get().floatValue(); }
    protected float getChakraChargeBase() { return NarutoConfig.CHAKRA_CHARGE_BASE.get().floatValue(); }
    protected float getChakraChargePerEspirito() { return NarutoConfig.CHAKRA_CHARGE_PER_ESPIRITO.get().floatValue(); }
    protected float getNinjutsuMultiplierPerPoint() { return NarutoConfig.NINJUTSU_MULTIPLIER_PER_POINT.get().floatValue(); }
    protected float getSeloRapidoNinjutsuBonus() { return NarutoConfig.SELO_RAPIDO_NINJUTSU_BONUS.get().floatValue(); }
    protected float getMaestriaElementalNinjutsuBonus() { return NarutoConfig.MAESTRIA_ELEMENTAL_NINJUTSU_BONUS.get().floatValue(); }
    protected float getFluxoArmaNinjutsuBonus() { return NarutoConfig.FLUXO_ARMA_NINJUTSU_BONUS.get().floatValue(); }
    protected float getUchihaInstintoNinjutsuBonus() { return NarutoConfig.UCHIHA_INSTINTO_NINJUTSU_BONUS.get().floatValue(); }
    protected float getSharinganNinjutsuBonus() { return NarutoConfig.SHARINGAN_NINJUTSU_BONUS.get().floatValue(); }
    protected double getByakuganMeleeBonus() { return NarutoConfig.BYAKUGAN_MELEE_BONUS.get(); }
    protected double getVitalidadeDefenseCoef() { return NarutoConfig.VITALIDADE_DEFENSE_COEF.get(); }
    protected double getCorpoCalejadoDefenseX() { return NarutoConfig.CORPO_CALEJADO_DEFENSE_X.get(); }
    protected double getSenjuHerancaDefenseX() { return NarutoConfig.SENJU_HERANCA_DEFENSE_X.get(); }
    protected double getAgiDodgeAsymptote() { return NarutoConfig.AGI_DODGE_ASYMPTOTE.get(); }
    protected double getAgiDodgeHalfScale() { return NarutoConfig.AGI_DODGE_HALF_SCALE.get(); }
    protected double getMaxDodgeChance() { return NarutoConfig.MAX_DODGE_CHANCE.get(); }
    protected double getReflexoAnbuDodgeBonus() { return NarutoConfig.REFLEXO_ANBU_DODGE_BONUS.get(); }
    protected double getUchihaInstintoDodgeBonus() { return NarutoConfig.UCHIHA_INSTINTO_DODGE_BONUS.get(); }
    protected double getSharinganDodgeBonus() { return NarutoConfig.SHARINGAN_DODGE_BONUS.get(); }
    protected float getSharingan2NinjutsuMultAdd() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SHARINGAN_2_NINJUTSU_MULT_ADD.get().floatValue() : 0.10F;
    }
    protected double getSharingan2ProjectileDodgeBonus() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SHARINGAN_2_PROJECTILE_DODGE_BONUS.get() : 0.08D;
    }
    protected double getUchihaOlhosLeemDodgeBonus() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_OLHOS_LEEM_DODGE_BONUS.get() : 0.06D;
    }
    protected double getMaxProjectileJutsuDodgeChance() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.MAX_PROJECTILE_JUTSU_DODGE_CHANCE.get() : NinjaFormulas.DEFAULT_MAX_PROJ_JUTSU_DODGE_CHANCE;
    }
    protected float getSangueDespertoNinBonusPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_SANGUE_DESPERTO_NIN_MULT_BONUS_PERCENT.get().floatValue() : 12.0F;
    }
    protected float getChakraDoFogoDamageBonusPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_CHAKRA_FOGO_DAMAGE_BONUS_PERCENT.get().floatValue() : 8.0F;
    }
    protected float getAfinidadeRaitonDamageBonusPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_AFINIDADE_RAITON_DAMAGE_BONUS_PERCENT.get().floatValue() : 10.0F;
    }
    protected float getAfinidadeKatonRaitonResPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UCHIHA_AFINIDADE_KATON_RAITON_RES_PERCENT.get().floatValue() : 10.0F;
    }
    protected float getHyugaChakraRefinadoMaxCkPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.HYUGA_CHAKRA_REFINADO_MAX_CK_PERCENT.get().floatValue() : 10.0F;
    }
    protected float getHyugaChakraRefinadoRegenBonus() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.HYUGA_CHAKRA_REFINADO_REGEN_BONUS.get().floatValue() : 0.8F;
    }
    protected double getHyugaPosturaGentilMeleeDodgeBonus() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.HYUGA_POSTURA_GENTIL_MELEE_DODGE_BONUS.get() : 0.08D;
    }
    protected float getUzumakiChakraDensoMaxCkPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_CHAKRA_DENSO_MAX_CK_PERCENT.get().floatValue() : 10.0F;
    }
    protected float getUzumakiChakraDensoRegenBonusPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_CHAKRA_DENSO_REGEN_BONUS_PERCENT.get().floatValue() : 20.0F;
    }
    protected float getUzumakiVontadePhysicalResPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_VONTADE_PHYSICAL_RES_PERCENT.get().floatValue() : 4.0F;
    }
    protected float getSenjuFibraMadeiraPhysicalResPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.SENJU_FIBRA_MADEIRA_PHYSICAL_RES_PERCENT.get().floatValue() : 6.0F;
    }
    protected float getUzumakiMestreSelosCdReductionPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_MESTRE_SELOS_CD_REDUCTION_PERCENT.get().floatValue() : 15.0F;
    }
    protected double getUzumakiLongaJornadaDelaySec() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_LONGA_JORNADA_DELAY_SEC.get() : 10.0D;
    }
    protected double getUzumakiLongaJornadaStepSec() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_LONGA_JORNADA_STEP_SEC.get() : 5.0D;
    }
    protected double getUzumakiLongaJornadaStepPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_LONGA_JORNADA_STEP_PERCENT.get() : 1.0D;
    }
    protected double getUzumakiLongaJornadaMaxPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_LONGA_JORNADA_MAX_PERCENT.get() : 6.0D;
    }
    protected double getUzumakiLongaJornadaTimeoutSec() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.UZUMAKI_LONGA_JORNADA_COMBAT_TIMEOUT_SEC.get() : 10.0D;
    }
    protected double getAgiCdrMax() { return NarutoConfig.AGI_CDR_MAX.get(); }
    protected double getAgiCdrHalfScale() { return NarutoConfig.AGI_CDR_HALF_SCALE.get(); }
    protected int getItemStatBonusCapPercent() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.ITEM_STAT_BONUS_CAP_PERCENT.get() : 0;
    }
    protected int getItemStatBonusCapMin() {
        return NarutoConfig.SPEC.isLoaded() ? NarutoConfig.ITEM_STAT_BONUS_CAP_MIN.get() : 20;
    }

    protected float getMaxElementalResistanceCap() {
        return NarutoConfig.PLAYER_MAX_ELEMENTAL_RESISTANCE.get().floatValue();
    }

    protected float getStoneArmorPhysicalResPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.STONE_ARMOR_PHYSICAL_RES_PERCENT.get().floatValue()
            : 10.0F;
    }

    protected float getPeleDePedraPhysicalResPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.PELE_DE_PEDRA_PHYSICAL_RES_PERCENT.get().floatValue()
            : 4.0F;
    }

    protected float getVeuChakraElementalResPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.VEU_CHAKRA_ELEMENTAL_RES_PERCENT.get().floatValue()
            : 8.0F;
    }

    protected float getFocoElementalDamageBonusPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.FOCO_ELEMENTAL_DAMAGE_BONUS_PERCENT.get().floatValue()
            : 6.0F;
    }

    protected float getRetornoChakraThresholdPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.RETORNO_CHAKRA_THRESHOLD_PERCENT.get().floatValue()
            : 25.0F;
    }

    protected float getRetornoChakraRegenBonusPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.RETORNO_CHAKRA_REGEN_BONUS_PERCENT.get().floatValue()
            : 30.0F;
    }

    protected float getRespiracaoControladaCostReductionPercent() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.RESPIRACAO_CONTROLADA_COST_REDUCTION_PERCENT.get().floatValue()
            : 30.0F;
    }

    protected float getBaseMaxStamina() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.STAMINA_BASE_MAX.get().floatValue()
            : NinjaFormulas.DEFAULT_BASE_MAX_STAMINA;
    }

    protected float getBaseStaminaRegenPerSec() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.STAMINA_REGEN_PER_SEC.get().floatValue()
            : NinjaFormulas.DEFAULT_STAMINA_REGEN_PER_SEC;
    }

    protected double getStaminaRegenDelaySeconds() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.STAMINA_REGEN_DELAY_SECONDS.get()
            : NinjaFormulas.DEFAULT_STAMINA_REGEN_DELAY_SEC;
    }

    protected float getStaminaExhaustedRecoveryThreshold() {
        return NarutoConfig.SPEC.isLoaded()
            ? NarutoConfig.STAMINA_EXHAUSTED_RECOVERY_THRESHOLD.get().floatValue()
            : NinjaFormulas.DEFAULT_STAMINA_EXHAUSTED_THRESHOLD;
    }

    /**
     * Ganchos preparados para futuras integrações de stamina (atributos, passivas, equipamentos).
     */
    protected float getAttributeOrPassiveMaxStaminaBonus() {
        return 0.0F;
    }

    protected float getStaminaRegenBonusPercent() {
        return 0.0F;
    }

    protected float getStaminaRegenFlatBonus() {
        return 0.0F;
    }

    /**
     * Gancho para passivas ou buffs concederem resistência elemental/física.
     */
    protected float getPassiveElementalResistanceBonus(NinjaElement element) {
        float bonus = 0.0F;
        if (element == NinjaElement.FISICO) {
            if (stoneArmorActive) {
                bonus += getStoneArmorPhysicalResPercent();
            }
            if (hasPassive(PassiveRegistry.PELE_DE_PEDRA)) {
                bonus += getPeleDePedraPhysicalResPercent();
            }
            if (hasPassive(PassiveRegistry.UZUMAKI_VONTADE_INABALAVEL)) {
                bonus += getUzumakiVontadePhysicalResPercent();
            }
            if (hasPassive(PassiveRegistry.SENJU_FIBRA_MADEIRA)) {
                bonus += getSenjuFibraMadeiraPhysicalResPercent();
            }
        } else if (element != null && element.isCombatType() && hasPassive(PassiveRegistry.VEU_CHAKRA_ELEMENTAL)) {
            bonus += getVeuChakraElementalResPercent();
        }
        if ((element == NinjaElement.KATON || element == NinjaElement.RAITON)
            && hasPassive(PassiveRegistry.UCHIHA_AFINIDADE_FOGO_RAIO)) {
            bonus += getAfinidadeKatonRaitonResPercent();
        }
        return bonus;
    }

    /**
     * Gancho para passivas concederem bônus de dano elemental/físico.
     */
    protected float getPassiveElementalDamageBonus(NinjaElement element) {
        if (element == null || !element.isCombatType() || element == NinjaElement.FISICO) {
            return 0.0F;
        }
        float bonus = 0.0F;
        if (hasPassive(PassiveRegistry.FOCO_ELEMENTAL)) {
            bonus += getFocoElementalDamageBonusPercent();
        }
        if (element == NinjaElement.KATON && hasPassive(PassiveRegistry.UCHIHA_CHAKRA_FOGO)) {
            bonus += getChakraDoFogoDamageBonusPercent();
        }
        if (element == NinjaElement.RAITON && hasPassive(PassiveRegistry.UCHIHA_AFINIDADE_FOGO_RAIO)) {
            bonus += getAfinidadeRaitonDamageBonusPercent();
        }
        return bonus;
    }

    @Override
    public float getElementalResistancePercent(NinjaElement element) {
        if (element == null || !element.isCombatType()) {
            return 0.0F;
        }
        float total = baseElementalResistances.getOrDefault(element, 0.0F)
            + getPassiveElementalResistanceBonus(element)
            + itemElementalResistances.getOrDefault(element, 0.0F);
        return NinjaFormulas.clampPlayerElementalResistance(total, getMaxElementalResistanceCap());
    }

    @Override
    public float getBaseElementalResistancePercent(NinjaElement element) {
        if (element == null || !element.isCombatType()) {
            return 0.0F;
        }
        return baseElementalResistances.getOrDefault(element, 0.0F);
    }

    @Override
    public void setBaseElementalResistancePercent(NinjaElement element, float percent) {
        if (element == null || !element.isCombatType()) {
            return;
        }
        baseElementalResistances.put(element, Math.max(-100.0F, Math.min(100.0F, percent)));
    }

    @Override
    public float getElementalDamageBonusPercent(NinjaElement element) {
        if (element == null || !element.isCombatType()) {
            return 0.0F;
        }
        float total = baseElementalDamageBonus.getOrDefault(element, 0.0F)
            + getPassiveElementalDamageBonus(element)
            + itemElementalDamageBonus.getOrDefault(element, 0.0F);
        return Math.max(-100.0F, Math.min(1000.0F, total));
    }

    @Override
    public float getBaseElementalDamageBonusPercent(NinjaElement element) {
        if (element == null || !element.isCombatType()) {
            return 0.0F;
        }
        return baseElementalDamageBonus.getOrDefault(element, 0.0F);
    }

    @Override
    public void setBaseElementalDamageBonusPercent(NinjaElement element, float percent) {
        if (element == null || !element.isCombatType()) {
            return;
        }
        baseElementalDamageBonus.put(element, Math.max(-100.0F, Math.min(1000.0F, percent)));
    }

    @Override
    public void setItemElementalResistanceBonus(NinjaElement element, float bonus) {
        if (element == null || !element.isCombatType()) {
            return;
        }
        itemElementalResistances.put(element, bonus);
    }

    @Override
    public void setItemElementalDamageBonus(NinjaElement element, float bonus) {
        if (element == null || !element.isCombatType()) {
            return;
        }
        itemElementalDamageBonus.put(element, bonus);
    }

    @Override
    public void clearItemElementalBonuses() {
        for (NinjaElement element : NinjaElement.elementalValues()) {
            itemElementalResistances.put(element, 0.0F);
            itemElementalDamageBonus.put(element, 0.0F);
        }
    }

    @Override
    public Set<String> getUnlockedSkills() {
        return Collections.unmodifiableSet(unlockedSkills);
    }

    @Override
    public boolean hasSkill(String skillId) {
        return unlockedSkills.contains(skillId);
    }

    @Override
    public boolean unlockSkill(String skillId) {
        if (skillId == null || skillId.trim().isEmpty()) {
            return false;
        }
        String clean = skillId.trim();
        SkillNode node = SkillRegistry.get(clean);
        if (node == null) {
            return false;
        }
        boolean added = unlockedSkills.add(clean);
        if (node.isSelectable() && (selectedSkillId.isEmpty() || !hasSkill(selectedSkillId))) {
            selectedSkillId = clean;
        }
        return added;
    }

    @Override
    public boolean purchaseSkill(String skillId) {
        SkillNode node = SkillRegistry.get(skillId);
        if (node == null || !node.canUnlock(this)) {
            return false;
        }
        int cost = getEffectiveSkillTpCost(node);
        this.tpPoints -= cost;
        this.paidSkillTp.put(node.getId(), cost);
        unlockSkill(node.getId());
        return true;
    }

    @Override
    public void wipeSkillsNoRefund() {
        unlockedSkills.clear();
        paidSkillTp.clear();
        selectedSkillId = "";
        sharinganActive = false;
        sharinganExpireTick = 0L;
        byakuganActive = false;
        rasenganExpireTick = 0L;
        stoneArmorActive = false;
        stoneArmorExpireTick = 0L;
        shunshinExpireTick = 0L;
        chakraMirrorExpireTick = 0L;
        giantRasenganExpireTick = 0L;
        uzumakiBreathExpireTick = 0L;
        ashuraModeActive = false;
        clearMokutonShield();
        clearWoodForest();
        clearKaitenState();
        clearPalmas64();
        skillCooldowns.clear();
    }

    @Override
    public int resetSkillsAndRefundTp() {
        int refunded = 0;
        for (String id : unlockedSkills) {
            SkillNode node = SkillRegistry.get(id);
            if (node != null) {
                refunded += paidSkillTp.getOrDefault(id, node.getTpCost());
            }
        }
        unlockedSkills.clear();
        paidSkillTp.clear();
        selectedSkillId = "";
        sharinganActive = false;
        sharinganExpireTick = 0L;
        byakuganActive = false;
        rasenganExpireTick = 0L;
        stoneArmorActive = false;
        stoneArmorExpireTick = 0L;
        shunshinExpireTick = 0L;
        chakraMirrorExpireTick = 0L;
        giantRasenganExpireTick = 0L;
        uzumakiBreathExpireTick = 0L;
        ashuraModeActive = false;
        clearMokutonShield();
        clearWoodForest();
        clearKaitenState();
        clearPalmas64();
        skillCooldowns.clear();
        addTpPoints(refunded);
        return refunded;
    }

    @Override
    public String getSelectedSkillId() {
        return selectedSkillId;
    }

    @Override
    public void setSelectedSkillId(String skillId) {
        if (skillId == null || skillId.isEmpty()) {
            this.selectedSkillId = "";
            return;
        }
        SkillNode node = SkillRegistry.get(skillId);
        if (node != null && node.isSelectable() && hasSkill(skillId)) {
            this.selectedSkillId = skillId;
        }
    }

    @Override
    public String cycleSelectedSkill(int direction) {
        List<String> selectable = new ArrayList<>();
        for (SkillNode node : SkillRegistry.allSelectable()) {
            if (hasSkill(node.getId()) && node.meetsClanRequirement(this)) {
                selectable.add(node.getId());
            }
        }
        if (selectable.isEmpty()) {
            selectedSkillId = "";
            return "";
        }
        int step = direction < 0 ? -1 : 1;
        int idx = selectable.indexOf(selectedSkillId);
        int nextIdx;
        if (idx < 0) {
            nextIdx = step < 0 ? selectable.size() - 1 : 0;
        } else {
            nextIdx = (idx + step + selectable.size()) % selectable.size();
        }
        selectedSkillId = selectable.get(nextIdx);
        return selectedSkillId;
    }

    @Override
    public long getSkillCooldownUntil(String skillId) {
        return skillCooldowns.getOrDefault(skillId, 0L);
    }

    @Override
    public void setSkillCooldownUntil(String skillId, long gameTime) {
        if (gameTime <= 0L) {
            skillCooldowns.remove(skillId);
        } else {
            skillCooldowns.put(skillId, gameTime);
        }
    }

    @Override
    public int getRemainingCooldownSeconds(String skillId, long currentGameTime) {
        long until = getSkillCooldownUntil(skillId);
        if (until <= currentGameTime) {
            return 0;
        }
        return (int) Math.ceil((until - currentGameTime) / 20.0D);
    }

    @Override
    public Set<String> getUnlockedPassives() {
        return Collections.unmodifiableSet(unlockedPassives);
    }

    @Override
    public boolean hasPassive(String passiveId) {
        return unlockedPassives.contains(passiveId);
    }

    @Override
    public boolean unlockPassive(String passiveId) {
        if (passiveId == null || passiveId.trim().isEmpty()) {
            return false;
        }
        String clean = passiveId.trim();
        if (PassiveRegistry.get(clean) == null) {
            return false;
        }
        boolean added = unlockedPassives.add(clean);
        clampChakra();
        return added;
    }

    @Override
    public boolean purchasePassive(String passiveId) {
        PassiveNode node = PassiveRegistry.get(passiveId);
        if (node == null || !node.canUnlock(this)) {
            return false;
        }
        int cost = getEffectivePassiveTpCost(node);
        this.tpPoints -= cost;
        this.paidPassiveTp.put(node.getId(), cost);
        this.unlockedPassives.add(node.getId());
        clampChakra();
        return true;
    }

    @Override
    public void wipePassivesNoRefund() {
        unlockedPassives.clear();
        paidPassiveTp.clear();
        resetCombatPassiveTimers();
        clampChakra();
    }

    @Override
    public int resetPassivesAndRefundTp() {
        int refunded = 0;
        for (String id : unlockedPassives) {
            PassiveNode node = PassiveRegistry.get(id);
            if (node != null) {
                refunded += paidPassiveTp.getOrDefault(id, node.getTpCost());
            }
        }
        unlockedPassives.clear();
        paidPassiveTp.clear();
        resetCombatPassiveTimers();
        addTpPoints(refunded);
        clampChakra();
        return refunded;
    }

    @Override
    public void resetAllProgress() {
        this.tpPoints = 0;
        this.clan = ClanType.SEM_CLA;
        this.hasChosenClan = false;
        this.chargingChakra = false;
        wipeStatsNoRefund();
        wipeSkillsNoRefund();
        wipePassivesNoRefund();
        for (NinjaElement element : NinjaElement.elementalValues()) {
            baseElementalResistances.put(element, 0.0F);
            baseElementalDamageBonus.put(element, 0.0F);
            itemElementalResistances.put(element, 0.0F);
            itemElementalDamageBonus.put(element, 0.0F);
        }
        for (NinjaStat stat : NinjaStat.values()) {
            itemStatBonuses.put(stat, 0);
        }
        this.currentChakra = getMaxChakra();
        clearItemStaminaBonus();
        refillStamina();
    }

    private void clampChakra() {
        this.currentChakra = Math.max(0.0F, Math.min(getMaxChakra(), this.currentChakra));
    }

    private void clampStamina() {
        float max = getMaxStamina();
        this.currentStamina = NinjaFormulas.clampStamina(this.currentStamina, max);
        this.staminaExhausted = NinjaFormulas.updateExhaustedState(
            this.currentStamina,
            this.staminaExhausted,
            max,
            getStaminaExhaustedRecoveryThreshold()
        );
    }

    @Override
    public CompoundNBT serializeNBT() {
        CompoundNBT nbt = new CompoundNBT();
        nbt.putInt(KEY_TP, tpPoints);
        nbt.putString(KEY_CLAN, clan.getId());
        nbt.putBoolean(KEY_CHOSEN_CLAN, hasChosenClan);
        nbt.putBoolean(KEY_STARTER_TP, starterTpGranted);
        nbt.putFloat(KEY_CHAKRA, currentChakra);
        nbt.putFloat(KEY_STAMINA, currentStamina);
        nbt.putBoolean(KEY_STAMINA_EXHAUSTED, staminaExhausted);
        nbt.putBoolean(KEY_STAMINA_INITIALIZED, staminaInitialized);

        CompoundNBT statsNbt = new CompoundNBT();
        for (NinjaStat stat : NinjaStat.values()) {
            statsNbt.putInt(stat.getId(), getBaseStat(stat));
        }
        nbt.put(KEY_STATS, statsNbt);

        CompoundNBT freeNbt = new CompoundNBT();
        for (NinjaStat stat : NinjaStat.values()) {
            freeNbt.putInt(stat.getId(), getFreeStatBonus(stat));
        }
        nbt.put(KEY_FREE_BONUSES, freeNbt);

        nbt.put(KEY_SKILLS, writeStringSet(unlockedSkills));
        nbt.put(KEY_PAID_SKILL_TP, writePaidTpMap(paidSkillTp));
        nbt.putString(KEY_SELECTED_SKILL, selectedSkillId);
        nbt.putBoolean(KEY_SHARINGAN_ACTIVE, sharinganActive);
        nbt.putBoolean(KEY_BYAKUGAN_ACTIVE, byakuganActive);
        nbt.put(KEY_PASSIVES, writeStringSet(unlockedPassives));
        nbt.put(KEY_PAID_PASSIVE_TP, writePaidTpMap(paidPassiveTp));

        CompoundNBT resNbt = new CompoundNBT();
        CompoundNBT dmgNbt = new CompoundNBT();
        for (NinjaElement element : NinjaElement.elementalValues()) {
            resNbt.putFloat(element.getId(), baseElementalResistances.getOrDefault(element, 0.0F));
            dmgNbt.putFloat(element.getId(), baseElementalDamageBonus.getOrDefault(element, 0.0F));
        }
        nbt.put(KEY_ELEM_RES, resNbt);
        nbt.put(KEY_ELEM_DMG, dmgNbt);
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundNBT nbt) {
        if (nbt == null) {
            return;
        }
        this.tpPoints = Math.max(0, nbt.getInt(KEY_TP));
        this.clan = ClanType.byId(nbt.getString(KEY_CLAN));
        this.hasChosenClan = nbt.getBoolean(KEY_CHOSEN_CLAN);
        this.starterTpGranted = nbt.getBoolean(KEY_STARTER_TP);

        CompoundNBT statsNbt = nbt.getCompound(KEY_STATS);
        for (NinjaStat stat : NinjaStat.values()) {
            int val = Math.max(0, Math.min(stat.getMaxBasePoints(), statsNbt.getInt(stat.getId())));
            baseStats.put(stat, val);
        }

        CompoundNBT freeNbt = nbt.getCompound(KEY_FREE_BONUSES);
        for (NinjaStat stat : NinjaStat.values()) {
            int val = Math.max(0, Math.min(stat.getMaxBasePoints(), freeNbt.getInt(stat.getId())));
            semClaFreeBonuses.put(stat, val);
        }

        readStringSet(nbt.getList(KEY_SKILLS, Constants.NBT.TAG_STRING), unlockedSkills);
        readPaidTpMap(nbt.getCompound(KEY_PAID_SKILL_TP), paidSkillTp);
        String savedSelected = nbt.getString(KEY_SELECTED_SKILL);
        SkillNode savedNode = SkillRegistry.get(savedSelected);
        this.selectedSkillId = (unlockedSkills.contains(savedSelected) && savedNode != null && savedNode.isSelectable())
            ? savedSelected
            : "";
        SkillNode sharinganNode = SkillRegistry.get(SkillRegistry.UCHIHA_SHARINGAN);
        this.sharinganActive = nbt.getBoolean(KEY_SHARINGAN_ACTIVE)
            && sharinganNode != null
            && unlockedSkills.contains(SkillRegistry.UCHIHA_SHARINGAN)
            && sharinganNode.meetsClanRequirement(this);
        this.sharinganExpireTick = 0L;
        SkillNode byakuganNode = SkillRegistry.get(SkillRegistry.HYUGA_BYAKUGAN);
        this.byakuganActive = nbt.getBoolean(KEY_BYAKUGAN_ACTIVE)
            && byakuganNode != null
            && unlockedSkills.contains(SkillRegistry.HYUGA_BYAKUGAN)
            && byakuganNode.meetsClanRequirement(this);
        readStringSet(nbt.getList(KEY_PASSIVES, Constants.NBT.TAG_STRING), unlockedPassives);
        readPaidTpMap(nbt.getCompound(KEY_PAID_PASSIVE_TP), paidPassiveTp);

        CompoundNBT resNbt = nbt.getCompound(KEY_ELEM_RES);
        CompoundNBT dmgNbt = nbt.getCompound(KEY_ELEM_DMG);
        for (NinjaElement element : NinjaElement.elementalValues()) {
            setBaseElementalResistancePercent(element, resNbt.getFloat(element.getId()));
            setBaseElementalDamageBonusPercent(element, dmgNbt.getFloat(element.getId()));
        }

        for (NinjaStat stat : NinjaStat.values()) {
            itemStatBonuses.put(stat, 0);
        }

        this.currentChakra = nbt.contains(KEY_CHAKRA) ? nbt.getFloat(KEY_CHAKRA) : getMaxChakra();
        clampChakra();

        this.itemMaxStaminaBonus = 0.0F;
        boolean hasSavedStamina = nbt.contains(KEY_STAMINA)
            && (!nbt.contains(KEY_STAMINA_INITIALIZED) || nbt.getBoolean(KEY_STAMINA_INITIALIZED));
        if (hasSavedStamina) {
            this.currentStamina = nbt.getFloat(KEY_STAMINA);
            this.staminaExhausted = nbt.getBoolean(KEY_STAMINA_EXHAUSTED);
            this.staminaInitialized = true;
            clampStamina();
        } else {
            this.currentStamina = getMaxStamina();
            this.staminaExhausted = false;
            this.staminaInitialized = nbt.contains(KEY_STAMINA_INITIALIZED) && nbt.getBoolean(KEY_STAMINA_INITIALIZED);
        }
    }

    @Override
    public void copyFrom(INinjaData other) {
        if (other != null) {
            deserializeNBT(other.serializeNBT());
        }
    }

    private static ListNBT writeStringSet(Set<String> set) {
        ListNBT list = new ListNBT();
        for (String s : set) {
            list.add(StringNBT.valueOf(s));
        }
        return list;
    }

    private static void readStringSet(ListNBT list, Set<String> target) {
        target.clear();
        for (int i = 0; i < list.size(); i++) {
            String value = list.getString(i);
            if (!value.isEmpty()) {
                target.add(value);
            }
        }
    }

    private static CompoundNBT writePaidTpMap(Map<String, Integer> map) {
        CompoundNBT nbt = new CompoundNBT();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            nbt.putInt(entry.getKey(), entry.getValue());
        }
        return nbt;
    }

    private static void readPaidTpMap(CompoundNBT nbt, Map<String, Integer> target) {
        target.clear();
        for (String key : nbt.getAllKeys()) {
            int val = nbt.getInt(key);
            if (val > 0) {
                target.put(key, val);
            }
        }
    }
}
