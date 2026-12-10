package fr.patateparjour.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class ClientGameAccess {
    private ClientGameAccess() {}

    static Screen screen(Minecraft minecraft) {
        return minecraft.screen;
    }

    static void setScreen(Minecraft minecraft, Screen screen) {
        minecraft.setScreen(screen);
    }

    static boolean hudHidden(Minecraft minecraft) {
        return minecraft.options.hideGui;
    }

    static int guiTicks(Minecraft minecraft) {
        return minecraft.gui.getGuiTicks();
    }
}
