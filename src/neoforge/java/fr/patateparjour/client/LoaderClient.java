package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.PatateParJour;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = PatateParJour.ID, value = Dist.CLIENT)
public final class LoaderClient {
    private LoaderClient() {}

    @SubscribeEvent
    public static void registerNetworking(RegisterClientPayloadHandlersEvent event) {
        event.register(Snapshot.TYPE, (snapshot, context) -> ChallengeClient.receive(snapshot));
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        HudRegistration.register(event);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        ChallengeClient.tick(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ChallengeClient.disconnect();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChat(ClientChatReceivedEvent event) {
        if (!(event instanceof ClientChatReceivedEvent.System system && system.isOverlay())) {
            ChallengeClient.onChat();
        }
    }

    static void send(Request request) {
        ClientPacketDistributor.sendToServer(request);
    }
}
