package com.auromoria.naruto.core;

import com.auromoria.naruto.AuromoriaNarutoMod;
import net.minecraft.entity.player.PlayerEntity;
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

public final class NinjaDataCapability {
    public static final ResourceLocation ID = new ResourceLocation(AuromoriaNarutoMod.MOD_ID, "ninja_data");

    @CapabilityInject(INinjaData.class)
    public static Capability<INinjaData> INSTANCE = null;

    private NinjaDataCapability() {
    }

    public static void register() {
        CapabilityManager.INSTANCE.register(INinjaData.class, new Storage(), NinjaData::new);
    }

    public static LazyOptional<INinjaData> get(PlayerEntity player) {
        if (player == null || INSTANCE == null) {
            return LazyOptional.empty();
        }
        return player.getCapability(INSTANCE);
    }

    public static class Storage implements Capability.IStorage<INinjaData> {
        @Nullable
        @Override
        public INBT writeNBT(Capability<INinjaData> capability, INinjaData instance, Direction side) {
            return instance.serializeNBT();
        }

        @Override
        public void readNBT(Capability<INinjaData> capability, INinjaData instance, Direction side, INBT nbt) {
            if (nbt instanceof CompoundNBT) {
                instance.deserializeNBT((CompoundNBT) nbt);
            }
        }
    }

    public static class Provider implements ICapabilitySerializable<CompoundNBT> {
        private final INinjaData data = new NinjaData();
        private final LazyOptional<INinjaData> optional = LazyOptional.of(() -> data);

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
