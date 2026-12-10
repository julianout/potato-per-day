package fr.patateparjour.client;

import fr.patateparjour.PatateParJour;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

final class HudRegistration {
    private HudRegistration() {}

    static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, PatateParJour.id("progress"),
                (graphics, deltaTracker) -> ChallengeClient.drawHud(graphics));
    }
}
