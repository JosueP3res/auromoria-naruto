package com.auromoria.naruto.core.npc;

import com.auromoria.naruto.AuromoriaNarutoMod;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class NpcElementCapability {
    public static final ResourceLocation ID = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "npc_element_data");

    @CapabilityInject(INpcElementData.class)
    public static Capability<INpcElementData> INSTANCE = null;

    private NpcElementCapability() {
    }

    public static void register() {
        CapabilityManager.INSTANCE.register(INpcElementData.class, new Storage(), NpcElementData::new);
    }

    public static LazyOptional<INpcElementData> get(Entity entity) {
        if (entity == null || INSTANCE == null) {
            return LazyOptional.empty();
        }
        return entity.getCapability(INSTANCE);
    }

    public static class Storage implements Capability.IStorage<INpcElementData> {
        @Nullable
        @Override
        public INBT writeNBT(Capability<INpcElementData> capability, INpcElementData instance, Direction side) {
            return instance.serializeNBT();
        }

        @Override
        public void readNBT(Capability<INpcElementData> capability, INpcElementData instance, Direction side, INBT nbt) {
            if (nbt instanceof CompoundNBT) {
                instance.deserializeNBT((CompoundNBT) nbt);
            }
        }
    }

    public static class Provider implements ICapabilitySerializable<CompoundNBT> {
        private final INpcElementData data = new NpcElementData();
        private final LazyOptional<INpcElementData> optional = LazyOptional.of(() -> data);

        @Nonnull
        @Override
        public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
            return INSTANCE.orEmpty(cap, optional);
        }

        @Override
        public CompoundNBT serializeNBT() {
            return data.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundNBT nbt) {
            data.deserializeNBT(nbt);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}
