package com.moros.client.feature.screen;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.NotNull;

public class MatamorosLogoTexture extends SimpleTexture {
    public MatamorosLogoTexture(ResourceLocation location) {
        super(location);
    }

    @Override
    protected SimpleTexture.@NotNull TextureImage getTextureImage(ResourceManager resourceManager) {
        try (InputStream stream = MatamorosLogoTexture.class.getResourceAsStream("/assets/matamoros/textures/gui/title/matamoros_studios.png")) {
            if (stream == null) {
                return new SimpleTexture.TextureImage(new FileNotFoundException("matamoros_studios.png not found"));
            }
            NativeImage image = NativeImage.read(stream);
            return new SimpleTexture.TextureImage(new TextureMetadataSection(true, true), image);
        }
        catch (IOException e) {
            return new SimpleTexture.TextureImage(e);
        }
    }
}
