package fr.patateparjour;

import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Snapshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(PatateParJour.ID)
public final class LoaderEntrypoint {
    public LoaderEntrypoint(IEventBus modBus) {
        var blocks = DeferredRegister.createBlocks(PatateParJour.ID);
        var items = DeferredRegister.createItems(PatateParJour.ID);
        var depot = blocks.registerBlock(PatateParJour.DEPOT.identifier().getPath(), DepotBlock::new,
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL));
        var depotItem = items.registerSimpleBlockItem(depot);
        blocks.register(modBus);
        items.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
                event.accept(depotItem);
            }
        });
        modBus.addListener(LoaderEntrypoint::registerNetworking);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
                PatateParJour.registerCommands(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> ChallengeService.tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                ChallengeService.login(player);
            }
        });
    }

    private static void registerNetworking(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
                .playToClient(Snapshot.TYPE, Snapshot.CODEC)
                .playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        ChallengeService.handle(player, request);
                    }
                });
    }

    static void send(ServerPlayer player, Snapshot snapshot) {
        PacketDistributor.sendToPlayer(player, snapshot);
    }
}
