package com.auromoria.naruto.core.passive;

import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaStat;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PassiveNode {
    private final String id;
    private final String name;
    private final String loreDescription;
    private final String effectSummary;
    private final String shortTag;
    private final int tpCost;
    private final String parentId;
    private final ClanType requiredClan;
    private final Map<NinjaStat, Integer> statRequirements;
    private final int uiX;
    private final int uiY;
    private final int color;

    public PassiveNode(
        String id,
        String name,
        String loreDescription,
        String effectSummary,
        String shortTag,
        int tpCost,
        String parentId,
        ClanType requiredClan,
        Map<NinjaStat, Integer> statRequirements,
        int uiX,
        int uiY,
        int color
    ) {
        this.id = id;
        this.name = name;
        this.loreDescription = loreDescription;
        this.effectSummary = effectSummary;
        this.shortTag = shortTag;
        this.tpCost = tpCost;
        this.parentId = parentId;
        this.requiredClan = requiredClan;
        this.statRequirements = statRequirements == null || statRequirements.isEmpty()
            ? Collections.emptyMap()
            : Collections.unmodifiableMap(new EnumMap<>(statRequirements));
        this.uiX = uiX;
        this.uiY = uiY;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLoreDescription() {
        return loreDescription;
    }

    public String getEffectSummary() {
        return effectSummary;
    }

    public String getShortTag() {
        return shortTag;
    }

    public int getTpCost() {
        return tpCost;
    }

    public String getParentId() {
        return parentId;
    }

    public ClanType getRequiredClan() {
        return requiredClan;
    }

    public Map<NinjaStat, Integer> getStatRequirements() {
        return statRequirements;
    }

    public int getUiX() {
        return uiX;
    }

    public int getUiY() {
        return uiY;
    }

    public int getColor() {
        return color;
    }

    public boolean hasParentUnlocked(INinjaData data) {
        return parentId == null || data.hasPassive(parentId);
    }

    public boolean meetsClanRequirement(INinjaData data) {
        return requiredClan == null || data.getClan() == requiredClan;
    }

    public boolean meetsStatRequirements(INinjaData data) {
        for (Map.Entry<NinjaStat, Integer> entry : statRequirements.entrySet()) {
            if (data.getEffectiveStat(entry.getKey()) < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    public boolean canUnlock(INinjaData data) {
        if (data == null || data.hasPassive(id)) {
            return false;
        }
        return data.getTpPoints() >= data.getEffectivePassiveTpCost(this)
            && hasParentUnlocked(data)
            && meetsClanRequirement(data)
            && meetsStatRequirements(data);
    }
}
