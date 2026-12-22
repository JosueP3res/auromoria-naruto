package com.auromoria.naruto;

import com.auromoria.naruto.client.ClientSetup;
import com.auromoria.naruto.config.NarutoConfig;
import com.auromoria.naruto.core.NinjaDataCapability;
import com.auromoria.naruto.core.NinjaStatApplier;
import com.auromoria.naruto.core.npc.NpcElementCapability;
import com.auromoria.naruto.entity.ModEntities;
import com.auromoria.naruto.network.ModNetwork;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(AuromoriaNarutoMod.MOD_ID)
public class AuromoriaNarutoMod {
    public static final String MOD_ID = "auromoria_naruto";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public AuromoriaNarutoMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, NarutoConfig.SPEC);
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.REGISTER.register(modEventBus);
        modEventBus.addListener(this::commonSetup);

        // Registra inicializações exclusivas do cliente apenas no lado CLIENT (seguro para Arclight/servidor dedicado)
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientSetup::init);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        NinjaDataCapability.register();
        NpcElementCapability.register();
        ModNetwork.register();
        event.enqueueWork(NinjaStatApplier::unlockVanillaAttributeCaps);
        LOGGER.info("Auromoria Naruto inicializado (commonSetup).");
    }
}
