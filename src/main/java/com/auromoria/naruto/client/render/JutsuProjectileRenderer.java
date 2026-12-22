package com.auromoria.naruto.client.render;

import com.auromoria.naruto.entity.JutsuProjectileEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.util.ResourceLocation;

public class JutsuProjectileRenderer extends EntityRenderer<JutsuProjectileEntity> {
    public JutsuProjectileRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    @SuppressWarnings("deprecation")
    public ResourceLocation getTextureLocation(JutsuProjectileEntity entity) {
        return AtlasTexture.LOCATION_BLOCKS;
    }
}
