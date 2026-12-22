package com.auromoria.naruto.client.gui;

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
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SimpleSound;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class NinjaMenuScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 246;
    private static final int ROW_HEIGHT = 24;
    private static final int TOOLTIP_MAX_WIDTH = 225;
    private static final int NODE_SIZE = 20;

    private enum Tab {
        STATUS("Status"),
        SKILL_TREE("Skill Tree"),
        PASSIVE_TREE("Passive Tree");

        private final String label;

        Tab(String label) {
            this.label = label;
        }
    }

    private Tab currentTab = Tab.STATUS;
    private int panelLeft;
    private int panelTop;
    private int contentTop;
    private int treeBoxLeft;
    private int treeBoxTop;
    private int treeBoxRight;
    private int treeBoxBottom;

    private Button clanButton;
    private Button allocModeButton;
    private boolean allocateFreeMode = false;
    private final Map<Tab, Button> tabButtons = new EnumMap<>(Tab.class);
    private final List<StatUpgradeButton> statButtons = new ArrayList<>();

    public NinjaMenuScreen() {
        super(new StringTextComponent("Auromoria Naruto - Menu RPG"));
    }

    @Override
    protected void init() {
        super.init();
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        this.contentTop = this.panelTop + 82;

        this.treeBoxLeft = this.panelLeft + 12;
        this.treeBoxTop = this.contentTop;
        this.treeBoxRight = this.panelLeft + PANEL_WIDTH - 12;
        this.treeBoxBottom = this.panelTop + PANEL_HEIGHT - 16;

        tabButtons.clear();
        statButtons.clear();

        clanButton = addButton(new Button(
            panelLeft + PANEL_WIDTH - 98,
            panelTop + 10,
            86,
            18,
            new StringTextComponent("Clã"),
            b -> {
                if (this.minecraft != null) {
                    this.minecraft.setScreen(new ClanSelectionScreen(this));
                }
            }
        ));

        allocModeButton = addButton(new Button(
            panelLeft + PANEL_WIDTH - 122,
            panelTop + 31,
            110,
            17,
            new StringTextComponent("Modo: TP"),
            b -> {
                this.allocateFreeMode = !this.allocateFreeMode;
                refreshButtonsState();
            }
        ));

        int tabWidth = 110;
        int tabX = panelLeft + 10;
        int tabY = panelTop + 52;
        for (Tab tab : Tab.values()) {
            Button btn = addButton(new Button(tabX, tabY, tabWidth, 20, new StringTextComponent(tab.label), b -> switchTab(tab)));
            tabButtons.put(tab, btn);
            tabX += tabWidth + 5;
        }

        int[] amounts = {1, 5, 10};
        NinjaStat[] stats = NinjaStat.values();
        for (int i = 0; i < stats.length; i++) {
            NinjaStat stat = stats[i];
            int rowY = contentTop + (i * ROW_HEIGHT);
            int btnX = panelLeft + PANEL_WIDTH - 102;
            for (int amount : amounts) {
                Button btn = addButton(new Button(
                    btnX,
                    rowY + 2,
                    28,
                    18,
                    new StringTextComponent("+" + amount),
                    b -> {
                        INinjaData current = ClientNinjaData.get();
                        if (allocateFreeMode && current.getClan() == ClanType.SEM_CLA && current.getUnspentFreeStatBonuses() > 0) {
                            ModNetwork.CHANNEL.sendToServer(new AllocateFreeBonusPacket(stat, amount));
                        } else {
                            ModNetwork.CHANNEL.sendToServer(new UpgradeStatPacket(stat, amount));
                        }
                    }
                ));
                statButtons.add(new StatUpgradeButton(stat, amount, btn));
                btnX += 31;
            }
        }

        refreshButtonsState();
    }

    private void switchTab(Tab tab) {
        this.currentTab = tab;
        refreshButtonsState();
    }

    private void refreshButtonsState() {
        INinjaData data = ClientNinjaData.get();
        int tp = data.getTpPoints();

        if (clanButton != null) {
            clanButton.setMessage(new StringTextComponent(data.hasChosenClan() ? "Ver Clãs" : "Escolher Clã"));
        }

        for (Map.Entry<Tab, Button> entry : tabButtons.entrySet()) {
            entry.getValue().active = entry.getKey() != currentTab;
        }

        boolean onStatusTab = currentTab == Tab.STATUS;
        boolean isSemCla = data.getClan() == ClanType.SEM_CLA;
        int freeLeft = data.getUnspentFreeStatBonuses();
        if (!isSemCla || freeLeft <= 0) {
            allocateFreeMode = false;
        }
        if (allocModeButton != null) {
            allocModeButton.visible = onStatusTab && isSemCla;
            allocModeButton.active = freeLeft > 0;
            allocModeButton.setMessage(new StringTextComponent(
                allocateFreeMode ? "Modo: Bônus (" + freeLeft + ")" : "Modo: TP (Liv:" + freeLeft + ")"
            ));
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
        if (button == 0) {
            INinjaData data = ClientNinjaData.get();
            if (currentTab == Tab.PASSIVE_TREE) {
                PassiveNode clicked = findHoveredPassive((int) mouseX, (int) mouseY);
                if (clicked != null) {
                    if (clicked.canUnlock(data)) {
                        playClick();
                        ModNetwork.CHANNEL.sendToServer(new UnlockPassivePacket(clicked.getId()));
                    }
                    return true;
                }
            } else if (currentTab == Tab.SKILL_TREE) {
                SkillNode clicked = findHoveredSkill((int) mouseX, (int) mouseY);
                if (clicked != null) {
                    if (clicked.canUnlock(data)) {
                        playClick();
                        ModNetwork.CHANNEL.sendToServer(new UnlockSkillPacket(clicked.getId()));
                    } else if (data.hasSkill(clicked.getId()) && clicked.isSelectable()) {
                        playClick();
                        ModNetwork.CHANNEL.sendToServer(new SelectSkillPacket(clicked.getId()));
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(SimpleSound.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);

        AbstractGui.fill(matrixStack, panelLeft - 1, panelTop - 1, panelLeft + PANEL_WIDTH + 1, panelTop + PANEL_HEIGHT + 1, 0xFF3A3F4B);
        AbstractGui.fill(matrixStack, panelLeft, panelTop, panelLeft + PANEL_WIDTH, panelTop + PANEL_HEIGHT, 0xE614171F);

        INinjaData data = ClientNinjaData.get();
        ClanType clan = data.getClan();

        String playerName = this.minecraft != null && this.minecraft.player != null
            ? this.minecraft.player.getName().getString()
            : "Shinobi";

        AbstractGui.drawString(matrixStack, this.font, "Auromoria Naruto — " + playerName, panelLeft + 12, panelTop + 10, 0xFFF5D061);
        AbstractGui.drawString(matrixStack, this.font, "Clã: " + clan.getDisplayName(), panelLeft + 12, panelTop + 24, clan.getAccentColor());
        AbstractGui.drawString(matrixStack, this.font, "TP: " + data.getTpPoints(), panelLeft + 12, panelTop + 37, 0xFF7CE8A5);

        String chakraText = "Chakra: " + Math.round(data.getCurrentChakra()) + " / " + Math.round(data.getMaxChakra());
        AbstractGui.drawString(matrixStack, this.font, chakraText, panelLeft + 130, panelTop + 37, 0xFF5BC0EB);

        super.render(matrixStack, mouseX, mouseY, partialTicks);

        if (currentTab == Tab.STATUS) {
            renderStatusTab(matrixStack, data, mouseX, mouseY);
        } else if (currentTab == Tab.SKILL_TREE) {
            renderSkillTreeTab(matrixStack, data, mouseX, mouseY);
        } else {
            renderPassiveTreeTab(matrixStack, data, mouseX, mouseY);
        }

        renderHoverTooltips(matrixStack, data, mouseX, mouseY);
    }

    private void renderStatusTab(MatrixStack matrixStack, INinjaData data, int mouseX, int mouseY) {
        NinjaStat[] stats = NinjaStat.values();
        for (int i = 0; i < stats.length; i++) {
            NinjaStat stat = stats[i];
            int rowY = contentTop + (i * ROW_HEIGHT);
            int rowLeft = panelLeft + 10;
            int rowRight = panelLeft + PANEL_WIDTH - 10;

            boolean hovered = isMouseOver(mouseX, mouseY, rowLeft, rowY, rowRight - rowLeft, ROW_HEIGHT - 2);
            int bgColor = hovered ? 0x99283244 : 0x771C212C;
            AbstractGui.fill(matrixStack, rowLeft, rowY, rowRight, rowY + ROW_HEIGHT - 2, bgColor);

            int base = data.getBaseStat(stat);
            int clanBonus = data.getClanOrFreeStatBonus(stat);
            int rawTotal = data.getEffectiveStat(stat);
            int itemBonus = data.getEffectiveItemStatBonus(stat);

            String label = stat.getShortName() + " | " + stat.getDisplayName();
            String suffix = data.getClan() == ClanType.SEM_CLA ? " livre" : " clã";
            StringBuilder valueBuilder = new StringBuilder();
            valueBuilder.append(rawTotal);
            if (clanBonus > 0) {
                valueBuilder.append(" (").append(base).append(" +").append(clanBonus).append(suffix).append(")");
            }
            if (itemBonus > 0) {
                valueBuilder.append(" +").append(itemBonus).append(" item");
            }
            String valueText = valueBuilder.toString();

            AbstractGui.drawString(matrixStack, this.font, label, rowLeft + 6, rowY + 7, 0xFFE8ECF2);
            AbstractGui.drawString(matrixStack, this.font, valueText, rowLeft + 125, rowY + 7, 0xFFA6D8FF);
        }

        AbstractGui.drawString(
            matrixStack,
            this.font,
            "Custo próx. ponto: " + data.getNextStatUpgradeCost() + " TP  |  Total upado: " + data.getTotalAllocatedStats(),
            panelLeft + 12,
            panelTop + PANEL_HEIGHT - 16,
            0xFFF5D061
        );
    }

    private void renderSkillTreeTab(MatrixStack matrixStack, INinjaData data, int mouseX, int mouseY) {
        AbstractGui.fill(matrixStack, treeBoxLeft - 1, treeBoxTop - 1, treeBoxRight + 1, treeBoxBottom + 1, 0xFF2C3444);
        AbstractGui.fill(matrixStack, treeBoxLeft, treeBoxTop, treeBoxRight, treeBoxBottom, 0xAA10141C);

        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data) || node.getParentId() == null) {
                continue;
            }
            SkillNode parent = SkillRegistry.get(node.getParentId());
            if (parent == null || !parent.meetsClanRequirement(data)) {
                continue;
            }
            int x1 = getNodeCenterX(parent.getUiX());
            int y1 = getNodeCenterY(parent.getUiY());
            int x2 = getNodeCenterX(node.getUiX());
            int y2 = getNodeCenterY(node.getUiY());

            boolean bothUnlocked = data.hasSkill(parent.getId()) && data.hasSkill(node.getId());
            boolean parentUnlocked = data.hasSkill(parent.getId());
            int lineColor = bothUnlocked ? 0xFFF5D061 : (parentUnlocked ? 0xFF6B778D : 0xFF2D3340);
            drawSteppedLine(matrixStack, x1, y1, x2, y2, lineColor);
        }

        String selectedId = data.getSelectedSkillId();
        int visibleTotal = 0;
        int visibleUnlocked = 0;
        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            visibleTotal++;
            int nx = getNodeLeft(node.getUiX());
            int ny = getNodeTop(node.getUiY());
            boolean unlocked = data.hasSkill(node.getId());
            if (unlocked) {
                visibleUnlocked++;
            }
            boolean dojutsuOn = unlocked && ((SkillRegistry.UCHIHA_SHARINGAN.equals(node.getId()) && data.isSharinganActive())
                || (SkillRegistry.HYUGA_BYAKUGAN.equals(node.getId()) && data.isByakuganActive())
                || (SkillRegistry.SENJU_MODO_ASHURA.equals(node.getId()) && data.isAshuraModeActive()));
            boolean selected = unlocked && (node.getId().equals(selectedId) || dojutsuOn);
            boolean available = node.canUnlock(data);
            boolean hovered = isMouseOver(mouseX, mouseY, nx, ny, NODE_SIZE, NODE_SIZE);

            int borderColor;
            int fillColor;
            int textColor;

            if (selected) {
                borderColor = 0xFFFFFFFF;
                fillColor = 0xFF4A3810;
                textColor = 0xFFFFF3B0;
            } else if (unlocked) {
                borderColor = hovered ? 0xFFFFFFFF : node.getColor();
                fillColor = 0xFF1A3044;
                textColor = 0xFFFFFFFF;
            } else if (available) {
                borderColor = hovered ? 0xFFFFF3B0 : 0xFF7CE8A5;
                fillColor = 0xFF1F2B24;
                textColor = 0xFFBCEFD0;
            } else {
                borderColor = hovered ? 0xFF8A95A5 : 0xFF3E4656;
                fillColor = 0xFF191D26;
                textColor = 0xFF7B8494;
            }

            AbstractGui.fill(matrixStack, nx - 1, ny - 1, nx + NODE_SIZE + 1, ny + NODE_SIZE + 1, borderColor);
            AbstractGui.fill(matrixStack, nx, ny, nx + NODE_SIZE, ny + NODE_SIZE, fillColor);

            String tag = node.getShortTag();
            int tagW = this.font.width(tag);
            AbstractGui.drawString(matrixStack, this.font, tag, nx + (NODE_SIZE - tagW) / 2, ny + 6, textColor);
        }

        AbstractGui.drawString(
            matrixStack,
            this.font,
            "Verde: liberar | Liberado: equipar | [Z/R] troca [V] usa [G] Dōjutsu (" + visibleUnlocked + "/" + visibleTotal + ")",
            panelLeft + 12,
            panelTop + PANEL_HEIGHT - 12,
            0xFF9AA3B2
        );
    }

    private void renderPassiveTreeTab(MatrixStack matrixStack, INinjaData data, int mouseX, int mouseY) {
        AbstractGui.fill(matrixStack, treeBoxLeft - 1, treeBoxTop - 1, treeBoxRight + 1, treeBoxBottom + 1, 0xFF2C3444);
        AbstractGui.fill(matrixStack, treeBoxLeft, treeBoxTop, treeBoxRight, treeBoxBottom, 0xAA10141C);

        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data) || node.getParentId() == null) {
                continue;
            }
            PassiveNode parent = PassiveRegistry.get(node.getParentId());
            if (parent == null || !parent.meetsClanRequirement(data)) {
                continue;
            }
            int x1 = getNodeCenterX(parent.getUiX());
            int y1 = getNodeCenterY(parent.getUiY());
            int x2 = getNodeCenterX(node.getUiX());
            int y2 = getNodeCenterY(node.getUiY());

            boolean bothUnlocked = data.hasPassive(parent.getId()) && data.hasPassive(node.getId());
            boolean parentUnlocked = data.hasPassive(parent.getId());
            int lineColor = bothUnlocked ? 0xFF56CFE1 : (parentUnlocked ? 0xFF6B778D : 0xFF2D3340);
            drawSteppedLine(matrixStack, x1, y1, x2, y2, lineColor);
        }

        int visibleTotal = 0;
        int visibleUnlocked = 0;
        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            visibleTotal++;
            int nx = getNodeLeft(node.getUiX());
            int ny = getNodeTop(node.getUiY());
            boolean unlocked = data.hasPassive(node.getId());
            if (unlocked) {
                visibleUnlocked++;
            }
            boolean available = node.canUnlock(data);
            boolean hovered = isMouseOver(mouseX, mouseY, nx, ny, NODE_SIZE, NODE_SIZE);

            int borderColor;
            int fillColor;
            int textColor;

            if (unlocked) {
                borderColor = hovered ? 0xFFFFFFFF : node.getColor();
                fillColor = 0xFF1A3A4A;
                textColor = 0xFFFFFFFF;
            } else if (available) {
                borderColor = hovered ? 0xFFFFF3B0 : 0xFF7CE8A5;
                fillColor = 0xFF1F2B24;
                textColor = 0xFFBCEFD0;
            } else {
                borderColor = hovered ? 0xFF8A95A5 : 0xFF3E4656;
                fillColor = 0xFF191D26;
                textColor = 0xFF7B8494;
            }

            AbstractGui.fill(matrixStack, nx - 1, ny - 1, nx + NODE_SIZE + 1, ny + NODE_SIZE + 1, borderColor);
            AbstractGui.fill(matrixStack, nx, ny, nx + NODE_SIZE, ny + NODE_SIZE, fillColor);

            String tag = node.getShortTag();
            int tagW = this.font.width(tag);
            AbstractGui.drawString(matrixStack, this.font, tag, nx + (NODE_SIZE - tagW) / 2, ny + 6, textColor);
        }

        AbstractGui.drawString(
            matrixStack,
            this.font,
            "Clique no nó verde para liberar | Passivas: " + visibleUnlocked + "/" + visibleTotal,
            panelLeft + 12,
            panelTop + PANEL_HEIGHT - 12,
            0xFF9AA3B2
        );
    }

    private void drawSteppedLine(MatrixStack ms, int x1, int y1, int x2, int y2, int color) {
        int midX = (x1 + x2) / 2;
        drawHorizontal(ms, x1, midX, y1, color);
        drawVertical(ms, midX, y1, y2, color);
        drawHorizontal(ms, midX, x2, y2, color);
    }

    private static void drawHorizontal(MatrixStack ms, int x1, int x2, int y, int color) {
        int minX = Math.min(x1, x2);
        int maxX = Math.max(x1, x2);
        AbstractGui.fill(ms, minX, y - 1, maxX + 1, y + 1, color);
    }

    private static void drawVertical(MatrixStack ms, int x, int y1, int y2, int color) {
        int minY = Math.min(y1, y2);
        int maxY = Math.max(y1, y2);
        AbstractGui.fill(ms, x - 1, minY, x + 1, maxY + 1, color);
    }

    private int getNodeLeft(int uiX) {
        return treeBoxLeft + uiX - (NODE_SIZE / 2);
    }

    private int getNodeTop(int uiY) {
        return treeBoxTop + uiY - (NODE_SIZE / 2);
    }

    private int getNodeCenterX(int uiX) {
        return treeBoxLeft + uiX;
    }

    private int getNodeCenterY(int uiY) {
        return treeBoxTop + uiY;
    }

    private PassiveNode findHoveredPassive(int mouseX, int mouseY) {
        INinjaData data = ClientNinjaData.get();
        for (PassiveNode node : PassiveRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            if (isMouseOver(mouseX, mouseY, getNodeLeft(node.getUiX()), getNodeTop(node.getUiY()), NODE_SIZE, NODE_SIZE)) {
                return node;
            }
        }
        return null;
    }

    private SkillNode findHoveredSkill(int mouseX, int mouseY) {
        INinjaData data = ClientNinjaData.get();
        for (SkillNode node : SkillRegistry.all()) {
            if (!node.meetsClanRequirement(data)) {
                continue;
            }
            if (isMouseOver(mouseX, mouseY, getNodeLeft(node.getUiX()), getNodeTop(node.getUiY()), NODE_SIZE, NODE_SIZE)) {
                return node;
            }
        }
        return null;
    }

    private void renderHoverTooltips(MatrixStack matrixStack, INinjaData data, int mouseX, int mouseY) {
        if (isMouseOver(mouseX, mouseY, panelLeft + 10, panelTop + 22, 200, 12)) {
            renderWrappedTooltip(matrixStack, buildClanTooltip(data), mouseX, mouseY);
            return;
        }

        if (currentTab == Tab.STATUS) {
            NinjaStat[] stats = NinjaStat.values();
            for (int i = 0; i < stats.length; i++) {
                int rowY = contentTop + (i * ROW_HEIGHT);
                if (isMouseOver(mouseX, mouseY, panelLeft + 10, rowY, PANEL_WIDTH - 116, ROW_HEIGHT - 2)) {
                    renderWrappedTooltip(matrixStack, buildStatTooltip(data, stats[i]), mouseX, mouseY);
                    return;
                }
            }
        } else if (currentTab == Tab.PASSIVE_TREE) {
            PassiveNode hovered = findHoveredPassive(mouseX, mouseY);
            if (hovered != null) {
                renderWrappedTooltip(matrixStack, buildPassiveTooltip(data, hovered), mouseX, mouseY);
            }
        } else if (currentTab == Tab.SKILL_TREE) {
            SkillNode hovered = findHoveredSkill(mouseX, mouseY);
            if (hovered != null) {
                renderWrappedTooltip(matrixStack, buildSkillTooltip(data, hovered), mouseX, mouseY);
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
        lines.add(new StringTextComponent("Próx. ponto: " + data.getNextStatUpgradeCost() + " TP (sobe ao upar qualquer atributo)").withStyle(TextFormatting.YELLOW));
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

    private static boolean isMouseOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private static final class StatUpgradeButton {
        private final NinjaStat stat;
        private final Button button;

        private StatUpgradeButton(NinjaStat stat, int amount, Button button) {
            this.stat = stat;
            this.button = button;
        }
    }
}
