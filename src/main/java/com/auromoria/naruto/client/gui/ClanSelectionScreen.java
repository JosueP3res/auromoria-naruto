package com.auromoria.naruto.client.gui;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.network.ChooseClanPacket;
import com.auromoria.naruto.network.ModNetwork;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

public class ClanSelectionScreen extends Screen {
    private static final ResourceLocation TEX_CLAN_SELECTION = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/clan_selection.png");
    private static final ResourceLocation TEX_CLAN_ROW_SELECTED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/clan_row_selected.png");

    private static final int BASE_W = 360;
    private static final int BASE_H = 249;

    private final Screen parent;
    private float uiScale = 1.0F;
    private int panelW = BASE_W;
    private int panelH = BASE_H;
    private int panelLeft;
    private int panelTop;

    public ClanSelectionScreen(Screen parent) {
        super(new StringTextComponent("Seleção de Clã"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.uiScale = Math.min(1.0F, Math.min((this.width - 12.0F) / BASE_W, (this.height - 8.0F) / BASE_H));
        this.panelW = Math.round(BASE_W * uiScale);
        this.panelH = Math.round(BASE_H * uiScale);
        this.panelLeft = (this.width - panelW) / 2;
        this.panelTop = (this.height - panelH) / 2;

        INinjaData data = ClientNinjaData.get();
        boolean canChoose = !data.hasChosenClan();

        ClanType[] clans = ClanType.values();
        for (int i = 0; i < clans.length; i++) {
            final ClanType clan = clans[i];
            int rowBaseY = 49 + (i * 33);
            boolean isCurrent = data.getClan() == clan && data.hasChosenClan();
            String label = canChoose ? "Escolher" : (isCurrent ? "Atual" : "Fechado");

            ClanActionButton pickBtn = addButton(new ClanActionButton(
                sx(298),
                sy(rowBaseY + 3),
                sw(34),
                sh(18),
                new StringTextComponent(label),
                false,
                b -> selectClan(clan)
            ));
            pickBtn.active = canChoose;
        }

        // Botão inferior central sobre o pergaminho com borlas
        addButton(new ClanActionButton(
            sx(133),
            sy(224),
            sw(94),
            sh(17),
            new StringTextComponent("Voltar"),
            true,
            b -> onClose()
        ));
    }

    private void selectClan(ClanType clan) {
        ModNetwork.CHANNEL.sendToServer(new ChooseClanPacket(clan));
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        INinjaData data = ClientNinjaData.get();
        if (button == 0 && !data.hasChosenClan()) {
            ClanType[] clans = ClanType.values();
            for (int i = 0; i < clans.length; i++) {
                int rowY = sy(49 + (i * 33));
                if (isMouseOver((int) mouseX, (int) mouseY, sx(28), rowY, sw(304), sh(24))) {
                    Minecraft.getInstance().getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    selectClan(clans[i]);
                    return true;
                }
            }
        }
        return false;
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

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        this.minecraft.getTextureManager().bind(TEX_CLAN_SELECTION);
        AbstractGui.blit(ms, panelLeft, panelTop, panelW, panelH, 0.0F, 0.0F, 256, 256, 256, 256);

        INinjaData data = ClientNinjaData.get();
        boolean canChoose = !data.hasChosenClan();
        String title = data.hasChosenClan()
            ? "Clãs Shinobi (" + data.getClan().getDisplayName() + ")"
            : "Escolha sua Linhagem / Clã Shinobi";
        drawCenteredFittedInk(this.font, ms, title, panelLeft + (panelW / 2), sy(16), sw(150), 0xFF2B1E14);

        ClanType[] clans = ClanType.values();
        for (int i = 0; i < clans.length; i++) {
            ClanType clan = clans[i];
            int rowBaseY = 49 + (i * 33);
            int rowY = sy(rowBaseY);

            boolean isCurrent = data.hasChosenClan() && data.getClan() == clan;
            boolean hovered = isMouseOver(mouseX, mouseY, sx(28), rowY, sw(304), sh(24));
            if (isCurrent || (canChoose && hovered)) {
                this.minecraft.getTextureManager().bind(TEX_CLAN_ROW_SELECTED);
                RenderSystem.color4f(1.0F, 1.0F, 1.0F, isCurrent ? 1.0F : 0.72F);
                AbstractGui.blit(ms, sx(25), sy(rowBaseY - 4), sw(310), sh(32), 0.0F, 0.0F, 256, 256, 256, 256);
                RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            }

            // Emblema circular à esquerda
            drawCenteredFittedInk(this.font, ms, getClanMonogram(clan), sx(44), sy(rowBaseY + 8), sw(16), getClanInkColor(clan));

            // Texto do Clã no centro
            drawFittedInk(this.font, ms, clan.getDisplayName(), sx(61), sy(rowBaseY + 3), sw(234), getClanInkColor(clan));
            drawFittedInk(this.font, ms, buildBonusSummary(clan), sx(61), sy(rowBaseY + 13), sw(234), 0xFF4A3525);
        }

        String footer = data.hasChosenClan()
            ? "Clã já definido. Apenas administradores ou quests podem resetar."
            : "Escolha com atenção! Cada clã libera técnicas exclusivas.";
        drawCenteredFittedInk(this.font, ms, footer, panelLeft + (panelW / 2), sy(213), sw(300), 0xFF5A4530);

        super.render(ms, mouseX, mouseY, partialTicks);
        RenderSystem.disableBlend();
    }

    private int sx(double baseX) {
        return panelLeft + (int) Math.round(baseX * uiScale);
    }

    private int sy(double baseY) {
        return panelTop + (int) Math.round(baseY * uiScale);
    }

    private int sw(double baseW) {
        return Math.max(1, (int) Math.round(baseW * uiScale));
    }

    private int sh(double baseH) {
        return Math.max(1, (int) Math.round(baseH * uiScale));
    }

    private static boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static void drawFittedInk(FontRenderer font, MatrixStack ms, String text, int x, int y, int maxWidth, int color) {
        int w = font.width(text);
        if (w <= maxWidth) {
            font.draw(ms, text, x, y, color);
            return;
        }
        float s = Math.max(0.50F, (float) maxWidth / (float) w);
        ms.pushPose();
        ms.translate(x, y + 1.0F, 0.0F);
        ms.scale(s, s, 1.0F);
        font.draw(ms, text, 0, 0, color);
        ms.popPose();
    }

    private static void drawCenteredFittedInk(FontRenderer font, MatrixStack ms, String text, int centerX, int y, int maxWidth, int color) {
        int w = font.width(text);
        float s = w > maxWidth && w > 0 ? Math.max(0.50F, (float) maxWidth / (float) w) : 1.0F;
        ms.pushPose();
        ms.translate(centerX, y + (s < 1.0F ? 1.0F : 0.0F), 0.0F);
        ms.scale(s, s, 1.0F);
        font.draw(ms, text, -w / 2.0F, 0, color);
        ms.popPose();
    }

    private static String getClanMonogram(ClanType clan) {
        switch (clan) {
            case UCHIHA: return "UC";
            case HYUGA: return "HY";
            case UZUMAKI: return "UZ";
            case SENJU: return "SJ";
            default: return "NC";
        }
    }

    private static int getClanInkColor(ClanType clan) {
        switch (clan) {
            case UCHIHA: return 0xFF9E1B1B;
            case HYUGA: return 0xFF28426B;
            case UZUMAKI: return 0xFFB05609;
            case SENJU: return 0xFF1D6642;
            default: return 0xFF3E3228;
        }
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

    private static final class ClanActionButton extends Button {
        private final boolean lightParchmentText;

        private ClanActionButton(int x, int y, int width, int height, ITextComponent title, boolean lightParchmentText, IPressable onPress) {
            super(x, y, width, height, title, onPress);
            this.lightParchmentText = lightParchmentText;
        }

        @Override
        public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
            Minecraft mc = Minecraft.getInstance();
            FontRenderer font = mc.font;
            String label = this.getMessage().getString();
            boolean hovered = this.isHovered();

            if (hovered && this.active) {
                AbstractGui.fill(ms, this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, 0x26FFE082);
            }

            int maxW = Math.max(8, this.width - 6);
            int w = font.width(label);
            float s = w > maxW && w > 0 ? Math.max(0.50F, (float) maxW / (float) w) : 1.0F;
            int color = lightParchmentText
                ? (hovered ? 0xFF8C1D18 : 0xFF2B1E14)
                : (this.active ? (hovered ? 0xFFFFFFFF : 0xFFFFE69A) : 0xFFD5C8B0);

            ms.pushPose();
            ms.translate(this.x + this.width / 2.0F, this.y + (this.height - 8.0F * s) / 2.0F, 0.0F);
            ms.scale(s, s, 1.0F);
            if (lightParchmentText) {
                font.draw(ms, label, -w / 2.0F, 0.0F, color);
            } else {
                font.drawShadow(ms, label, -w / 2.0F, 0.0F, color);
            }
            ms.popPose();
        }
    }
}
