package fr.patateparjour.client;

import fr.patateparjour.PatateParJour;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

@EventBusSubscriber(modid = PatateParJour.ID, value = Dist.CLIENT)
public final class HudRegistration {
    private HudRegistration() {}

    @SubscribeEvent
    public static void register(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.HOTBAR, PatateParJour.id("progress"),
                ChallengeClient::drawHud);
    }
}
