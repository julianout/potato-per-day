package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class LoaderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ChallengeClient::tick);
        ClientPlayNetworking.registerGlobalReceiver(Snapshot.TYPE, (snapshot, context) -> ChallengeClient.receive(snapshot));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> ChallengeClient.disconnect());
        HudRegistration.register();
    }

    static void send(Request request) {
        if (ClientPlayNetworking.canSend(Request.TYPE)) {
            ClientPlayNetworking.send(request);
        }
    }
}
