package de.emilo.spotifycontrol.platform.impl.g;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * The overlay counts mouse buttons as 0 left, 1 right and 2 middle. From Minecraft 26.3 on the game
 * counts them 1, 3 and 2, so a left click arrived as a right click. Everything that passes a button
 * between the two goes through here; the constants are those of the version each variant is built for.
 */
final class Buttons {

    private Buttons() {
    }

    static int fromGame(int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            return 0;
        }
        if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            return 1;
        }
        return button == InputConstants.MOUSE_BUTTON_MIDDLE ? 2 : button;
    }

    static int toGame(int button) {
        return switch (button) {
            case 0 -> InputConstants.MOUSE_BUTTON_LEFT;
            case 1 -> InputConstants.MOUSE_BUTTON_RIGHT;
            case 2 -> InputConstants.MOUSE_BUTTON_MIDDLE;
            default -> button;
        };
    }
}
