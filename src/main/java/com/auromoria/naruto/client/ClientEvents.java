package com.auromoria.naruto.client;

import com.auromoria.naruto.client.gui.NinjaMenuScreen;
import com.auromoria.naruto.core.INinjaData;
import com.auromoria.naruto.core.skill.SkillRegistry;
import com.auromoria.naruto.event.NinjaEvents;
import com.auromoria.naruto.network.CastSkillPacket;
import com.auromoria.naruto.network.ModNetwork;
import com.auromoria.naruto.network.SelectSkillPacket;
import com.auromoria.naruto.network.SetChargingChakraPacket;
import com.auromoria.naruto.network.ToggleDojutsuPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientEvents {
    private boolean wasCharging = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            wasCharging = false;
            return;
        }

        while (KeyBindings.OPEN_MENU.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new NinjaMenuScreen());
            } else if (mc.screen instanceof NinjaMenuScreen) {
                mc.setScreen(null);
            }
        }

        if (mc.screen == null && mc.player.isAlive()) {
            while (KeyBindings.CYCLE_SKILL.consumeClick()) {
                int dir = Screen.hasShiftDown() ? -1 : 1;
                ModNetwork.CHANNEL.sendToServer(new SelectSkillPacket(dir));
            }
            while (KeyBindings.PREV_SKILL.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new SelectSkillPacket(-1));
            }
            while (KeyBindings.CAST_SKILL.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new CastSkillPacket());
            }
            while (KeyBindings.TOGGLE_DOJUTSU.consumeClick()) {
                ModNetwork.CHANNEL.sendToServer(new ToggleDojutsuPacket());
            }
        }

        boolean shouldCharge = mc.screen == null && mc.player.isAlive() && KeyBindings.CHARGE_CHAKRA.isDown();
        if (shouldCharge != wasCharging) {
            wasCharging = shouldCharge;
            ClientNinjaData.get().setChargingChakra(shouldCharge);
            ModNetwork.CHANNEL.sendToServer(new SetChargingChakraPacket(shouldCharge));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.player.level.isClientSide) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        PlayerEntity player = event.player;
        if (player != mc.player || !player.isAlive() || player.abilities.flying) {
            return;
        }

        INinjaData data = ClientNinjaData.get();
        if (data.getCurrentChakra() < 1.0F) {
            return;
        }

        // Caminhar na Água (client-side suave sem rubberband)
        if (data.hasSkill(SkillRegistry.ANDAR_AGUA) && NinjaEvents.isStandingOnWater(player)) {
            Vector3d mot = player.getDeltaMovement();
            boolean feetInWater = player.level.getFluidState(player.blockPosition()).is(FluidTags.WATER);
            double nextY = feetInWater ? Math.max(mot.y, 0.08D) : Math.max(mot.y, 0.0D);
            player.setDeltaMovement(mot.x, nextY, mot.z);
            player.setOnGround(true);
            player.fallDistance = 0.0F;
        }

        // Escalar Árvores e Paredes
        if (data.hasSkill(SkillRegistry.ANDAR_PAREDE)
            && player.horizontalCollision
            && player.zza > 0.0F
            && !player.isShiftKeyDown()) {
            Vector3d mot = player.getDeltaMovement();
            player.setDeltaMovement(mot.x, 0.22D, mot.z);
            player.fallDistance = 0.0F;
        }
    }
}
