package fr.patateparjour.client;

import fr.patateparjour.PatateParJour;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

final class HudRegistration {
    private HudRegistration() {}

    static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, PatateParJour.id("progress"),
                (graphics, deltaTracker) -> ChallengeClient.drawHud(graphics));
    }
}
