package com.auromoria.naruto.client.gui;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.client.ClientNinjaData;
import com.auromoria.naruto.core.ClanType;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.NinjaStat;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.core.passive.PassiveNode;
import com.auromoria.naruto.core.passive.PassiveRegistry;
import com.auromoria.naruto.core.skill.SkillNode;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.auromoria.naruto.network.AllocateFreeBonusPacket;
import com.auromoria.naruto.network.ModNetwork;
import com.auromoria.naruto.network.SelectSkillPacket;
import com.auromoria.naruto.network.UnlockPassivePacket;
import com.auromoria.naruto.network.UnlockSkillPacket;
import com.auromoria.naruto.network.UpgradeStatPacket;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MainWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class NinjaMenuScreen extends Screen {
    private static final ResourceLocation TEX_MENU_STATUS = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/menu_status.png");
    private static final ResourceLocation TEX_MENU_SKILL_TREE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/menu_skill_tree.png");
    private static final ResourceLocation TEX_MENU_PASSIVE_TREE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/menu_passive_tree.png");

    private static final ResourceLocation TEX_NODE_PASSIVE_LOCKED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_passive_locked.png");
    private static final ResourceLocation TEX_NODE_PASSIVE_AVAILABLE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_passive_available.png");
    private static final ResourceLocation TEX_NODE_PASSIVE_UNLOCKED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_passive_unlocked.png");
    private static final ResourceLocation TEX_NODE_PASSIVE_SELECTED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_passive_selected.png");

    private static final ResourceLocation TEX_NODE_SKILL_LOCKED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_skill_locked.png");
    private static final ResourceLocation TEX_NODE_SKILL_AVAILABLE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_skill_available.png");
    private static final ResourceLocation TEX_NODE_SKILL_UNLOCKED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_skill_unlocked.png");
    private static final ResourceLocation TEX_NODE_SKILL_SELECTED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/node_skill_selected.png");

    private static final ResourceLocation TEX_TRAIL_LOCKED = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/trail_locked.png");
    private static final ResourceLocation TEX_TRAIL_AVAILABLE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/trail_available.png");
    private static final ResourceLocation TEX_TRAIL_ACTIVE_GOLD = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/trail_active_gold.png");
    private static final ResourceLocation TEX_TRAIL_ACTIVE_BLUE = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "textures/gui/trail_active_blue.png");

    private static final int BASE_W = 360;
    private static final int BASE_H = 249;
    private static final int TOOLTIP_MAX_WIDTH = 225;

    private static final float DESIGN_CENTER_X = 168.0F;
    private static final float DESIGN_CENTER_Y = 74.0F;
    private static final float MIN_ZOOM = 0.65F;
    private static final float MAX_ZOOM = 2.25F;

    private enum Tab {
        STATUS("Status"),
        SKILL_TREE("Habilidades"),
        PASSIVE_TREE("Passivas");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private Tab currentTab = Tab.STATUS;
    private float uiScale = 1.0F;
    private int panelW = BASE_W;
    private int panelH = BASE_H;
    private int panelLeft;
    private int panelTop;

    private int treeBoxLeft;
    private int treeBoxTop;
    private int treeBoxW;
    private int treeBoxH;

    private float treeZoom = 0.88F;
    private float treePanX = 0.0F;
    private float treePanY = 0.0F;
    private boolean isDraggingTree = false;
    private boolean dragMovedThreshold = false;
    private double dragStartX;
    private double dragStartY;

    private int selectedStep = 1;
    private boolean allocateFreeMode = false;

    private ThemedButton clanButton;
    private ThemedButton allocModeButton;
    private ThemedButton zoomInButton;
    private ThemedButton zoomOutButton;
    private ThemedButton zoomResetButton;
    private final Map<Tab, ThemedButton> tabButtons = new EnumMap<>(Tab.class);
    private final Map<Integer, ThemedButton> stepButtons = new java.util.HashMap<>();
    private final List<StatUpgradeButton> statButtons = new ArrayList<>();

    public NinjaMenuScreen() {
        super(new StringTextComponent("Auromoria Naruto - Menu RPG"));
    }

    @Override
    protected void init() {
        super.init();
        this.uiScale = Math.min(1.0F, Math.min((this.width - 12.0F) / BASE_W, (this.height - 8.0F) / BASE_H));
        this.panelW = Math.round(BASE_W * uiScale);
        this.panelH = Math.round(BASE_H * uiScale);
        this.panelLeft = (this.width - panelW) / 2;
        this.panelTop = (this.height - panelH) / 2;

        tabButtons.clear();
        stepButtons.clear();
        statButtons.clear();

        // Placa escura superior abaixo do pergaminho -> botão Ver/Escolher Clã
        clanButton = addButton(new ThemedButton(
            sx(137), sy(43), sw(86), sh(18),
            new StringTextComponent("Clã"),
            ThemedButton.Style.DARK_PLAQUE_OVERLAY,
            b -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new ClanSelectionScreen(this));
                }
            }
        ));

        // Botões das 3 abas (posições ajustadas por aba em updateTabBounds)
        for (Tab tab : Tab.values()) {
            ThemedButton btn = addButton(new ThemedButton(
                sx(52), sy(66), sw(82), sh(19),
                new StringTextComponent(tab.label),
                ThemedButton.Style.TAB_OVERLAY,
                b -> switchTab(tab)
            ));
            tabButtons.put(tab, btn);
        }

        // 5 linhas de status (alinhadas exatamente aos 5 botões '+' de menu_status.png)
        NinjaStat[] stats = NinjaStat.values();
        for (int i = 0; i < stats.length; i++) {
            NinjaStat stat = stats[i];
            int rowBaseY = 97 + (i * 15);
            ThemedButton plusBtn = addButton(new ThemedButton(
                sx(285), sy(rowBaseY - 1), sw(15), sh(12),
                new StringTextComponent("+"),
                ThemedButton.Style.PLUS_OVERLAY,
                b -> {
                    INinjaData current = ClientNinjaData.get();
                    if (allocateFreeMode && current.getClan() == ClanType.SEM_CLA && current.getUnspentFreeStatBonuses() > 0) {
                        ModNetwork.CHANNEL.sendToServer(new AllocateFreeBonusPacket(stat, selectedStep));
                    } else {
                        ModNetwork.CHANNEL.sendToServer(new UpgradeStatPacket(stat, selectedStep));
                    }
                }
            ));
            statButtons.add(new StatUpgradeButton(stat, plusBtn, rowBaseY));
        }

        // Seletor de passo (+1 / +5 / +10) e Modo (TP / Bônus Livre) abaixo das 5 linhas
        int[] steps = {1, 5, 10};
        for (int i = 0; i < steps.length; i++) {
            final int amt = steps[i];
            ThemedButton stepBtn = addButton(new ThemedButton(
                sx(145 + i * 28), sy(180), sw(25), sh(14),
                new StringTextComponent("+" + amt),
                ThemedButton.Style.MINI_WOOD,
                b -> {
                    this.selectedStep = amt;
                    refreshButtonsState();
                }
            ));
            stepButtons.put(amt, stepBtn);
        }

        allocModeButton = addButton(new ThemedButton(
            sx(232), sy(180), sw(72), sh(14),
            new StringTextComponent("Modo: TP"),
            ThemedButton.Style.MINI_WOOD,
            b -> {
                this.allocateFreeMode = !this.allocateFreeMode;
                refreshButtonsState();
            }
        ));

        // Controles de zoom/reset no canto superior direito da árvore
        zoomOutButton = addButton(new ThemedButton(
            sx(281), sy(93), sw(14), sh(13),
            new StringTextComponent("-"),
            ThemedButton.Style.MINI_WOOD,
            b -> adjustZoom(1.0F / 1.18F)
        ));
        zoomInButton = addButton(new ThemedButton(
            sx(297), sy(93), sw(14), sh(13),
            new StringTextComponent("+"),
            ThemedButton.Style.MINI_WOOD,
            b -> adjustZoom(1.18F)
        ));
        zoomResetButton = addButton(new ThemedButton(
            sx(313), sy(93), sw(14), sh(13),
            new StringTextComponent("R"),
            ThemedButton.Style.MINI_WOOD,
            b -> resetTreeViewport()
        ));

        updateTabAndBoxBounds();
        refreshButtonsState();
    }

    private void switchTab(Tab tab) {
        if (this.currentTab != tab) {
            this.currentTab = tab;
            this.isDraggingTree = false;
            resetTreeViewport();
            updateTabAndBoxBounds();
            refreshButtonsState();
        }
    }

    private void resetTreeViewport() {
        this.treeZoom = 0.88F;
        this.treePanX = 0.0F;
        this.treePanY = 0.0F;
    }

    private void adjustZoom(float factor) {
        this.treeZoom = clampZoom(this.treeZoom * factor);
    }

    private static float clampZoom(float z) {
        return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, z));
    }

    private void clampTreePan() {
        float maxX = 185.0F * treeZoom;
        float maxY = 105.0F * treeZoom;
        treePanX = Math.max(-maxX, Math.min(maxX, treePanX));
        treePanY = Math.max(-maxY, Math.min(maxY, treePanY));
    }

    private void updateTabAndBoxBounds() {
        if (currentTab == Tab.STATUS) {
            setButtonRect(tabButtons.get(Tab.STATUS), 51, 66, 83, 20);
            setButtonRect(tabButtons.get(Tab.SKILL_TREE), 137, 66, 83, 20);
            setButtonRect(tabButtons.get(Tab.PASSIVE_TREE), 223, 66, 84, 20);
            setButtonRect(clanButton, 137, 43, 86, 18);
            this.treeBoxLeft = sx(27);
            this.treeBoxTop = sy(91);
            this.treeBoxW = sw(305);
            this.treeBoxH = sh(131);
        } else {
            // Skill Tree e Passive Tree compartilham exatamente a mesma geometria de janela, abas e área da árvore
            setButtonRect(tabButtons.get(Tab.STATUS), 61, 65, 78, 19);
            setButtonRect(tabButtons.get(Tab.SKILL_TREE), 141, 65, 78, 19);
            setButtonRect(tabButtons.get(Tab.PASSIVE_TREE), 221, 65, 78, 19);
            setButtonRect(clanButton, 137, 43, 86, 18);
            this.treeBoxLeft = sx(27);
            this.treeBoxTop = sy(91);
            this.treeBoxW = sw(305);
            this.treeBoxH = sh(131);
        }

        if (zoomOutButton != null) {
            setButtonRect(zoomOutButton, 281, 94, 14, 13);
            setButtonRect(zoomInButton, 297, 94, 14, 13);
            setButtonRect(zoomResetButton, 313, 94, 14, 13);
        }
    }

    private void setButtonRect(Button btn, int bx, int by, int bw, int bh) {
        if (btn == null) {
            return;
        }
        btn.x = sx(bx);
        btn.y = sy(by);
        btn.setWidth(sw(bw));
        btn.setHeight(sh(bh));
    }

    private void refreshButtonsState() {
        INinjaData data = ClientNinjaData.get();
        int tp = data.getTpPoints();

        if (clanButton != null) {
            clanButton.setMessage(new StringTextComponent(data.hasChosenClan() ? "Ver Clãs" : "Escolher Clã"));
        }

        for (Map.Entry<Tab, ThemedButton> entry : tabButtons.entrySet()) {
            boolean isCurrent = entry.getKey() == currentTab;
            entry.getValue().active = !isCurrent;
            entry.getValue().setSelectedVisual(isCurrent);
        }

        boolean onStatusTab = currentTab == Tab.STATUS;
        boolean onTreeTab = !onStatusTab;
        boolean isSemCla = data.getClan() == ClanType.SEM_CLA;
        int freeLeft = data.getUnspentFreeStatBonuses();
        if (!isSemCla || freeLeft <= 0) {
            allocateFreeMode = false;
        }
        if (allocModeButton != null) {
            allocModeButton.visible = onStatusTab && isSemCla;
            allocModeButton.active = freeLeft > 0;
            allocModeButton.setSelectedVisual(allocateFreeMode);
            allocModeButton.setMessage(new StringTextComponent(
                allocateFreeMode ? "Modo: Bônus (" + freeLeft + ")" : "Modo: TP (" + freeLeft + ")"
            ));
        }

        for (Map.Entry<Integer, ThemedButton> entry : stepButtons.entrySet()) {
            entry.getValue().visible = onStatusTab;
            entry.getValue().setSelectedVisual(entry.getKey() == selectedStep);
        }

        int nextCost = data.getNextStatUpgradeCost();
        for (StatUpgradeButton entry : statButtons) {
            entry.button.visible = onStatusTab;
            int currentTotal = data.getEffectiveStat(entry.stat);
            boolean canUpgrade = onStatusTab
                && currentTotal < entry.stat.getMaxBasePoints()
                && (allocateFreeMode ? freeLeft > 0 : (tp >= nextCost && data.getBaseStat(entry.stat) < entry.stat.getMaxBasePoints()));
            entry.button.active = canUpgrade;
        }

        if (zoomInButton != null) {
            zoomInButton.visible = onTreeTab;
            zoomOutButton.visible = onTreeTab;
            zoomResetButton.visible = onTreeTab;
        }
    }

    @Override
    public void tick() {
        super.tick();
        refreshButtonsState();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0 && currentTab != Tab.STATUS) {
            // Setas das barras de rolagem laterais/inferiores desenhadas na arte
            if (handleTreeScrollbarClick(mouseX, mouseY)) {
                return true;
            }
            if (isMouseOver((int) mouseX, (int) mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)) {
                this.isDraggingTree = true;
                this.dragMovedThreshold = false;
                this.dragStartX = mouseX;
                this.dragStartY = mouseY;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && isDraggingTree && currentTab != Tab.STATUS) {
            if (!dragMovedThreshold && Math.hypot(mouseX - dragStartX, mouseY - dragStartY) > 3.5D) {
                dragMovedThreshold = true;
            }
            if (dragMovedThreshold) {
                treePanX += (float) (dragX / uiScale);
                treePanY += (float) (dragY / uiScale);
                clampTreePan();
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && isDraggingTree) {
            boolean wasDrag = dragMovedThreshold;
            this.isDraggingTree = false;
            this.dragMovedThreshold = false;
            if (!wasDrag && isMouseOver((int) mouseX, (int) mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)) {
                handleTreeNodeClick((int) mouseX, (int) mouseY);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (currentTab != Tab.STATUS && isMouseOver((int) mouseX, (int) mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)) {
            float oldZoom = treeZoom;
            float factor = delta > 0 ? 1.12F : (1.0F / 1.12F);
            float newZoom = clampZoom(oldZoom * factor);
            if (Math.abs(newZoom - oldZoom) > 0.001F) {
                float cx = treeBoxLeft + (treeBoxW / 2.0F);
                float cy = treeBoxTop + (treeBoxH / 2.0F);
                float dx = (float) (mouseX - cx) / uiScale;
                float dy = (float) (mouseY - cy) / uiScale;
                float worldX = (dx - treePanX) / oldZoom;
                float worldY = (dy - treePanY) / oldZoom;
                treeZoom = newZoom;
                treePanX = dx - (worldX * newZoom);
                treePanY = dy - (worldY * newZoom);
                clampTreePan();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    private boolean handleTreeScrollbarClick(double mouseX, double mouseY) {
        // Seta lateral direita (em ambos Skill Tree e Passive Tree unificados)
        if (isMouseOver((int) mouseX, (int) mouseY, sx(335), sy(138), sw(16), sh(36))) {
            treePanX -= 36.0F;
            clampTreePan();
            playClick();
            return true;
        }
        // Seta inferior central
        if (isMouseOver((int) mouseX, (int) mouseY, sx(158), sy(230), sw(44), sh(15))) {
            treePanY -= 28.0F;
            clampTreePan();
            playClick();
            return true;
        }
        return false;
    }

    private void handleTreeNodeClick(int mouseX, int mouseY) {
        INinjaData data = ClientNinjaData.get();
        if (currentTab == Tab.PASSIVE_TREE) {
            PassiveNode clicked = findHoveredPassive(mouseX, mouseY);
            if (clicked != null && clicked.canUnlock(data)) {
                playClick();
                ModNetwork.CHANNEL.sendToServer(new UnlockPassivePacket(clicked.getId()));
            }
        } else if (currentTab == Tab.SKILL_TREE) {
            SkillNode clicked = findHoveredSkill(mouseX, mouseY);
            if (clicked != null) {
                if (clicked.canUnlock(data)) {
                    playClick();
                    ModNetwork.CHANNEL.sendToServer(new UnlockSkillPacket(clicked.getId()));
                } else if (data.hasSkill(clicked.getId()) && clicked.isSelectable()) {
                    playClick();
                    ModNetwork.CHANNEL.sendToServer(new SelectSkillPacket(clicked.getId()));
                }
            }
        }
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        ResourceLocation bgTex = currentTab == Tab.STATUS
            ? TEX_MENU_STATUS
            : (currentTab == Tab.SKILL_TREE ? TEX_MENU_SKILL_TREE : TEX_MENU_PASSIVE_TREE);
        this.minecraft.getTextureManager().bind(bgTex);
        AbstractGui.blit(ms, panelLeft, panelTop, panelW, panelH, 0.0F, 0.0F, 256, 256, 256, 256);

        INinjaData data = ClientNinjaData.get();
        String playerName = this.minecraft != null && this.minecraft.player != null
            ? this.minecraft.player.getName().getString()
            : "Shinobi";

        int titleY = sy(16);
        drawCenteredFittedInk(this.font, ms, "Auromoria Naruto — " + playerName, panelLeft + (panelW / 2), titleY, sw(148), 0xFF2B1E14);

        if (currentTab == Tab.STATUS) {
            renderStatusTab(ms, data, mouseX, mouseY);
        } else if (currentTab == Tab.SKILL_TREE) {
            renderSkillTreeTab(ms, data, mouseX, mouseY);
        } else {
            renderPassiveTreeTab(ms, data, mouseX, mouseY);
        }

        // Renderiza botões customizados (tabs, Ver Clãs, +, passo, zoom)
        super.render(ms, mouseX, mouseY, partialTicks);

        // Indicador de zoom discreto em placa de madeira no canto superior esquerdo da árvore
        if (currentTab != Tab.STATUS) {
            int zx = treeBoxLeft + sw(4);
            int zy = treeBoxTop + sh(3);
            int zw = sw(28);
            int zh = sh(12);
            AbstractGui.fill(ms, zx, zy, zx + zw, zy + zh, 0xFF7A5D38);
            AbstractGui.fill(ms, zx + 1, zy + 1, zx + zw - 1, zy + zh - 1, 0xE6362619);
            String zoomStr = Math.round(treeZoom * 100.0F) + "%";
            drawCenteredFittedShadow(this.font, ms, zoomStr, zx + (zw / 2), zy + sh(2), zw - 4, 0xFFF4E6CC);
        }

        renderHoverTooltips(ms, data, mouseX, mouseY);
        RenderSystem.disableBlend();
    }

    private void renderStatusTab(MatrixStack ms, INinjaData data, int mouseX, int mouseY) {
        ClanType clan = data.getClan();

        // Retrato 3D do personagem dentro do quadro da esquerda (x=57..133, y=94..152)
        if (this.minecraft != null && this.minecraft.player != null) {
            int entityX = sx(94);
            int entityFootY = sy(148);
            int entityScale = Math.max(17, Math.round(26 * uiScale));
            InventoryScreen.renderEntityInInventory(
                entityX,
                entityFootY,
                entityScale,
                (float) (entityX - mouseX),
                (float) ((entityFootY - (entityScale * 1.4F)) - mouseY),
                this.minecraft.player
            );
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        // Monograma do clã no octógono inferior esquerdo do retrato + nome do player na faixa
        drawCenteredFittedInk(this.font, ms, getClanMonogram(clan), sx(72), sy(167), sw(11), getClanInkColor(clan));
        String playerName = this.minecraft != null && this.minecraft.player != null ? this.minecraft.player.getName().getString() : "Shinobi";
        drawCenteredFittedInk(this.font, ms, playerName, sx(104), sy(167), sw(48), 0xFF2B1E14);

        // 3 caixas empilhadas à esquerda (Clã, TP, Chakra)
        String clanLine = "Clã: " + (clan == ClanType.SEM_CLA ? "Sem Clã" : clan.getDisplayName());
        drawFittedInk(this.font, ms, clanLine, sx(65), sy(189), sw(64), getClanInkColor(clan));
        drawFittedInk(this.font, ms, "TP: " + data.getTpPoints(), sx(65), sy(203), sw(64), 0xFF1B5E20);
        String ckLine = "CK: " + Math.round(data.getCurrentChakra()) + "/" + Math.round(data.getMaxChakra());
        drawFittedInk(this.font, ms, ckLine, sx(65), sy(217), sw(64), 0xFF124E78);

        // 5 linhas de status à direita
        NinjaStat[] stats = NinjaStat.values();
        for (int i = 0; i < stats.length; i++) {
            NinjaStat stat = stats[i];
            int rowBaseY = 97 + (i * 15);
            int rowY = sy(rowBaseY);

            boolean hovered = isMouseOver(mouseX, mouseY, sx(144), rowY - 1, sw(139), sh(12));
            if (hovered) {
                AbstractGui.fill(ms, sx(145), rowY - 1, sx(283), rowY + sh(10), 0x26D9822B);
            }

            int base = data.getBaseStat(stat);
            int clanBonus = data.getClanOrFreeStatBonus(stat);
            int rawTotal = data.getEffectiveStat(stat);
            int itemBonus = data.getEffectiveItemStatBonus(stat);

            String label = stat.getShortName() + " | " + getShortStatName(stat);
            StringBuilder valueBuilder = new StringBuilder();
            valueBuilder.append(rawTotal);
            if (clanBonus > 0) {
                valueBuilder.append(" (").append(base).append("+").append(clanBonus).append(")");
            }
            if (itemBonus > 0) {
                valueBuilder.append(" +").append(itemBonus).append("i");
            }

            int textY = sy(98.5D + (i * 15.0D));
            drawFittedInk(this.font, ms, label, sx(156), textY, sw(64), 0xFF2B1E14);
            drawFittedInk(this.font, ms, valueBuilder.toString(), sx(223), textY, sw(57), 0xFF124E78);
        }

        // Rodapé centralizado na barra inferior direita (y=214..226)
        String footer = "Próx. ponto: " + data.getNextStatUpgradeCost() + " TP  |  Total upado: " + data.getTotalAllocatedStats();
        drawCenteredFittedInk(this.font, ms, footer, sx(224), sy(216), sw(144), 0xFF2B1E14);
    }

    private void renderSkillTreeTab(MatrixStack ms, INinjaData data, int mouseX, int mouseY) {
        enableTreeScissor();

        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data) || node.getParentId() == null) {
                continue;
            }
            SkillNode parent = SkillRegistry.get(node.getParentId());
            if (parent == null || !parent.meetsClanRequirement(data)) {
                continue;
            }
            int x1 = Math.round(getNodeScreenX(parent.getUiX()));
            int y1 = Math.round(getNodeScreenY(parent.getUiY()));
            int x2 = Math.round(getNodeScreenX(node.getUiX()));
            int y2 = Math.round(getNodeScreenY(node.getUiY()));

            boolean bothUnlocked = data.hasSkill(parent.getId()) && data.hasSkill(node.getId());
            boolean parentUnlocked = data.hasSkill(parent.getId());
            ResourceLocation trailTex = bothUnlocked ? TEX_TRAIL_ACTIVE_GOLD : (parentUnlocked ? TEX_TRAIL_AVAILABLE : TEX_TRAIL_LOCKED);
            drawTexturedSteppedTrail(ms, x1, y1, x2, y2, trailTex, bothUnlocked || parentUnlocked ? 12 : 7);
        }

        String selectedId = data.getSelectedSkillId();
        int visibleTotal = 0;
        int visibleUnlocked = 0;
        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            visibleTotal++;
            float cx = getNodeScreenX(node.getUiX());
            float cy = getNodeScreenY(node.getUiY());
            boolean unlocked = data.hasSkill(node.getId());
            if (unlocked) {
                visibleUnlocked++;
            }
            boolean dojutsuOn = unlocked && ((SkillRegistry.UCHIHA_SHARINGAN.equals(node.getId()) && data.isSharinganActive())
                || (SkillRegistry.HYUGA_BYAKUGAN.equals(node.getId()) && data.isByakuganActive())
                || (SkillRegistry.SENJU_MODO_ASHURA.equals(node.getId()) && data.isAshuraModeActive()));
            boolean selected = unlocked && (node.getId().equals(selectedId) || dojutsuOn);
            boolean available = node.canUnlock(data);
            boolean hovered = isMouseOver((int) mouseX, (int) mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)
                && isPointOverNode(mouseX, mouseY, cx, cy);

            ResourceLocation nodeTex;
            int tagColor;
            if (selected) {
                nodeTex = TEX_NODE_SKILL_SELECTED;
                tagColor = 0xFF2B1808;
            } else if (unlocked) {
                nodeTex = TEX_NODE_SKILL_UNLOCKED;
                tagColor = 0xFF2B1E14;
            } else if (available) {
                nodeTex = TEX_NODE_SKILL_AVAILABLE;
                tagColor = 0xFF144225;
            } else {
                nodeTex = TEX_NODE_SKILL_LOCKED;
                tagColor = 0xFF3E352D;
            }

            drawTreeNodeSprite(ms, cx, cy, nodeTex, node.getShortTag(), tagColor, hovered, unlocked || available || selected);
        }

        disableScissor();

        String footer = "Arraste: mover  |  Scroll: zoom  |  Clique: liberar/equipar (" + visibleUnlocked + "/" + visibleTotal + ")";
        drawTreeFooterPlaque(ms, footer);
    }

    private void renderPassiveTreeTab(MatrixStack ms, INinjaData data, int mouseX, int mouseY) {
        enableTreeScissor();

        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data) || node.getParentId() == null) {
                continue;
            }
            PassiveNode parent = PassiveRegistry.get(node.getParentId());
            if (parent == null || !parent.meetsClanRequirement(data)) {
                continue;
            }
            int x1 = Math.round(getNodeScreenX(parent.getUiX()));
            int y1 = Math.round(getNodeScreenY(parent.getUiY()));
            int x2 = Math.round(getNodeScreenX(node.getUiX()));
            int y2 = Math.round(getNodeScreenY(node.getUiY()));

            boolean bothUnlocked = data.hasPassive(parent.getId()) && data.hasPassive(node.getId());
            boolean parentUnlocked = data.hasPassive(parent.getId());
            ResourceLocation trailTex = bothUnlocked ? TEX_TRAIL_ACTIVE_BLUE : (parentUnlocked ? TEX_TRAIL_AVAILABLE : TEX_TRAIL_LOCKED);
            drawTexturedSteppedTrail(ms, x1, y1, x2, y2, trailTex, bothUnlocked || parentUnlocked ? 12 : 7);
        }

        int visibleTotal = 0;
        int visibleUnlocked = 0;
        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            visibleTotal++;
            float cx = getNodeScreenX(node.getUiX());
            float cy = getNodeScreenY(node.getUiY());
            boolean unlocked = data.hasPassive(node.getId());
            if (unlocked) {
                visibleUnlocked++;
            }
            boolean available = node.canUnlock(data);
            boolean hovered = isMouseOver((int) mouseX, (int) mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)
                && isPointOverNode(mouseX, mouseY, cx, cy);

            ResourceLocation nodeTex;
            int tagColor;
            if (unlocked) {
                nodeTex = TEX_NODE_PASSIVE_UNLOCKED;
                tagColor = 0xFF2B1E14;
            } else if (available) {
                nodeTex = TEX_NODE_PASSIVE_AVAILABLE;
                tagColor = 0xFF144225;
            } else {
                nodeTex = TEX_NODE_PASSIVE_LOCKED;
                tagColor = 0xFF3E352D;
            }

            drawTreeNodeSprite(ms, cx, cy, nodeTex, node.getShortTag(), tagColor, hovered, unlocked || available);
        }

        disableScissor();

        String footer = "Arraste: mover  |  Scroll: zoom  |  Passivas: " + visibleUnlocked + "/" + visibleTotal;
        drawTreeFooterPlaque(ms, footer);
    }

    private void drawTreeFooterPlaque(MatrixStack ms, String footer) {
        int pillW = sw(250);
        int pillH = sh(12);
        int pillX = treeBoxLeft + ((treeBoxW - pillW) / 2);
        int pillY = treeBoxTop + treeBoxH - pillH - sh(2);
        AbstractGui.fill(ms, pillX, pillY, pillX + pillW, pillY + pillH, 0xFF7A5D38);
        AbstractGui.fill(ms, pillX + 1, pillY + 1, pillX + pillW - 1, pillY + pillH - 1, 0xE6362619);
        drawCenteredFittedShadow(this.font, ms, footer, pillX + (pillW / 2), pillY + sh(2), pillW - 8, 0xFFF4E6CC);
    }

    private void drawTreeNodeSprite(
        MatrixStack ms,
        float cx,
        float cy,
        ResourceLocation tex,
        String tag,
        int tagColor,
        boolean hovered,
        boolean readableOpenCenter
    ) {
        float size = 25.0F * treeZoom * uiScale * (hovered ? 1.09F : 1.0F);
        int drawSize = Math.max(12, Math.round(size));
        int left = Math.round(cx - drawSize / 2.0F);
        int top = Math.round(cy - drawSize / 2.0F);

        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(tex);
        AbstractGui.blit(ms, left, top, drawSize, drawSize, 0.0F, 0.0F, 288, 288, 288, 288);

        float textScale = Math.max(0.55F, Math.min(1.35F, treeZoom * uiScale * (readableOpenCenter ? 0.90F : 0.72F)));
        int tw = this.font.width(tag);
        ms.pushPose();
        ms.translate(cx, cy - (4.0F * textScale), 0.0F);
        ms.scale(textScale, textScale, 1.0F);
        if (readableOpenCenter) {
            this.font.draw(ms, tag, -tw / 2.0F, 0.0F, tagColor);
        } else {
            this.font.drawShadow(ms, tag, -tw / 2.0F, 0.0F, 0xFFDAD2C5);
        }
        ms.popPose();
    }

    private void drawTexturedSteppedTrail(MatrixStack ms, int x1, int y1, int x2, int y2, ResourceLocation trailTex, int baseThicknessPx) {
        int thickness = Math.max(4, Math.round(baseThicknessPx * treeZoom * uiScale));
        int midX = (x1 + x2) / 2;
        this.minecraft.getTextureManager().bind(trailTex);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

        drawHorizontalTrailSegment(ms, x1, midX, y1, thickness);
        drawVerticalTrailSegment(ms, midX, y1, y2, thickness);
        drawHorizontalTrailSegment(ms, midX, x2, y2, thickness);
    }

    private static void drawHorizontalTrailSegment(MatrixStack ms, int x1, int x2, int y, int thickness) {
        int minX = Math.min(x1, x2);
        int len = Math.abs(x2 - x1);
        if (len <= 0) {
            return;
        }
        AbstractGui.blit(ms, minX, y - (thickness / 2), len, thickness, 0.0F, 0.0F, 256, 256, 256, 256);
    }

    private static void drawVerticalTrailSegment(MatrixStack ms, int x, int y1, int y2, int thickness) {
        int minY = Math.min(y1, y2);
        int len = Math.abs(y2 - y1);
        if (len <= 0) {
            return;
        }
        ms.pushPose();
        ms.translate(x + (thickness / 2.0F), minY, 0.0F);
        ms.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
        AbstractGui.blit(ms, 0, 0, len, thickness, 0.0F, 0.0F, 256, 256, 256, 256);
        ms.popPose();
    }

    private void enableTreeScissor() {
        MainWindow win = this.minecraft.getWindow();
        double scale = win.getGuiScale();
        int sxPx = (int) Math.floor(treeBoxLeft * scale);
        int syPx = (int) Math.floor(win.getHeight() - ((treeBoxTop + treeBoxH) * scale));
        int swPx = (int) Math.ceil(treeBoxW * scale);
        int shPx = (int) Math.ceil(treeBoxH * scale);
        RenderSystem.enableScissor(Math.max(0, sxPx), Math.max(0, syPx), Math.max(1, swPx), Math.max(1, shPx));
    }

    private static void disableScissor() {
        RenderSystem.disableScissor();
    }

    private float getNodeScreenX(int uiX) {
        float centerX = treeBoxLeft + (treeBoxW / 2.0F);
        return centerX + (((uiX - DESIGN_CENTER_X) * treeZoom) + treePanX) * uiScale;
    }

    private float getNodeScreenY(int uiY) {
        float centerY = treeBoxTop + (treeBoxH / 2.0F);
        return centerY + (((uiY - DESIGN_CENTER_Y) * treeZoom) + treePanY) * uiScale;
    }

    private boolean isPointOverNode(int mouseX, int mouseY, float cx, float cy) {
        float halfHit = 10.5F * treeZoom * uiScale;
        return mouseX >= cx - halfHit && mouseX <= cx + halfHit && mouseY >= cy - halfHit && mouseY <= cy + halfHit;
    }

    private PassiveNode findHoveredPassive(int mouseX, int mouseY) {
        if (!isMouseOver(mouseX, mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)) {
            return null;
        }
        INinjaData data = ClientNinjaData.get();
        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            if (isPointOverNode(mouseX, mouseY, getNodeScreenX(node.getUiX()), getNodeScreenY(node.getUiY()))) {
                return node;
            }
        }
        return null;
    }

    private SkillNode findHoveredSkill(int mouseX, int mouseY) {
        if (!isMouseOver(mouseX, mouseY, treeBoxLeft, treeBoxTop, treeBoxW, treeBoxH)) {
            return null;
        }
        INinjaData data = ClientNinjaData.get();
        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            if (isPointOverNode(mouseX, mouseY, getNodeScreenX(node.getUiX()), getNodeScreenY(node.getUiY()))) {
                return node;
            }
        }
        return null;
    }

    private void renderHoverTooltips(MatrixStack ms, INinjaData data, int mouseX, int mouseY) {
        if (currentTab == Tab.STATUS) {
            if (isMouseOver(mouseX, mouseY, sx(56), sy(187), sw(78), sh(12))
                || isMouseOver(mouseX, mouseY, sx(64), sy(163), sw(16), sh(16))) {
                renderWrappedTooltip(ms, buildClanTooltip(data), mouseX, mouseY);
                return;
            }
            for (StatUpgradeButton entry : statButtons) {
                int rowY = sy(entry.baseY);
                if (isMouseOver(mouseX, mouseY, sx(144), rowY - 1, sw(139), sh(12))) {
                    renderWrappedTooltip(ms, buildStatTooltip(data, entry.stat), mouseX, mouseY);
                    return;
                }
            }
        } else if (currentTab == Tab.PASSIVE_TREE) {
            PassiveNode hovered = findHoveredPassive(mouseX, mouseY);
            if (hovered != null) {
                renderWrappedTooltip(ms, buildPassiveTooltip(data, hovered), mouseX, mouseY);
            }
        } else if (currentTab == Tab.SKILL_TREE) {
            SkillNode hovered = findHoveredSkill(mouseX, mouseY);
            if (hovered != null) {
                renderWrappedTooltip(ms, buildSkillTooltip(data, hovered), mouseX, mouseY);
            }
        }
    }

    private List<ITextComponent> buildClanTooltip(INinjaData data) {
        ClanType clan = data.getClan();
        List<ITextComponent> lines = new ArrayList<>();
        lines.add(new StringTextComponent(clan.getDisplayName()).withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
        lines.add(new StringTextComponent(clan.getDescription()).withStyle(TextFormatting.GRAY));
        if (clan.getTpMultiplier() > 1.0F) {
            int pct = Math.round((clan.getTpMultiplier() - 1.0F) * 100.0F);
            lines.add(new StringTextComponent("Passiva de Clã: +" + pct + "% TP em missões/abates").withStyle(TextFormatting.GREEN));
        }
        if (clan == ClanType.SEM_CLA) {
            lines.add(new StringTextComponent("Desconto: -20% TP na árvore universal").withStyle(TextFormatting.GREEN));
            lines.add(new StringTextComponent("Pontos Bônus Livres: " + data.getAllocatedFreeStatBonuses() + "/" + data.getFreeStatBonusPool() + " (disponíveis: " + data.getUnspentFreeStatBonuses() + ")").withStyle(TextFormatting.AQUA));
        }
        for (NinjaStat stat : NinjaStat.values()) {
            int bonus = data.getClanOrFreeStatBonus(stat);
            if (bonus > 0) {
                lines.add(new StringTextComponent("+" + bonus + " " + stat.getDisplayName()).withStyle(TextFormatting.AQUA));
            }
        }
        return lines;
    }

    private List<ITextComponent> buildStatTooltip(INinjaData data, NinjaStat stat) {
        List<ITextComponent> lines = new ArrayList<>();
        int base = data.getBaseStat(stat);
        int clanBonus = data.getClanOrFreeStatBonus(stat);
        int effective = data.getEffectiveStat(stat);
        int itemBonus = data.getEffectiveItemStatBonus(stat);
        int combatEffective = data.getStatWithItemBonus(stat);
        String bonusTag = data.getClan() == ClanType.SEM_CLA ? "Livre" : "Clã";

        lines.add(new StringTextComponent(stat.getDisplayName() + " (" + stat.getShortName() + ")").withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
        lines.add(new StringTextComponent(stat.getLoreDescription()).withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent("Por ponto: " + stat.getEffectPerPoint()).withStyle(TextFormatting.GREEN));
        lines.add(new StringTextComponent("Bônus atual: " + formatCurrentBonus(data, stat, combatEffective)).withStyle(TextFormatting.AQUA));
        String itemPart = itemBonus > 0 ? " | Item: +" + itemBonus + " (Combate: " + combatEffective + ")" : "";
        lines.add(new StringTextComponent("Base: " + base + " | " + bonusTag + ": +" + clanBonus + " | Bruto: " + effective + itemPart).withStyle(TextFormatting.AQUA));
        lines.add(new StringTextComponent("Próx. ponto: " + data.getNextStatUpgradeCost() + " TP (passo selecionado: +" + selectedStep + ")").withStyle(TextFormatting.YELLOW));
        return lines;
    }

    private List<ITextComponent> buildPassiveTooltip(INinjaData data, PassiveNode node) {
        List<ITextComponent> lines = new ArrayList<>();
        lines.add(new StringTextComponent(node.getName()).withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
        lines.add(new StringTextComponent(node.getLoreDescription()).withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent("Efeito: " + node.getEffectSummary()).withStyle(TextFormatting.AQUA));

        if (data.hasPassive(node.getId())) {
            lines.add(new StringTextComponent("Status: DESBLOQUEADO").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
            return lines;
        }

        int tpCost = data.getEffectivePassiveTpCost(node);
        boolean enoughTp = data.getTpPoints() >= tpCost;
        String discountNote = tpCost < node.getTpCost() ? " (-20% Sem Clã)" : "";
        lines.add(new StringTextComponent("Custo: " + tpCost + " TP" + discountNote).withStyle(enoughTp ? TextFormatting.YELLOW : TextFormatting.RED));

        if (node.getParentId() != null) {
            PassiveNode parent = PassiveRegistry.get(node.getParentId());
            String parentName = parent != null ? parent.getName() : node.getParentId();
            boolean hasParent = node.hasParentUnlocked(data);
            lines.add(new StringTextComponent("Requer Passiva: " + parentName).withStyle(hasParent ? TextFormatting.GREEN : TextFormatting.RED));
        }

        if (node.getRequiredClan() != null) {
            boolean hasClan = node.meetsClanRequirement(data);
            lines.add(new StringTextComponent("Requer Clã: " + node.getRequiredClan().getDisplayName()).withStyle(hasClan ? TextFormatting.GREEN : TextFormatting.RED));
        }

        for (Map.Entry<NinjaStat, Integer> req : node.getStatRequirements().entrySet()) {
            boolean met = data.getEffectiveStat(req.getKey()) >= req.getValue();
            lines.add(new StringTextComponent("Requer " + req.getKey().getDisplayName() + ": " + req.getValue()).withStyle(met ? TextFormatting.GREEN : TextFormatting.RED));
        }

        if (node.canUnlock(data)) {
            lines.add(new StringTextComponent("Clique para desbloquear!").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
        }
        return lines;
    }

    private List<ITextComponent> buildSkillTooltip(INinjaData data, SkillNode node) {
        List<ITextComponent> lines = new ArrayList<>();
        lines.add(new StringTextComponent(node.getName()).withStyle(TextFormatting.GOLD, TextFormatting.BOLD));

        String kindLabel;
        if (node.getKind() == SkillNode.Kind.CHAKRA_CONTROL) {
            kindLabel = "Tipo: Controle de Chakra (automático)";
        } else if (node.getKind() == SkillNode.Kind.TOGGLE) {
            kindLabel = "Tipo: Dōjutsu Ativável ([G])";
        } else {
            kindLabel = "Tipo: Jutsu Ativo ([V])";
        }
        lines.add(new StringTextComponent(kindLabel).withStyle(TextFormatting.LIGHT_PURPLE));
        lines.add(new StringTextComponent(node.getLoreDescription()).withStyle(TextFormatting.GRAY));
        lines.add(new StringTextComponent("Efeito: " + node.getEffectSummary()).withStyle(TextFormatting.AQUA));

        if (SkillRegistry.getEffectiveChakraCost(node) > 0.0F || node.getCooldownTicks() > 0) {
            int cost = Math.round(SkillRegistry.getEffectiveChakraCost(node, data) * data.getChakraCostMultiplier());
            int cdSec = Math.round((SkillRegistry.getEffectiveCooldownTicks(node) * data.getEffectiveCooldownMultiplierForSkill(node.getId())) / 20.0F);
            lines.add(new StringTextComponent("Custo: " + cost + " Chakra | Recarga: " + cdSec + "s").withStyle(TextFormatting.BLUE));
        }

        if (data.hasSkill(node.getId())) {
            if (node.isDojutsuToggle()) {
                boolean active = (SkillRegistry.UCHIHA_SHARINGAN.equals(node.getId()) && data.isSharinganActive())
                    || (SkillRegistry.HYUGA_BYAKUGAN.equals(node.getId()) && data.isByakuganActive());
                if (active) {
                    lines.add(new StringTextComponent("Status: ATIVO (pressione [G] para desativar)").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
                } else {
                    lines.add(new StringTextComponent("Status: DESBLOQUEADO (pressione [G] para ativar)").withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
                }
            } else if (!node.isSelectable()) {
                lines.add(new StringTextComponent("Status: ATIVO AUTOMATICAMENTE").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
            } else if (node.getId().equals(data.getSelectedSkillId())) {
                lines.add(new StringTextComponent("Status: SELECIONADO (pressione [V] para usar)").withStyle(TextFormatting.GOLD, TextFormatting.BOLD));
            } else {
                lines.add(new StringTextComponent("DESBLOQUEADO - Clique para selecionar!").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
            }
            return lines;
        }

        int tpCost = data.getEffectiveSkillTpCost(node);
        boolean enoughTp = data.getTpPoints() >= tpCost;
        String discountNote = tpCost < node.getTpCost() ? " (-20% Sem Clã)" : "";
        lines.add(new StringTextComponent("Custo: " + tpCost + " TP" + discountNote).withStyle(enoughTp ? TextFormatting.YELLOW : TextFormatting.RED));

        if (node.getParentId() != null) {
            SkillNode parent = SkillRegistry.get(node.getParentId());
            String parentName = parent != null ? parent.getName() : node.getParentId();
            boolean hasParent = node.hasParentUnlocked(data);
            lines.add(new StringTextComponent("Requer Skill: " + parentName).withStyle(hasParent ? TextFormatting.GREEN : TextFormatting.RED));
        }

        if (node.getRequiredClan() != null) {
            boolean hasClan = node.meetsClanRequirement(data);
            lines.add(new StringTextComponent("Requer Clã: " + node.getRequiredClan().getDisplayName()).withStyle(hasClan ? TextFormatting.GREEN : TextFormatting.RED));
        }

        for (Map.Entry<NinjaStat, Integer> req : node.getStatRequirements().entrySet()) {
            boolean met = data.getEffectiveStat(req.getKey()) >= req.getValue();
            lines.add(new StringTextComponent("Requer " + req.getKey().getDisplayName() + ": " + req.getValue()).withStyle(met ? TextFormatting.GREEN : TextFormatting.RED));
        }

        if (node.canUnlock(data)) {
            lines.add(new StringTextComponent("Clique para desbloquear!").withStyle(TextFormatting.GREEN, TextFormatting.BOLD));
        }
        return lines;
    }

    private String formatCurrentBonus(INinjaData data, NinjaStat stat, int effective) {
        switch (stat) {
            case VITALIDADE:
                int defRedPct = (int) Math.round((1.0D - data.getDamageReductionMultiplier()) * 100.0D);
                return String.format("+%.1f Vida (X=%.1f | -%d%% Dano)", NinjaStatApplier.getHealthBonus(data), data.getDefenseFactorX(), defRedPct);
            case TAIJUTSU:
                return String.format("+%.1f Dano Corpo a Corpo", NinjaStatApplier.getAttackDamageBonus(data.getCurvedStat(NinjaStat.TAIJUTSU)));
            case AGILIDADE:
                int speedPct = (int) Math.round(NinjaStatApplier.getMoveSpeedBonus(effective, data.hasPassive(PassiveRegistry.PASSO_SILENCIOSO)) * 100.0D);
                int dodgePct = (int) Math.round(data.getDodgeChance() * 100.0D);
                int cdrPct = (int) Math.round(data.getCooldownReduction() * 100.0D);
                return String.format("+%d%% Vel. | %d%% Esq. | -%d%% CD", speedPct, dodgePct, cdrPct);
            case ESPIRITO:
                return String.format("%.0f Chakra Máximo (%.1f/s regen | %.1f/s [C])", data.getMaxChakra(), data.getChakraRegenPerSecond(), data.getChakraChargePerSecond());
            case NINJUTSU:
                int jutsuPct = Math.round((data.getNinjutsuMultiplier() - 1.0F) * 100.0F);
                return "+" + jutsuPct + "% Poder de Jutsu";
            default:
                return String.valueOf(effective);
        }
    }

    private void renderWrappedTooltip(MatrixStack matrixStack, List<ITextComponent> components, int mouseX, int mouseY) {
        List<IReorderingProcessor> wrapped = new ArrayList<>();
        for (ITextComponent component : components) {
            wrapped.addAll(this.font.split(component, TOOLTIP_MAX_WIDTH));
        }
        this.renderTooltip(matrixStack, wrapped, mouseX, mouseY);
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

    private static void drawCenteredFittedShadow(FontRenderer font, MatrixStack ms, String text, int centerX, int y, int maxWidth, int color) {
        int w = font.width(text);
        float s = w > maxWidth && w > 0 ? Math.max(0.50F, (float) maxWidth / (float) w) : 1.0F;
        ms.pushPose();
        ms.translate(centerX, y + (s < 1.0F ? 1.0F : 0.0F), 0.0F);
        ms.scale(s, s, 1.0F);
        font.drawShadow(ms, text, -w / 2.0F, 0, color);
        ms.popPose();
    }

    private static String getShortStatName(NinjaStat stat) {
        return stat == NinjaStat.ESPIRITO ? "Espírito" : stat.getDisplayName();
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

    private static final class StatUpgradeButton {
        private final NinjaStat stat;
        private final Button button;
        private final int baseY;

        private StatUpgradeButton(NinjaStat stat, Button button, int baseY) {
            this.stat = stat;
            this.button = button;
            this.baseY = baseY;
        }
    }

    private static final class ThemedButton extends Button {
        enum Style {
            DARK_PLAQUE_OVERLAY,
            TAB_OVERLAY,
            PLUS_OVERLAY,
            MINI_WOOD
        }

        private final Style style;
        private boolean selectedVisual = false;

        private ThemedButton(int x, int y, int width, int height, ITextComponent title, Style style, IPressable onPress) {
            super(x, y, width, height, title, onPress);
            this.style = style;
        }

        private void setSelectedVisual(boolean selectedVisual) {
            this.selectedVisual = selectedVisual;
        }

        @Override
        public void renderButton(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
            Minecraft mc = Minecraft.getInstance();
            FontRenderer font = mc.font;
            String label = this.getMessage().getString();
            boolean hovered = this.isHovered();

            if (style == Style.MINI_WOOD) {
                int bg = selectedVisual ? 0xFFC77D28 : (hovered && active ? 0xFF4F3826 : 0xFF362619);
                int border = selectedVisual ? 0xFFFFE082 : (hovered && active ? 0xFFC8A464 : 0xFF7A5D38);
                AbstractGui.fill(ms, this.x, this.y, this.x + this.width, this.y + this.height, border);
                AbstractGui.fill(ms, this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, bg);
                int txtColor = selectedVisual ? 0xFF231308 : (this.active ? 0xFFF4E6CC : 0xFF7A6D5E);
                drawCenteredLabel(font, ms, label, txtColor, !selectedVisual);
                return;
            }

            if (style == Style.PLUS_OVERLAY) {
                if (hovered && this.active) {
                    AbstractGui.fill(ms, this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, 0x33FFD166);
                } else if (!this.active) {
                    AbstractGui.fill(ms, this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, 0x661A120C);
                }
                return;
            }

            if (style == Style.TAB_OVERLAY) {
                if (hovered && !selectedVisual) {
                    AbstractGui.fill(ms, this.x + 2, this.y + 2, this.x + this.width - 2, this.y + this.height - 2, 0x26FFE082);
                }
                int color = selectedVisual ? 0xFF2B1808 : (hovered ? 0xFFFFE082 : 0xFFEAD9BA);
                drawCenteredLabel(font, ms, label, color, !selectedVisual);
                return;
            }

            // DARK_PLAQUE_OVERLAY
            if (hovered && this.active) {
                AbstractGui.fill(ms, this.x + 2, this.y + 2, this.x + this.width - 2, this.y + this.height - 2, 0x24FFE082);
            }
            drawCenteredLabel(font, ms, label, hovered ? 0xFFFFFFFF : 0xFFF5D061, true);
        }

        private void drawCenteredLabel(FontRenderer font, MatrixStack ms, String label, int color, boolean shadow) {
            int maxW = Math.max(8, this.width - 6);
            int w = font.width(label);
            float s = w > maxW && w > 0 ? Math.max(0.55F, (float) maxW / (float) w) : 1.0F;
            ms.pushPose();
            ms.translate(this.x + this.width / 2.0F, this.y + (this.height - 8.0F * s) / 2.0F, 0.0F);
            ms.scale(s, s, 1.0F);
            if (shadow) {
                font.drawShadow(ms, label, -w / 2.0F, 0.0F, color);
            } else {
                font.draw(ms, label, -w / 2.0F, 0.0F, color);
            }
            ms.popPose();
        }
    }
}
