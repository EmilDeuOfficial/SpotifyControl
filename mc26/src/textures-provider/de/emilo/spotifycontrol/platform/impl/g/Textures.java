package de.emilo.spotifycontrol.platform.impl.g;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** Hands an image made at runtime to the texture manager, from Minecraft 26.4 on. */
final class Textures {

    private Textures() {
    }

    static void register(Identifier location, String path, NativeImage image) {
        // The picture is copied to the graphics card here, so the image is finished with afterwards.
        try (image) {
            Minecraft.getInstance().getTextureManager().registerProvider(location,
                    new ExternalTextureProvider(TextureResources.from2dImage(() -> "spotifycontrol/" + path, image)));
        }
    }
}
