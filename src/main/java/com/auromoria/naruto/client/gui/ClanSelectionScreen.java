package com.auromoria.naruto.client.gui;

import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.network.ChooseClanPacket;
import com.auromoria.naruto.network.ModNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class ClanSelectionScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 248;
    private static final int ROW_HEIGHT = 36;

    private final Screen parent;
    private int panelLeft;
    private int panelTop;
    private int rowsTop;

    public ClanSelectionScreen(Screen parent) {
        super(new StringTextComponent("Seleção de Clã"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        this.rowsTop = this.panelTop + 34;

        INinjaData data = ClientNinjaData.get();
        boolean canChoose = !data.hasChosenClan();

        ClanType[] clans = ClanType.values();
        for (int i = 0; i < clans.length; i++) {
            ClanType clan = clans[i];
            int rowY = rowsTop + (i * ROW_HEIGHT);
            Button pickBtn = addButton(new Button(
                panelLeft + PANEL_WIDTH - 86,
                rowY + 6,
                74,
                20,
                new StringTextComponent(canChoose ? "Escolher" : (data.getClan() == clan ? "Atual" : "Bloqueado")),
                b -> {
                    ModNetwork.CHANNEL.sendToServer(new ChooseClanPacket(clan));
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(this.parent);
                    }
                }
            ));
            pickBtn.active = canChoose;
        }

        addButton(new Button(
            panelLeft + PANEL_WIDTH - 86,
            panelTop + PANEL_HEIGHT - 26,
            74,
            18,
            new StringTextComponent("Voltar"),
            b -> onClose()
        ));
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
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
        AbstractGui.fill(ms, panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE814171F);

        INinjaData data = ClientNinjaData.get();
        String title = data.hasChosenClan()
            ? "Clãs Shinobi (Seu Clã: " + data.getClan().getDisplayName() + ")"
            : "Escolha sua Linhagem / Clã Shinobi";
        AbstractGui.drawString(ms, this.font, title, panelLeft + 12, panelTop + 12, 0xFFF5D061);

        ClanType[] clans = ClanType.values();
        for (int i = 0; i < clans.length; i++) {
            ClanType clan = clans[i];
            int rowY = rowsTop + (i * ROW_HEIGHT);
            int rowLeft = panelLeft + 10;
            int rowRight = panelLeft + PANEL_WIDTH - 10;

            boolean isCurrent = data.hasChosenClan() && data.getClan() == clan;
            AbstractGui.fill(ms, rowLeft, rowY, rowRight, rowY + ROW_HEIGHT - 3, isCurrent ? 0x99263448 : 0x771C212C);

            AbstractGui.drawString(ms, this.font, clan.getDisplayName(), rowLeft + 6, rowY + 4, clan.getAccentColor());
            AbstractGui.drawString(ms, this.font, buildBonusSummary(clan), rowLeft + 6, rowY + 17, 0xFFB8C4D4);
        }

        String footer = data.hasChosenClan()
            ? "Clã já definido. Apenas administradores ou quests podem resetar."
            : "Escolha com atenção! Cada clã libera técnicas exclusivas.";
        AbstractGui.drawString(ms, this.font, footer, panelLeft + 12, panelTop + PANEL_HEIGHT - 21, 0xFF9AA3B2);

        super.render(ms, mouseX, mouseY, partialTicks);
    }

    private static String buildBonusSummary(ClanType clan) {
        if (clan == ClanType.SEM_CLA) {
            int pct = Math.round((clan.getTpMultiplier() - 1.0F) * 100.0F);
            return "+" + pct + "% TP, -20% TP universal e bônus de status livre";
        }
        StringBuilder sb = new StringBuilder();
        for (NinjaStat stat : NinjaStat.values()) {
            int bonus = clan.getScaledStatBonus(stat, 100);
            if (bonus > 0) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append("+").append(bonus).append(" ").append(stat.getShortName());
            }
        }
        return sb.append(" (em 100 pts; escala c/ nível)").toString();
    }
}
