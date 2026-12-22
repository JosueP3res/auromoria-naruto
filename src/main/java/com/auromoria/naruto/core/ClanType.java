package com.auromoria.naruto.core;

import com.auromoria.naruto.config.NarutoConfig;

import java.util.EnumMap;
import java.util.Map;

public enum ClanType {
    SEM_CLA(
        "sem_cla",
        "Ninja Comum (Sem Clã)",
        "Versatilidade pura: pontos bônus livres, -20% TP na árvore universal e +25% TP em missões.",
        0xCCCCCC,
        1.25F,
        0, 0, 0, 0, 0,
        0.00D, 0.00D, 0.00D, 0.00D, 0.00D
    ),
    UCHIHA(
        "uchiha",
        "Uchiha",
        "Clã portador do Sharingan. Foco em Ninjutsu, Fogo e janela tática de precisão.",
        0xE04848,
        1.00F,
        0, 2, 3, 2, 5,
        0.00D, 0.15D, 0.25D, 0.20D, 0.40D
    ),
    HYUGA(
        "hyuga",
        "Hyuga",
        "Mestres do Byakugan e Punho Gentil. Dano interno nos tenketsu e selamento.",
        0xB8C7E8,
        1.00F,
        1, 4, 2, 5, 0,
        0.10D, 0.35D, 0.15D, 0.40D, 0.00D
    ),
    UZUMAKI(
        "uzumaki",
        "Uzumaki",
        "Linhagem de vitalidade extrema, reservas de Chakra e Correntes de supressão.",
        0xF29F3D,
        1.00F,
        6, 1, 0, 5, 0,
        0.50D, 0.10D, 0.00D, 0.40D, 0.00D
    ),
    SENJU(
        "senju",
        "Senju",
        "Clã dos mil talentos, com corpo resistente, sustentação e cura percentual.",
        0x52B788,
        1.00F,
        4, 2, 1, 2, 3,
        0.35D, 0.15D, 0.10D, 0.15D, 0.25D
    );

    private final String id;
    private final String displayName;
    private final String description;
    private final int accentColor;
    private final float defaultTpMultiplier;
    private final Map<NinjaStat, Integer> fixedStatBonuses;
    private final double[] statShares;

    ClanType(
        String id,
        String displayName,
        String description,
        int accentColor,
        float defaultTpMultiplier,
        int bonusVit,
        int bonusTai,
        int bonusAgi,
        int bonusEsp,
        int bonusNin,
        double shareVit,
        double shareTai,
        double shareAgi,
        double shareEsp,
        double shareNin
    ) {
        this.id = id;
        this.displayName = displayName;
        this.description = description;
        this.accentColor = accentColor;
        this.defaultTpMultiplier = defaultTpMultiplier;
        this.fixedStatBonuses = new EnumMap<>(NinjaStat.class);
        this.fixedStatBonuses.put(NinjaStat.VITALIDADE, bonusVit);
        this.fixedStatBonuses.put(NinjaStat.TAIJUTSU, bonusTai);
        this.fixedStatBonuses.put(NinjaStat.AGILIDADE, bonusAgi);
        this.fixedStatBonuses.put(NinjaStat.ESPIRITO, bonusEsp);
        this.fixedStatBonuses.put(NinjaStat.NINJUTSU, bonusNin);
        this.statShares = new double[]{shareVit, shareTai, shareAgi, shareEsp, shareNin};
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public float getTpMultiplier() {
        if (this == SEM_CLA && NarutoConfig.SPEC.isLoaded()) {
            return NarutoConfig.SEM_CLA_TP_MULTIPLIER.get().floatValue();
        }
        return defaultTpMultiplier;
    }

    public int getStatBonus(NinjaStat stat) {
        return fixedStatBonuses.getOrDefault(stat, 0);
    }

    public int getScaledStatBonus(NinjaStat stat, int totalBasePoints, int bonusBase, double bonusPercent) {
        if (stat == null || this == SEM_CLA) {
            return 0;
        }
        int pool = NinjaFormulas.calculateClanStatBonusPool(totalBasePoints, bonusBase, bonusPercent);
        int[] dist = NinjaFormulas.distributeBonusPool(pool, statShares);
        return dist[stat.ordinal()];
    }

    public int getScaledStatBonus(NinjaStat stat, int totalBasePoints) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        int base = loaded ? NarutoConfig.CLAN_STAT_BONUS_BASE.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_BASE;
        double pct = loaded ? NarutoConfig.CLAN_STAT_BONUS_PERCENT.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_PERCENT;
        return getScaledStatBonus(stat, totalBasePoints, base, pct);
    }

    public int getBonusPoolForPoints(int totalBasePoints) {
        boolean loaded = NarutoConfig.SPEC.isLoaded();
        int base = loaded ? NarutoConfig.CLAN_STAT_BONUS_BASE.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_BASE;
        double pct = loaded ? NarutoConfig.CLAN_STAT_BONUS_PERCENT.get() : NinjaFormulas.DEFAULT_CLAN_BONUS_PERCENT;
        return NinjaFormulas.calculateClanStatBonusPool(totalBasePoints, base, pct);
    }

    public static ClanType byId(String id) {
        if (id == null) {
            return SEM_CLA;
        }
        for (ClanType clan : values()) {
            if (clan.id.equalsIgnoreCase(id)) {
                return clan;
            }
        }
        return SEM_CLA;
    }
}
