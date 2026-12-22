package com.auromoria.naruto.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum NinjaElement {
    NENHUM("nenhum", "Nenhum", 0xFFAAAAAA, false),
    FISICO("fisico", "Físico (Neutro)", 0xFFE8ECF2, true),
    KATON("katon", "Katon (Fogo)", 0xFFFF6B35, true),
    SUITON("suiton", "Suiton (Água)", 0xFF3A86FF, true),
    FUTON("futon", "Fūton (Vento)", 0xFF80ED99, true),
    DOTON("doton", "Doton (Terra)", 0xFFD4A373, true),
    RAITON("raiton", "Raiton (Relâmpago)", 0xFFF5D061, true);

    private static final List<NinjaElement> COMBAT_TYPES;

    static {
        List<NinjaElement> list = new ArrayList<>();
        for (NinjaElement e : values()) {
            if (e.isCombatType()) {
                list.add(e);
            }
        }
        COMBAT_TYPES = Collections.unmodifiableList(list);
    }

    private final String id;
    private final String displayName;
    private final int color;
    private final boolean combatType;

    NinjaElement(String id, String displayName, int color, boolean combatType) {
        this.id = id;
        this.displayName = displayName;
        this.color = color;
        this.combatType = combatType;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getColor() {
        return color;
    }

    public boolean isCombatType() {
        return combatType;
    }

    public boolean isElemental() {
        return combatType;
    }

    public NinjaElement nextCombatType() {
        int idx = COMBAT_TYPES.indexOf(this);
        if (idx < 0) {
            return COMBAT_TYPES.get(0);
        }
        return COMBAT_TYPES.get((idx + 1) % COMBAT_TYPES.size());
    }

    public static List<NinjaElement> elementalValues() {
        return COMBAT_TYPES;
    }

    public static NinjaElement byId(String id) {
        if (id == null || id.trim().isEmpty() || NENHUM.id.equalsIgnoreCase(id)) {
            return FISICO;
        }
        for (NinjaElement element : values()) {
            if (element.id.equalsIgnoreCase(id)) {
                return element;
            }
        }
        return FISICO;
    }

    public static NinjaElement byCombatId(String id) {
        if (id == null) {
            return null;
        }
        for (NinjaElement element : COMBAT_TYPES) {
            if (element.id.equalsIgnoreCase(id)) {
                return element;
            }
        }
        return null;
    }
}
