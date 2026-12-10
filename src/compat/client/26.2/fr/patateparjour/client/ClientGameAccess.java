package fr.patateparjour.client;

import fr.patateparjour.PatateParJour;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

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

    static void registerHud(RegisterGuiLayersEvent event, Consumer<GuiGraphicsExtractor> renderer) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, PatateParJour.id("progress"),
                (graphics, deltaTracker) -> renderer.accept(graphics));
    }
}
