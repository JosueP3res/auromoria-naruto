package com.auromoria.naruto.client.compat;

import com.auromoria.naruto.core.NinjaElement;
import com.auromoria.naruto.core.npc.NpcElementData;
import com.auromoria.naruto.network.ModNetwork;
import com.auromoria.naruto.network.RequestNpcElementDataPacket;
import com.auromoria.naruto.network.SaveNpcElementDataPacket;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.StringTextComponent;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class NpcNarutoConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 390;
    private static final int PANEL_HEIGHT = 262;
    private static final int ROW_HEIGHT = 23;

    private final Screen parent;
    private final EntityNPCInterface npc;
    private final NpcElementData workingData = new NpcElementData();

    private boolean loadedFromServer = false;
    private int panelLeft;
    private int panelTop;
    private int rowsTop;

    private Button damageTypeButton;
    private Button saveButton;
    private final Map<NinjaElement, TextFieldWidget> damageFields = new EnumMap<>(NinjaElement.class);
    private final Map<NinjaElement, TextFieldWidget> resistanceFields = new EnumMap<>(NinjaElement.class);

    public NpcNarutoConfigScreen(Screen parent, EntityNPCInterface npc) {
        super(new StringTextComponent("Auromoria RPG — Elementos do NPC"));
        this.parent = parent;
        this.npc = npc;
    }

    public int getNpcEntityId() {
        return npc.getId();
    }

    public void applyServerData(CompoundNBT nbt) {
        this.workingData.deserializeNBT(nbt);
        this.loadedFromServer = true;
        refreshWidgetsFromData();
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null) {
            this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        }

        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        this.rowsTop = this.panelTop + 80;

        damageFields.clear();
        resistanceFields.clear();

        damageTypeButton = addButton(new Button(
            panelLeft + 150,
            panelTop + 32,
            170,
            20,
            new StringTextComponent(workingData.getDamageElement().getDisplayName()),
            b -> {
                workingData.setDamageElement(workingData.getDamageElement().nextCombatType());
                b.setMessage(new StringTextComponent(workingData.getDamageElement().getDisplayName()));
            }
        ));

        List<NinjaElement> elements = NinjaElement.elementalValues();
        for (int i = 0; i < elements.size(); i++) {
            final NinjaElement element = elements.get(i);
            int rowY = rowsTop + (i * ROW_HEIGHT);

            // Coluna 1: Dano (%)
            int dmgX = panelLeft + 106;
            addButton(new Button(dmgX, rowY + 1, 22, 18, new StringTextComponent("-"), b -> adjustDamage(element, -10.0F)));
            TextFieldWidget dmgField = addNumericField(dmgX + 24, rowY + 1, 44);
            damageFields.put(element, dmgField);
            addButton(new Button(dmgX + 70, rowY + 1, 22, 18, new StringTextComponent("+"), b -> adjustDamage(element, 10.0F)));

            // Coluna 2: Resistência (%)
            int resX = panelLeft + 246;
            addButton(new Button(resX, rowY + 1, 22, 18, new StringTextComponent("-"), b -> adjustResistance(element, -10.0F)));
            TextFieldWidget resField = addNumericField(resX + 24, rowY + 1, 44);
            resistanceFields.put(element, resField);
            addButton(new Button(resX + 70, rowY + 1, 22, 18, new StringTextComponent("+"), b -> adjustResistance(element, 10.0F)));
        }

        int bottomY = panelTop + PANEL_HEIGHT - 28;
        addButton(new Button(
            panelLeft + 14,
            bottomY,
            90,
            20,
            new StringTextComponent("Zerar Tudo"),
            b -> {
                workingData.setDamageElement(NinjaElement.FISICO);
                for (NinjaElement e : NinjaElement.elementalValues()) {
                    workingData.setDamageBonusPercent(e, 0.0F);
                    workingData.setResistancePercent(e, 0.0F);
                }
                refreshWidgetsFromData();
            }
        ));

        saveButton = addButton(new Button(
            panelLeft + PANEL_WIDTH - 178,
            bottomY,
            80,
            20,
            new StringTextComponent("Salvar"),
            b -> saveAndClose()
        ));

        addButton(new Button(
            panelLeft + PANEL_WIDTH - 92,
            bottomY,
            78,
            20,
            new StringTextComponent("Cancelar"),
            b -> onClose()
        ));

        refreshWidgetsFromData();

        if (!loadedFromServer) {
            ModNetwork.CHANNEL.sendToServer(new RequestNpcElementDataPacket(npc.getId()));
        }
    }

    private TextFieldWidget addNumericField(int x, int y, int width) {
        TextFieldWidget field = new TextFieldWidget(this.font, x, y, width, 18, new StringTextComponent("0"));
        field.setMaxLength(6);
        field.setFilter(text -> text.isEmpty() || text.equals("-") || text.matches("-?\\d{0,4}(\\.\\d?)?"));
        this.addWidget(field);
        return field;
    }

    private void adjustDamage(NinjaElement element, float delta) {
        syncFieldsToWorkingData();
        workingData.setDamageBonusPercent(element, workingData.getDamageBonusPercent(element) + delta);
        refreshWidgetsFromData();
    }

    private void adjustResistance(NinjaElement element, float delta) {
        syncFieldsToWorkingData();
        workingData.setResistancePercent(element, workingData.getResistancePercent(element) + delta);
        refreshWidgetsFromData();
    }

    private void syncFieldsToWorkingData() {
        for (NinjaElement element : NinjaElement.elementalValues()) {
            TextFieldWidget dmgField = damageFields.get(element);
            if (dmgField != null) {
                workingData.setDamageBonusPercent(element, parseFloatSafe(dmgField.getValue(), workingData.getDamageBonusPercent(element)));
            }
            TextFieldWidget resField = resistanceFields.get(element);
            if (resField != null) {
                workingData.setResistancePercent(element, parseFloatSafe(resField.getValue(), workingData.getResistancePercent(element)));
            }
        }
    }

    private void refreshWidgetsFromData() {
        if (damageTypeButton != null) {
            damageTypeButton.setMessage(new StringTextComponent(workingData.getDamageElement().getDisplayName()));
        }
        if (saveButton != null) {
            saveButton.active = loadedFromServer;
        }
        for (NinjaElement element : NinjaElement.elementalValues()) {
            TextFieldWidget dmgField = damageFields.get(element);
            if (dmgField != null) {
                dmgField.setValue(formatNumber(workingData.getDamageBonusPercent(element)));
            }
            TextFieldWidget resField = resistanceFields.get(element);
            if (resField != null) {
                resField.setValue(formatNumber(workingData.getResistancePercent(element)));
            }
        }
    }

    private void saveAndClose() {
        syncFieldsToWorkingData();
        ModNetwork.CHANNEL.sendToServer(new SaveNpcElementDataPacket(npc.getId(), workingData.serializeNBT()));
        onClose();
    }

    @Override
    public void tick() {
        super.tick();
        for (TextFieldWidget field : damageFields.values()) {
            field.tick();
        }
        for (TextFieldWidget field : resistanceFields.values()) {
            field.tick();
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
            this.minecraft.setScreen(this.parent);
        } else {
            super.onClose();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);

        AbstractGui.fill(ms, panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + PANEL_HEIGHT + 1, 0xFF3A3F4B);
        AbstractGui.fill(ms, panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xEC14171F);

        String npcName = npc.getName().getString();
        AbstractGui.drawString(ms, this.font, "Auromoria RPG — NPC: " + npcName, panelLeft + 12, panelTop + 10, 0xFFF5D061);
        AbstractGui.drawString(ms, this.font, "Tipo de Dano do NPC:", panelLeft + 14, panelTop + 38, 0xFFE8ECF2);

        if (!loadedFromServer) {
            AbstractGui.drawString(ms, this.font, "Carregando dados do servidor...", panelLeft + 14, panelTop + 56, 0xFFFFB703);
        } else {
            AbstractGui.drawString(ms, this.font, "Elemento", panelLeft + 14, panelTop + 63, 0xFF9AA3B2);
            AbstractGui.drawString(ms, this.font, "Bônus Dano (%)", panelLeft + 114, panelTop + 63, 0xFFFFB703);
            AbstractGui.drawString(ms, this.font, "Resistência (%)", panelLeft + 252, panelTop + 63, 0xFF5BC0EB);
        }

        List<NinjaElement> elements = NinjaElement.elementalValues();
        for (int i = 0; i < elements.size(); i++) {
            NinjaElement element = elements.get(i);
            int rowY = rowsTop + (i * ROW_HEIGHT);
            AbstractGui.fill(ms, panelLeft + 10, rowY, panelLeft + PANEL_WIDTH - 10, rowY + ROW_HEIGHT - 3, 0x661D222E);
            AbstractGui.drawString(ms, this.font, element.getDisplayName(), panelLeft + 14, rowY + 6, element.getColor());
            AbstractGui.drawString(ms, this.font, "%", panelLeft + 199, rowY + 6, 0xFF9AA3B2);
            AbstractGui.drawString(ms, this.font, "%", panelLeft + 339, rowY + 6, 0xFF9AA3B2);
        }

        super.render(ms, mouseX, mouseY, partialTicks);

        for (TextFieldWidget field : damageFields.values()) {
            field.render(ms, mouseX, mouseY, partialTicks);
        }
        for (TextFieldWidget field : resistanceFields.values()) {
            field.render(ms, mouseX, mouseY, partialTicks);
        }
    }

    private static float parseFloatSafe(String raw, float fallback) {
        if (raw == null || raw.trim().isEmpty() || raw.equals("-")) {
            return fallback;
        }
        try {
            return Float.parseFloat(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static String formatNumber(float value) {
        if (Math.abs(value - Math.round(value)) < 0.05F) {
            return String.valueOf(Math.round(value));
        }
        return String.format("%.1f", value);
    }
}
