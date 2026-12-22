package com.auromoria.naruto.core;

import net.minecraft.nbt.CompoundNBT;

import java.util.Set;

public interface INinjaData {
    int getTpPoints();

    void setTpPoints(int amount);

    void addTpPoints(int amount);

    ClanType getClan();

    void setClan(ClanType clan);

    int switchClanAndRefundIncompatible(ClanType newClan);

    boolean hasChosenClan();

    void setHasChosenClan(boolean chosen);

    boolean isStarterTpGranted();

    void setStarterTpGranted(boolean granted);

    int getBaseStat(NinjaStat stat);

    void setBaseStat(NinjaStat stat, int value);

    int getEffectiveStat(NinjaStat stat);

    int getItemStatBonus(NinjaStat stat);

    int getEffectiveItemStatBonus(NinjaStat stat);

    int getStatWithItemBonus(NinjaStat stat);

    void setItemStatBonus(NinjaStat stat, int bonus);

    void clearItemStatBonuses();

    double getCurvedStat(NinjaStat stat);

    double getJutsuCostNinScaleK();

    int getClanOrFreeStatBonus(NinjaStat stat);

    int getFreeStatBonus(NinjaStat stat);

    int getFreeStatBonusPool();

    int getAllocatedFreeStatBonuses();

    int getUnspentFreeStatBonuses();

    int allocateFreeStatBonus(NinjaStat stat, int requestedAmount);

    void resetFreeStatBonuses();

    int getEffectivePassiveTpCost(com.auromoria.naruto.core.passive.PassiveNode node);

    int getEffectiveSkillTpCost(com.auromoria.naruto.core.skill.SkillNode node);

    int getTotalAllocatedStats();

    int getNextStatUpgradeCost();

    int upgradeStat(NinjaStat stat, int requestedAmount);

    void wipeStatsNoRefund();

    int resetStatsAndRefundTp();

    float getCurrentChakra();

    void setCurrentChakra(float value);

    void addChakra(float delta);

    boolean consumeChakra(float cost);

    float getMaxChakra();

    float getChakraRegenPerSecond();

    float getEffectiveChakraRegenPerSecond(long currentGameTime);

    boolean isInCombatRegenWindow(long currentGameTime);

    float getChakraChargePerSecond();

    float getChakraCostMultiplier();

    float getChakraControlCostMultiplier();

    boolean isChargeBlocked(long currentGameTime);

    void interruptChakraCharge(long currentGameTime, long blockTicks);

    void clearChargeInterrupt();

    float getConsecutiveCastCostMultiplier(long currentGameTime);

    void recordJutsuCast(long currentGameTime);

    void resetConsecutiveCastTracker();

    boolean isChargingChakra();

    void setChargingChakra(boolean charging);

    float getCurrentStamina();

    void setCurrentStamina(float value);

    void addStamina(float delta);

    float getMaxStamina();

    void consumeStamina(float cost, long currentGameTime);

    boolean isStaminaExhausted();

    void setStaminaExhausted(boolean exhausted);

    float getStaminaRegenPerSecond();

    boolean canRegenerateStamina(long currentGameTime);

    long getLastStaminaUseTick();

    boolean canConsumeMeleeStamina(long currentGameTime, int cooldownTicks);

    void recordMeleeStaminaUse(long currentGameTime);

    boolean tryConsumeJumpStamina(long currentGameTime, float cost);

    float getItemMaxStaminaBonus();

    void setItemMaxStaminaBonus(float bonus);

    void clearItemStaminaBonus();

    void ensureStaminaInitialized();

    void refillStamina();

    void resetStaminaTimers();

    boolean shouldSyncStamina();

    void markStaminaSynced();

    boolean isSharinganActive();

    void setSharinganActive(boolean active);

    long getSharinganExpireTick();

    void setSharinganExpireTick(long gameTime);

    boolean isByakuganActive();

    void setByakuganActive(boolean active);

    long getRasenganExpireTick();

    void setRasenganExpireTick(long gameTime);

    boolean isRasenganReady(long currentGameTime);

    boolean isStoneArmorActive();

    void setStoneArmorActive(boolean active);

    long getStoneArmorExpireTick();

    void setStoneArmorExpireTick(long gameTime);

    long getShunshinExpireTick();

    void setShunshinExpireTick(long gameTime);

    boolean isShunshinReady(long currentGameTime);

    long getChakraMirrorExpireTick();

    void setChakraMirrorExpireTick(long gameTime);

    boolean isChakraMirrorActive(long currentGameTime);

    boolean isAwakenedBloodActive(long currentGameTime);

    boolean canTriggerAwakenedBlood(long currentGameTime);

    void triggerAwakenedBlood(long currentGameTime, long durationTicks, long cooldownTicks);

    long getKaitenExpireTick();

    boolean isKaitenActive(long currentGameTime);

    boolean isKaitenVulnerable(long currentGameTime);

