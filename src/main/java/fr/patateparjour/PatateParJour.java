package fr.patateparjour;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class PatateParJour {
    public static final String ID = "patateparjour";
    static final ResourceKey<Block> DEPOT = ResourceKey.create(Registries.BLOCK, id("depot"));
    static final ResourceKey<Item> DEPOT_ITEM = ResourceKey.create(Registries.ITEM, DEPOT.identifier());

    private PatateParJour() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static MutableComponent message(String key, Object... args) {
        return Component.translatable(ID + "." + key, args);
    }

    static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        Command<CommandSourceStack> journal = context -> {
            ChallengeService.open(context.getSource().getPlayerOrException(), null);
            return 1;
        };
        dispatcher.register(Commands.literal("patates").executes(journal));
        dispatcher.register(Commands.literal("potatoes").executes(journal));
    }
}
