package fr.patateparjour.client;

import fr.patateparjour.PatateParJour;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = PatateParJour.ID, value = Dist.CLIENT)
public final class HudRegistration {
    private HudRegistration() {}

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, PatateParJour.id("progress"),
                (graphics, deltaTracker) -> ChallengeClient.drawHud(graphics));
    }
}
