package de.emilo.spotifycontrol.platform.impl.g;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Hands an image made at runtime to the texture manager, up to Minecraft 26.3. */
final class Textures {

    private Textures() {
    }

    static void register(Identifier location, String path, NativeImage image) {
        Minecraft.getInstance().getTextureManager().register(location,
                new DynamicTexture(() -> "spotifycontrol/" + path, image));
    }
}
