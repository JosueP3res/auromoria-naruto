package com.auromoria.naruto.client;

import com.auromoria.naruto.AuromoriaNarutoMod;
import com.auromoria.naruto.client.compat.CustomNpcGuiHook;
import com.auromoria.naruto.client.gui.ChakraHudOverlay;
import com.auromoria.naruto.client.render.JutsuProjectileRenderer;
import com.auromoria.naruto.compat.CustomNpcCompat;
import com.auromoria.naruto.entity.ModEntities;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void init() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(ClientSetup::onClientSetup);
    }

    private static void onClientSetup(final FMLClientSetupEvent event) {
        KeyBindings.register();
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.JUTSU_PROJECTILE.get(), JutsuProjectileRenderer::new);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        MinecraftForge.EVENT_BUS.register(new ChakraHudOverlay());
        if (CustomNpcCompat.isLoaded()) {
            MinecraftForge.EVENT_BUS.register(new CustomNpcGuiHook());
        }
        AuromoriaNarutoMod.LOGGER.info("Auromoria Naruto cliente inicializado.");
    }
}
