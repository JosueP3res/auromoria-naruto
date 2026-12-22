package com.auromoria.naruto.client.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import noppes.npcs.client.gui.util.GuiNPCInterface2;

public final class CustomNpcGuiHook {
    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        Screen gui = event.getGui();
        if (!(gui instanceof GuiNPCInterface2)) {
            return;
        }
        GuiNPCInterface2 npcGui = (GuiNPCInterface2) gui;
        if (npcGui.npc == null || npcGui.hasSubGui()) {
            return;
        }

        int btnX = npcGui.guiLeft + 4;
        int btnY = Math.min(npcGui.height - 22, npcGui.guiTop + npcGui.imageHeight + 3);

        event.addWidget(new Button(
            btnX,
            btnY,
            148,
            20,
            new StringTextComponent("Auromoria: Elementos"),
            b -> {
                npcGui.save();
                Minecraft.getInstance().setScreen(new NpcNarutoConfigScreen(npcGui, npcGui.npc));
            }
        ));
    }
}
