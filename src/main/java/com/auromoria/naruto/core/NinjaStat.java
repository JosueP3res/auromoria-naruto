package com.auromoria.naruto.core;

public enum NinjaStat {
    VITALIDADE(
        "vitalidade",
        "VIT",
        "Vitalidade",
        "Representa o vigor físico e resistência do corpo (marca registrada dos clãs Uzumaki e Senju).",
        "+1.65 Vida Extra e +0.35 Defesa (100/(100+X)) por ponto",
        1000
    ),
    TAIJUTSU(
        "taijutsu",
        "TAI",
        "Taijutsu",
        "Força bruta e técnica de combate corpo a corpo, essencial para golpes físicos e armas ninja.",
        "+0.13 Dano Corpo a Corpo por ponto",
        1000
    ),
    AGILIDADE(
        "agilidade",
        "AGI",
        "Agilidade",
        "Reflexos shinobi, velocidade de deslocamento, esquiva, redução de recarga e velocidade de ataque.",
        "Esquiva (até 35%), -Recarga de Jutsus (até 35%), +Velocidade e Vel. Ataque",
        1000
    ),
    ESPIRITO(
        "espirito",
        "ESP",
        "Espírito (Chakra)",
        "Capacidade de moldar energia física e espiritual, ampliando sua reserva, regeneração e carga de Chakra.",
        "+15 Chakra Máximo, +0.14 Regen/s e +0.80 Carga/s por ponto",
        1000
    ),
    NINJUTSU(
        "ninjutsu",
        "NIN",
        "Ninjutsu",
        "Potência de manipulação elemental, selos e técnicas especiais (Ninjutsu e Genjutsu).",
        "+6.8% Poder de Jutsu por ponto",
        1000
    );

    private final String id;
    private final String shortName;
    private final String displayName;
    private final String loreDescription;
    private final String effectPerPoint;
    private final int maxBasePoints;

    NinjaStat(
        String id,
        String shortName,
        String displayName,
        String loreDescription,
        String effectPerPoint,
        int maxBasePoints
    ) {
        this.id = id;
        this.shortName = shortName;
        this.displayName = displayName;
        this.loreDescription = loreDescription;
        this.effectPerPoint = effectPerPoint;
        this.maxBasePoints = maxBasePoints;
    }

    public String getId() {
        return id;
    }

    public String getShortName() {
        return shortName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getLoreDescription() {
        return loreDescription;
    }

    public String getEffectPerPoint() {
        return effectPerPoint;
    }

    public int getMaxBasePoints() {
        return maxBasePoints;
    }

    /**
     * Calcula o custo em TP do próximo ponto com base no total de pontos já distribuídos
     * em TODOS os atributos: base + (totalPontos / intervalo) * aumento.
     */
    public static int calculateUpgradeCost(int totalAllocatedPoints, int baseCost, int stepInterval, int stepIncrease) {
        return NinjaFormulas.calculateUpgradeCost(totalAllocatedPoints, baseCost, stepInterval, stepIncrease);
    }

    public static NinjaStat byId(String id) {
        if (id == null) {
            return null;
        }
        for (NinjaStat stat : values()) {
            if (stat.id.equalsIgnoreCase(id) || stat.shortName.equalsIgnoreCase(id)) {
                return stat;
            }
        }
        return null;
    }
}
