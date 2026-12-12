package de.emilo.spotifycontrol.platform.impl.g;

import de.emilo.spotifycontrol.gui.View;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * The calls of this platform that hand a class of the game client to something expecting one of its
 * parents. The Java verifier loads both classes to check such a call, as soon as the class holding it
 * is loaded, and a dedicated server has no client classes. PlatformImpl is loaded on the server too,
 * so these live here, in a class only the client ever touches.
 */
final class ClientOnly {

    private ClientOnly() {
    }

    static void openOverlay() {
        Minecraft.getInstance().setScreen(new OverlayScreen());
    }

    static Screen settingsScreen(Screen parent) {
        return new OverlayScreen(parent, View.SETTINGS);
    }
}
