package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.PatateParJour;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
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
    public static void tick(ClientTickEvent.Post event) {
        ChallengeClient.tick(Minecraft.getInstance());
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ChallengeClient.disconnect();
    }

    static void send(Request request) {
        ClientPacketDistributor.sendToServer(request);
    }
}
