package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class LoaderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(ChallengeClient::tick);
        ClientPlayNetworking.registerGlobalReceiver(Snapshot.TYPE, (snapshot, context) -> ChallengeClient.receive(snapshot));
        ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> ChallengeClient.disconnect());
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                ChallengeClient.onChat();
            }
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, boundType, timestamp) -> ChallengeClient.onChat());
        HudRegistration.register();
    }

    static void send(Request request) {
        if (ClientPlayNetworking.canSend(Request.TYPE)) {
            ClientPlayNetworking.send(request);
        }
    }
}
