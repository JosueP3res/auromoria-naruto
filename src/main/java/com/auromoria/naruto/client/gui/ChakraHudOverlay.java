package com.auromoria.naruto.client.gui;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Util;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ChakraHudOverlay {
    private static final ResourceLocation TEX_HUD_FRAME = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_frame.png");
    private static final ResourceLocation TEX_BAR_EMPTY = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_empty.png");
    private static final ResourceLocation TEX_BAR_HP = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_hp.png");
    private static final ResourceLocation TEX_BAR_CHAKRA = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_chakra.png");
    private static final ResourceLocation TEX_BAR_STAMINA_GREEN = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_stamina_green.png");
    private static final ResourceLocation TEX_BAR_STAMINA_YELLOW = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_stamina_yellow.png");
    private static final ResourceLocation TEX_BAR_STAMINA_EXHAUSTED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/hud_bar_stamina_exhausted.png");

    private static final int FRAME_TEX_W = 1172;
    private static final int FRAME_TEX_H = 869;
    private static final int BAR_TEX_W = 1080;
    private static final int BAR_TEX_H = 94;
    private static final int BAR_INNER_START_PX = 69;
    private static final int BAR_INNER_END_PX = 1011;
    private static final int BAR_INNER_SPAN_PX = BAR_INNER_END_PX - BAR_INNER_START_PX;

    private static final int HUD_WIDTH = 198;
    private static final int HUD_HEIGHT = 147;

    private long lastFrameMs = -1L;
    private float hpDisplay = -1.0F;
    private float hpTrail = -1.0F;
    private float ckDisplay = -1.0F;
    private float ckTrail = -1.0F;
    private float stamDisplay = -1.0F;
    private float stamTrail = -1.0F;

    @SubscribeEvent
    public void onRenderPre(RenderGameOverlayEvent.Pre event) {
        if (event.getType() == RenderGameOverlayEvent.ElementType.HEALTH
            || (event.getType() == RenderGameOverlayEvent.ElementType.FOOD
                && (!NarutoConfig.SPEC.isLoaded() || NarutoConfig.FOOD_HIDE_VANILLA_BAR.get()))) {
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

        float maxHp = Math.max(1.0F, mc.player.getMaxHealth());
        float curHp = Math.max(0.0F, Math.min(maxHp, mc.player.getHealth()));
        float targetHpRatio = curHp / maxHp;

        float maxChakra = Math.max(1.0F, data.getMaxChakra());
        float curChakra = Math.max(0.0F, Math.min(maxChakra, data.getCurrentChakra()));
        float targetCkRatio = curChakra / maxChakra;

        boolean staminaEnabled = ClientNinjaData.isStaminaEnabled();
        float maxStamina = Math.max(1.0F, data.getMaxStamina());
        float curStamina = Math.max(0.0F, Math.min(maxStamina, data.getCurrentStamina()));
        boolean staminaExhausted = data.isStaminaExhausted();
        float targetStamRatio = curStamina / maxStamina;

        updateBarAnimations(targetHpRatio, targetCkRatio, targetStamRatio);

        int screenWidth = event.getWindow().getGuiScaledWidth();
        int screenHeight = event.getWindow().getGuiScaledHeight();
        int x = screenWidth - HUD_WIDTH - 6;
        boolean hasVisibleEffects = mc.player.getActiveEffects().stream().anyMatch(e -> e.showIcon());
        int y = hasVisibleEffects ? 54 : 6;
        y = Math.max(4, Math.min(y, Math.max(4, screenHeight - HUD_HEIGHT - 4)));

        MatrixStack ms = event.getMatrixStack();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        // Fundo principal da HUD (pergaminho + moldura madeira/bronze)
        mc.getTextureManager().bind(TEX_HUD_FRAME);
        AbstractGui.blit(ms, x, y, HUD_WIDTH, HUD_HEIGHT, 0.0F, 0.0F, FRAME_TEX_W, FRAME_TEX_H, FRAME_TEX_W, FRAME_TEX_H);

        // Slot de emblema do Clã (canto superior esquerdo)
        String monogram = getClanMonogram(clan);
        drawCenteredScaledInk(mc.font, ms, monogram, x + 28, y + 18, 16, getClanInkColor(clan), true);

        // Pergaminho superior: Nome do Clã + TP
        String clanLabel = getCompactClanName(clan);
        String tpLabel = "TP: " + data.getTpPoints();
        drawFittedInk(mc.font, ms, clanLabel, x + 46, y + 19, 76, getClanInkColor(clan));
        int tpW = mc.font.width(tpLabel);
        mc.font.draw(ms, tpLabel, x + 174 - tpW, y + 19, 0xFF1B5E20);

        // 3 Barras estilo ToroHealth dentro de tubos de pergaminho
        int barX = x + 16;
        int barW = 166;
        int barH = 14;

        String hpText = "Vida: " + Math.round(curHp) + " / " + Math.round(maxHp);
        renderResourceBar(mc, ms, barX, y + 41, barW, barH, TEX_BAR_HP, hpDisplay, hpTrail, 0xCCFFF0D8, hpText, 0xFFFFFFFF);

        String ckText = "Chakra: " + Math.round(curChakra) + " / " + Math.round(maxChakra);
        renderResourceBar(mc, ms, barX, y + 58, barW, barH, TEX_BAR_CHAKRA, ckDisplay, ckTrail, 0xCCE6FAFF, ckText, 0xFFE6F4FF);

        if (staminaEnabled) {
            ResourceLocation stamTex;
            int stamTextColor;
            String stamText;
            if (staminaExhausted) {
                stamTex = TEX_BAR_STAMINA_EXHAUSTED;
                stamTextColor = 0xFFFFD8B0;
                stamText = "Stamina: " + Math.round(curStamina) + " / " + Math.round(maxStamina) + " (Exausto)";
            } else if (targetStamRatio <= 0.30F) {
                stamTex = TEX_BAR_STAMINA_YELLOW;
                stamTextColor = 0xFFFFF7D6;
                stamText = "Stamina: " + Math.round(curStamina) + " / " + Math.round(maxStamina);
            } else {
                stamTex = TEX_BAR_STAMINA_GREEN;
                stamTextColor = 0xFFEBFBEE;
                stamText = "Stamina: " + Math.round(curStamina) + " / " + Math.round(maxStamina);
            }
            renderResourceBar(mc, ms, barX, y + 75, barW, barH, stamTex, stamDisplay, stamTrail, 0xCCFFF5D6, stamText, stamTextColor);
        } else {
            renderResourceBar(mc, ms, barX, y + 75, barW, barH, TEX_BAR_EMPTY, 0.0F, 0.0F, 0, "Stamina: Desativada", 0xFF9AA3B2);
        }

        // Faixa intermediária logo abaixo da Stamina (acima do divisor com laço): Controles / Carregamento
        boolean hasSharingan = data.hasSkill(SkillRegistry.UCHIHA_SHARINGAN) && clan == ClanType.UCHIHA;
        boolean hasByakugan = data.hasSkill(SkillRegistry.HYUGA_BYAKUGAN) && clan == ClanType.HYUGA;
        String controlsHint;
        int hintColor;
        if (charging) {
            controlsHint = "CARREGANDO CHAKRA...";
            hintColor = 0xFF0B5D75;
        } else if (hasSharingan) {
            controlsHint = data.isSharinganActive()
                ? "[K] Menu  [C] CK  [G] Sharingan: ON"
                : "[K] Menu  [C] CK  [G] Sharingan: OFF";
            hintColor = data.isSharinganActive() ? 0xFF9E1C1C : 0xFF4A3525;
        } else if (hasByakugan) {
            controlsHint = data.isByakuganActive()
                ? "[K] Menu  [C] CK  [G] Byakugan: ON"
                : "[K] Menu  [C] CK  [G] Byakugan: OFF";
            hintColor = data.isByakuganActive() ? 0xFF124E78 : 0xFF4A3525;
        } else {
            controlsHint = "[K] Menu  [C] Chakra";
            hintColor = 0xFF4A3525;
        }
        drawCenteredScaledInk(mc.font, ms, controlsHint, x + (HUD_WIDTH / 2), y + 95, HUD_WIDTH - 24, hintColor, false);

        // Seção inferior (abaixo do laço vermelho): Quadradinho + Caixa do Jutsu + Pergaminho de Custo/CD
        SkillNode selectedSkill = SkillRegistry.get(data.getSelectedSkillId());
        String shortTag = "--";
        String jutsuName = "Sem Jutsu";
        String jutsuMeta = "[Z/R] Escolher";
        int nameColor = 0xFF4A3525;
        int metaColor = 0xFF4A3525;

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
            shortTag = selectedSkill.getShortTag();
            jutsuName = selectedSkill.getName();
            if (activeMode) {
                jutsuMeta = "[ATIVO] [V]";
                nameColor = 0xFF1B5E20;
                metaColor = 0xFF1B5E20;
            } else if (cdSec > 0) {
                jutsuMeta = cdSec + "s [Z/R] [V]";
                nameColor = 0xFF8C1D18;
                metaColor = 0xFF8C1D18;
            } else {
                jutsuMeta = effectiveCost + " CK [Z/R] [V]";
                nameColor = 0xFF2B1E14;
                metaColor = 0xFF124E78;
            }
        }

        // Quadrado da esquerda (x+19..33, y+117..132)
        drawCenteredScaledInk(mc.font, ms, shortTag, x + 26, y + 121, 13, 0xFF2B1E14, false);
        // Caixa central do Jutsu (x+41..110, y+115..134)
        drawCenteredScaledInk(mc.font, ms, jutsuName, x + 75, y + 121, 64, nameColor, false);
        // Pergaminho direito (x+114..176, y+116..133)
        drawCenteredScaledInk(mc.font, ms, jutsuMeta, x + 145, y + 121, 58, metaColor, false);

        RenderSystem.disableBlend();
    }

    private void updateBarAnimations(float targetHp, float targetCk, float targetStam) {
        long nowMs = Util.getMillis();
        if (lastFrameMs < 0L) {
            lastFrameMs = nowMs;
            hpDisplay = hpTrail = targetHp;
            ckDisplay = ckTrail = targetCk;
            stamDisplay = stamTrail = targetStam;
            return;
        }
        float dt = Math.max(0.001F, Math.min(0.1F, (nowMs - lastFrameMs) / 1000.0F));
        lastFrameMs = nowMs;

        hpDisplay = lerpRatio(hpDisplay, targetHp, dt * 16.0F);
        hpTrail = stepTrail(hpTrail, hpDisplay, dt * 1.4F);

        ckDisplay = lerpRatio(ckDisplay, targetCk, dt * 16.0F);
        ckTrail = stepTrail(ckTrail, ckDisplay, dt * 1.4F);

        stamDisplay = lerpRatio(stamDisplay, targetStam, dt * 16.0F);
        stamTrail = stepTrail(stamTrail, stamDisplay, dt * 1.4F);
    }

    private static float lerpRatio(float cur, float target, float t) {
        if (Math.abs(cur - target) < 0.002F) {
            return target;
        }
        return cur + (target - cur) * Math.min(1.0F, t);
    }

    private static float stepTrail(float trail, float display, float dropRate) {
        if (trail < display) {
            return display;
        }
        return Math.max(display, trail - dropRate);
    }

    private static void renderResourceBar(
        Minecraft mc,
        MatrixStack ms,
        int x,
        int y,
        int w,
        int h,
        ResourceLocation fillTex,
        float fillRatio,
        float trailRatio,
        int trailColor,
        String label,
        int textColor
    ) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        // 1. Tubo vazio de fundo (com pontas de bronze intactas)
        mc.getTextureManager().bind(TEX_BAR_EMPTY);
        AbstractGui.blit(ms, x, y, w, h, 0.0F, 0.0F, BAR_TEX_W, BAR_TEX_H, BAR_TEX_W, BAR_TEX_H);

        float clampedFill = Math.max(0.0F, Math.min(1.0F, fillRatio));
        float clampedTrail = Math.max(clampedFill, Math.min(1.0F, trailRatio));

        float leftCapRatio = (float) BAR_INNER_START_PX / (float) BAR_TEX_W;
        float innerSpanRatio = (float) BAR_INNER_SPAN_PX / (float) BAR_TEX_W;
        int innerLeftX = x + Math.round(w * leftCapRatio);
        int innerFullW = Math.max(1, Math.round(w * innerSpanRatio));

        // 2. Rastro estilo ToroHealth ao perder recurso
        if (clampedTrail > clampedFill + 0.005F && trailColor != 0) {
            int curEndX = innerLeftX + Math.round(innerFullW * clampedFill);
            int trailEndX = innerLeftX + Math.round(innerFullW * clampedTrail);
            int innerTop = y + Math.max(2, Math.round(h * 0.20F));
            int innerBot = y + h - Math.max(2, Math.round(h * 0.20F));
            if (trailEndX > curEndX) {
                AbstractGui.fill(ms, curEndX, innerTop, trailEndX, innerBot, trailColor);
            }
        }

        // 3. Preenchimento colorido recortado dinamicamente dentro do tubo
        if (clampedFill > 0.003F) {
            int drawW = Math.max(1, Math.round(innerFullW * clampedFill));
            int uWidth = Math.max(1, Math.round(BAR_INNER_SPAN_PX * clampedFill));
            mc.getTextureManager().bind(fillTex);
            AbstractGui.blit(
                ms,
                innerLeftX,
                y,
                drawW,
                h,
                (float) BAR_INNER_START_PX,
                0.0F,
                uWidth,
                BAR_TEX_H,
                BAR_TEX_W,
                BAR_TEX_H
            );
        }

        // 4. Texto centralizado escalado para caber sempre dentro da barra
        drawCenteredScaledShadow(mc.font, ms, label, x + (w / 2), y + 3, innerFullW - 8, textColor);
    }

    private static void drawFittedInk(FontRenderer font, MatrixStack ms, String text, int x, int y, int maxWidth, int color) {
        int w = font.width(text);
        if (w <= maxWidth) {
            font.draw(ms, text, x, y, color);
            return;
        }
        float s = Math.max(0.55F, (float) maxWidth / (float) w);
        ms.pushPose();
        ms.translate(x, y + 1.0F, 0.0F);
        ms.scale(s, s, 1.0F);
        font.draw(ms, text, 0, 0, color);
        ms.popPose();
    }

    private static void drawCenteredScaledInk(FontRenderer font, MatrixStack ms, String text, int centerX, int y, int maxWidth, int color, boolean shadow) {
        int w = font.width(text);
        float s = w > maxWidth && w > 0 ? Math.max(0.50F, (float) maxWidth / (float) w) : 1.0F;
        ms.pushPose();
        ms.translate(centerX, y + (s < 1.0F ? 1.0F : 0.0F), 0.0F);
        ms.scale(s, s, 1.0F);
        float drawX = -w / 2.0F;
        if (shadow) {
            font.drawShadow(ms, text, drawX, 0, color);
        } else {
            font.draw(ms, text, drawX, 0, color);
        }
        ms.popPose();
    }

    private static void drawCenteredScaledShadow(FontRenderer font, MatrixStack ms, String text, int centerX, int y, int maxWidth, int color) {
        drawCenteredScaledInk(font, ms, text, centerX, y, maxWidth, color, true);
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

    private static String getCompactClanName(ClanType clan) {
        return clan == ClanType.SEM_CLA ? "Sem Clã" : clan.getDisplayName();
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
}
