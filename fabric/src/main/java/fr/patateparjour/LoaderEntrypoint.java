package fr.patateparjour;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class LoaderEntrypoint implements ModInitializer {
    @Override
    public void onInitialize() {
        var depot = Registry.register(BuiltInRegistries.BLOCK, PatateParJour.DEPOT,
                new DepotBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).setId(PatateParJour.DEPOT)));
        var depotItem = Registry.register(BuiltInRegistries.ITEM, PatateParJour.DEPOT_ITEM,
                new BlockItem(depot, new Item.Properties().setId(PatateParJour.DEPOT_ITEM).useBlockDescriptionPrefix()));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> output.accept(depotItem));

        PayloadTypeRegistry.clientboundPlay().register(Snapshot.TYPE, Snapshot.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Request.TYPE, Request.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Request.TYPE, (request, context) ->
                ChallengeService.handle(context.player(), request));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) ->
                PatateParJour.registerCommands(dispatcher));
        ServerTickEvents.END_SERVER_TICK.register(ChallengeService::tick);
        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> {
            if (ServerPlayNetworking.canSend(listener, Snapshot.TYPE)) {
                ChallengeService.login(listener.player);
            }
        });
    }

    static void send(ServerPlayer player, Snapshot snapshot) {
        if (ServerPlayNetworking.canSend(player, Snapshot.TYPE)) {
            ServerPlayNetworking.send(player, snapshot);
        }
    }
}
