package fr.patateparjour.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class ClientGameAccess {
    private ClientGameAccess() {}

    static Screen screen(Minecraft minecraft) {
        return minecraft.gui.screen();
    }

    static void setScreen(Minecraft minecraft, Screen screen) {
        minecraft.gui.setScreen(screen);
    }

    static boolean hudHidden(Minecraft minecraft) {
        return minecraft.gui.hud.isHidden();
    }

    static int guiTicks(Minecraft minecraft) {
        return minecraft.gui.hud.getGuiTicks();
    }
}
