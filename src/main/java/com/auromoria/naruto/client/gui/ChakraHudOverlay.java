package com.auromoria.naruto.client.gui;

import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ChakraHudOverlay {
    private static final int MIN_WIDTH = 192;
    private static final int PADDING_X = 7;

    @SubscribeEvent
    public void onRenderPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.HEALTH) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }

        INinjaData data = ClientNinjaData.get();
        ClanType clan = data.getClan();
        boolean charging = data.isChargingChakra();

        String clanText = clan.getDisplayName();
        String tpText = "TP: " + data.getTpPoints();

        float maxHp = Math.max(1.0F, mc.player.getMaxHealth());
        float curHp = Math.max(0.0F, Math.min(maxHp, mc.player.getHealth()));
        String hpBarText = "Vida: " + Math.round(curHp) + " / " + Math.round(maxHp);

        float maxChakra = Math.max(1.0F, data.getMaxChakra());
        float curChakra = Math.max(0.0F, Math.min(maxChakra, data.getCurrentChakra()));
        String chakraBarText = "Chakra: " + Math.round(curChakra) + " / " + Math.round(maxChakra);

        boolean hasSharingan = data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN) && clan == ClanType.UCHIHA;
        boolean hasByakugan = data.hasSkill(SkillRegistry.HYUGA_BYAKUGAN) && clan == ClanType.HYUGA;
        String controlsHint;
        int hintColor;
        if (charging) {
            controlsHint = "CARREGANDO CHAKRA...";
            hintColor = 0xFF64DFDF;
        } else if (hasSharingan) {
            controlsHint = data.isSharinganActive()
                ? "[K] Menu  [C] CK  [G] Sharingan: ON"
                : "[K] Menu  [C] CK  [G] Sharingan: OFF";
            hintColor = data.isSharinganActive() ? 0xFFFF6B6B : 0xFF8C96A6;
        } else if (hasByakugan) {
            controlsHint = data.isByakuganActive()
                ? "[K] Menu  [C] CK  [G] Byakugan: ON"
                : "[K] Menu  [C] CK  [G] Byakugan: OFF";
            hintColor = data.isByakuganActive() ? 0xFF90E0EF : 0xFF8C96A6;
        } else {
            controlsHint = "[K] Menu  [C] Chakra";
            hintColor = 0xFF8C96A6;
        }

        SkillNode selectedSkill = SkillRegistry.get(data.getSelectedSkillId());
        String jutsuLeft = "";
        String jutsuRight = "";
        int jutsuLeftColor = 0xFFF5D061;
        if (selectedSkill != null && selectedSkill.isSelectable() && selectedSkill.meetsClanRequirement(data)) {
            long gameTime = mc.level != null ? mc.level.getGameTime() : 0L;
            int cdSec = data.getRemainingCooldownSeconds(selectedSkill.getId(), gameTime);
            boolean activeMode = (selectedSkill.getId().equals(SkillRegistry.RASENGAN) && data.isRasenganReady(gameTime))
                || (selectedSkill.getId().equals(SkillRegistry.DOTON_ARMADURA_PEDRA) && data.isStoneArmorActive())
                || (selectedSkill.getId().equals(SkillRegistry.SHUNSHIN) && data.isShunshinReady(gameTime))
                || (selectedSkill.getId().equals(SkillRegistry.UCHIHA_ESPELHO_CHAKRA) && data.isChakraMirrorActive(gameTime))
                || (selectedSkill.getId().equals(SkillRegistry.HYUGA_KAITEN) && data.isKaitenActive(gameTime))
                || (selectedSkill.getId().equals(SkillRegistry.UZUMAKI_RASENGAN_GIGANTE) && data.isGiantRasenganReady(gameTime))
                || (selectedSkill.getId().equals(SkillRegistry.SENJU_MODO_ASHURA) && data.isAshuraModeActive())
                || (selectedSkill.getId().equals(SkillRegistry.SENJU_MOKUTON_ESCUDO) && data.getMokutonShieldRemaining(gameTime) > 0.0F)
                || (selectedSkill.getId().equals(SkillRegistry.SENJU_MOKUTON_FLORESTA) && data.isWoodForestActive(gameTime));

            int effectiveCost = Math.round(SkillRegistry.getEffectiveChakraCost(selectedSkill, data));
            jutsuLeft = selectedSkill.getName();
            if (activeMode) {
                jutsuRight = "[ATIVO] [V]";
                jutsuLeftColor = 0xFF7CE8A5;
            } else if (cdSec > 0) {
                jutsuRight = cdSec + "s  [Z/R] [V]";
                jutsuLeftColor = 0xFFFF8C8C;
            } else {
                jutsuRight = effectiveCost + " CK  [Z/R] [V]";
            }
        } else {
            selectedSkill = null;
        }

        int topRowNeeded = mc.font.width(clanText) + 12 + mc.font.width(tpText) + (PADDING_X * 2);
        int hpNeeded = mc.font.width(hpBarText) + 12 + (PADDING_X * 2);
        int chakraNeeded = mc.font.width(chakraBarText) + 12 + (PADDING_X * 2);
        int hintNeeded = mc.font.width(controlsHint) + (PADDING_X * 2);
        int jutsuRowNeeded = selectedSkill != null
            ? mc.font.width(jutsuLeft) + 12 + mc.font.width(jutsuRight) + (PADDING_X * 2)
            : 0;

        int hudWidth = Math.max(
            MIN_WIDTH,
            Math.max(topRowNeeded, Math.max(Math.max(hpNeeded, chakraNeeded), Math.max(hintNeeded, jutsuRowNeeded)))
        );
        int hudHeight = selectedSkill != null ? 64 : 52;

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int x = screenWidth - hudWidth - 8;
        boolean hasVisibleEffects = mc.player.getActiveEffects().stream().anyMatch(e -> e.showIcon());
        int y = hasVisibleEffects ? 58 : 8;

        MatrixStack ms = event.getMatrixStack();

        int borderColor = charging ? 0xFF56CFE1 : 0xFF3A4354;
        AbstractGui.fill(ms, x - 1, y - 1, x + hudWidth + 1, y + hudHeight + 1, borderColor);
        AbstractGui.fill(ms, x, y, x + hudWidth, y + hudHeight, 0xCC12161E);

        // Linha 1: Clã e TP
        AbstractGui.drawString(ms, mc.font, clanText, x + PADDING_X, y + 5, clan.getAccentColor());
        AbstractGui.drawString(ms, mc.font, tpText, x + hudWidth - mc.font.width(tpText) - PADDING_X, y + 5, 0xFF7CE8A5);

        int barX = x + PADDING_X;
        int barWidth = hudWidth - (PADDING_X * 2);
        int barHeight = 10;

        // Linha 2: Barra de Vida do Player
        int hpBarY = y + 16;
        int hpFill = Math.round(barWidth * (curHp / maxHp));
        AbstractGui.fill(ms, barX, hpBarY, barX + barWidth, hpBarY + barHeight, 0xFF28181C);
        if (hpFill > 0) {
            AbstractGui.fill(ms, barX, hpBarY, barX + hpFill, hpBarY + barHeight, 0xFFC92A2A);
            AbstractGui.fill(ms, barX, hpBarY, barX + hpFill, hpBarY + 2, 0xFFFF6B6B);
        }
        AbstractGui.drawString(ms, mc.font, hpBarText, barX + 4, hpBarY + 1, 0xFFFFFFFF);

        // Linha 3: Barra de Chakra
        int ckBarY = y + 28;
        int ckFill = Math.round(barWidth * (curChakra / maxChakra));
        AbstractGui.fill(ms, barX, ckBarY, barX + barWidth, ckBarY + barHeight, 0xFF1E2430);
        if (ckFill > 0) {
            int barColor = charging ? 0xFF64DFDF : 0xFF2B9ED8;
            int highlightColor = charging ? 0xFFA9F1F1 : 0xFF5BC0EB;
            AbstractGui.fill(ms, barX, ckBarY, barX + ckFill, ckBarY + barHeight, barColor);
            AbstractGui.fill(ms, barX, ckBarY, barX + ckFill, ckBarY + 2, highlightColor);
        }
        AbstractGui.drawString(ms, mc.font, chakraBarText, barX + 4, ckBarY + 1, 0xFFE6F4FF);

        // Linha 4: Controles / Carregamento
        AbstractGui.drawString(ms, mc.font, controlsHint, x + PADDING_X, y + 41, hintColor);

        // Linha 5 (opcional): Jutsu selecionado
        if (selectedSkill != null) {
            AbstractGui.fill(ms, x + PADDING_X, y + 51, x + hudWidth - PADDING_X, y + 52, 0xFF283040);
            AbstractGui.drawString(ms, mc.font, jutsuLeft, x + PADDING_X, y + 54, jutsuLeftColor);
            AbstractGui.drawString(ms, mc.font, jutsuRight, x + hudWidth - mc.font.width(jutsuRight) - PADDING_X, y + 54, 0xFFC5CEDB);
        }
    }
}
