package fr.patateparjour;

import com.mojang.brigadier.Command;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(PatateParJour.ID)
public final class PatateParJour {
    public static final String ID = "patateparjour";

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredBlock<Block> DEPOT = BLOCKS.registerBlock("depot", DepotBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL));
    static final DeferredItem<BlockItem> DEPOT_ITEM = ITEMS.registerSimpleBlockItem(DEPOT);

    public PatateParJour(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        modBus.addListener(ChallengePackets::register);
        modBus.addListener(this::populateCreativeTab);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(ChallengeService::tick);
        NeoForge.EVENT_BUS.addListener(ChallengeService::login);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static MutableComponent message(String key, Object... args) {
        return Component.translatable(ID + "." + key, args);
    }

    private void populateCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(DEPOT_ITEM);
        }
    }

    private void registerCommands(RegisterCommandsEvent event) {
        Command<CommandSourceStack> journal = context -> {
            ChallengeService.open(context.getSource().getPlayerOrException(), null);
            return 1;
        };
        event.getDispatcher().register(Commands.literal("patates").executes(journal));
        event.getDispatcher().register(Commands.literal("potatoes").executes(journal));
    }

    private static class DepotBlock extends Block {
        DepotBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                Player player, InteractionHand hand, BlockHitResult hit) {
            return useWithoutItem(state, level, pos, player, hit);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer serverPlayer) {
                ChallengeService.open(serverPlayer, pos);
            }
            return InteractionResult.SUCCESS;
        }
    }
}
