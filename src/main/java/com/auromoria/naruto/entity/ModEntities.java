package com.auromoria.naruto.entity;

import com.auromoria.naruto.AuromoriaNarutoMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> REGISTER =
        DeferredRegister.create(ForgeRegistries.ENTITIES, AuromoriaNarutoMod.MOD_ID);

    public static final RegistryObject<EntityType<JutsuProjectileEntity>> JUTSU_PROJECTILE = REGISTER.register(
        "jutsu_projectile",
        () -> EntityType.Builder.<JutsuProjectileEntity>of(JutsuProjectileEntity::new, EntityClassification.MISC)
            .sized(0.65F, 0.65F)
            .clientTrackingRange(4)
            .updateInterval(10)
            .build("jutsu_projectile")
    );

    private ModEntities() {
    }
}