    void triggerKaiten(long currentGameTime, long immuneTicks, long vulnTicks);

    void clearKaitenState();

    boolean isPalmas64Active(long currentGameTime);

    void startPalmas64(long currentGameTime, long totalDurationTicks, int remainingHits, long nextHitTick, java.util.UUID targetUuid);

    int getPalmas64RemainingHits();

    long getPalmas64NextHitTick();

    long getPalmas64EndTick();

    java.util.UUID getPalmas64TargetUuid();

    void consumePalmas64Hit(long nextHitTick);

    void clearPalmas64();

    boolean isGentleStepActive(long currentGameTime);

    boolean canTriggerGentleStep(long currentGameTime);

    void triggerGentleStep(long currentGameTime, long durationTicks, long cooldownTicks);

    void clearGentleStep();

    long getGiantRasenganExpireTick();

    void setGiantRasenganExpireTick(long gameTime);

    boolean isGiantRasenganReady(long currentGameTime);

    long getUzumakiBreathExpireTick();

    void startUzumakiBreath(long currentGameTime, long durationTicks);

    boolean isUzumakiBreathActive(long currentGameTime);

    void clearUzumakiBreath();

    void markInCombat(long currentGameTime, long combatTimeoutTicks);

    long getLongaJornadaElapsedCombatTicks(long currentGameTime, long combatTimeoutTicks);

    float getLongaJornadaDamageReductionPercent(long currentGameTime);

    boolean isOutOfCombatFor(long currentGameTime, long requiredTicks);

    boolean isAshuraModeActive();

    void setAshuraModeActive(boolean active);

    float getMokutonShieldRemaining(long currentGameTime);

    long getMokutonShieldExpireTick();

    void activateMokutonShield(float amount, long expireTick);

    float consumeMokutonShield(float incomingDamage, long currentGameTime);

    void clearMokutonShield();

    boolean isWoodForestActive(long currentGameTime);

    long getWoodForestExpireTick();

    double getWoodForestX();

    double getWoodForestY();

    double getWoodForestZ();

    double getWoodForestRadius();

    void startWoodForest(double x, double y, double z, double radius, long expireTick);

    void clearWoodForest();

    float getEffectiveNinjutsuMultiplier(long currentGameTime);

    float getEffectivePassiveNinjutsuFlatMultiplier(long currentGameTime);

    double getDodgeChance(boolean isProjectileOrJutsu);

    boolean isSurvivalInstinctActive(long currentGameTime);

    boolean canTriggerSurvivalInstinct(long currentGameTime);

    void triggerSurvivalInstinct(long currentGameTime, long durationTicks, long cooldownTicks);

    long getCounterStrikeExpireTick();

    void setCounterStrikeExpireTick(long gameTime);

    boolean isCounterStrikeReady(long currentGameTime);

    int updateConstantPressureHit(java.util.UUID targetUuid, long currentGameTime, long windowTicks, int maxStacks);

    void resetCombatPassiveTimers();

    float getNinjutsuMultiplier();

    float getPassiveNinjutsuFlatMultiplier();

    double getMeleeDamageMultiplier();

    double getDamageReductionMultiplier();

    double getDefenseFactorX();

    double getDodgeChance();

    double getCooldownReduction();

    float getCooldownMultiplier();

    float getEffectiveCooldownMultiplierForSkill(String skillId);

    float getFallDamageMultiplier();

    float getElementalResistancePercent(NinjaElement element);

    float getBaseElementalResistancePercent(NinjaElement element);

    void setBaseElementalResistancePercent(NinjaElement element, float percent);

    float getElementalDamageBonusPercent(NinjaElement element);

    float getBaseElementalDamageBonusPercent(NinjaElement element);

    void setBaseElementalDamageBonusPercent(NinjaElement element, float percent);

    void setItemElementalResistanceBonus(NinjaElement element, float bonus);

    void setItemElementalDamageBonus(NinjaElement element, float bonus);

    void clearItemElementalBonuses();

    Set<String> getUnlockedSkills();

    boolean hasSkill(String skillId);

    boolean unlockSkill(String skillId);

    boolean purchaseSkill(String skillId);

    void wipeSkillsNoRefund();

    int resetSkillsAndRefundTp();

    String getSelectedSkillId();

    void setSelectedSkillId(String skillId);

    String cycleSelectedSkill(int direction);

    long getSkillCooldownUntil(String skillId);

    void setSkillCooldownUntil(String skillId, long gameTime);

    int getRemainingCooldownSeconds(String skillId, long currentGameTime);

    Set<String> getUnlockedPassives();

    boolean hasPassive(String passiveId);

    boolean unlockPassive(String passiveId);

    boolean purchasePassive(String passiveId);

    void wipePassivesNoRefund();

    int resetPassivesAndRefundTp();

    void resetAllProgress();

    CompoundNBT serializeNBT();

    void deserializeNBT(CompoundNBT nbt);

    void copyFrom(INinjaData other);
}
