package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Mode;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.ChallengePackets.State;
import fr.patateparjour.PatateParJour;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = PatateParJour.ID, value = Dist.CLIENT)
public final class ChallengeClient {
    private static final int GOLD = 0xffffce7b;
    private static final int GREEN = 0xffa4e394;
    private static final int ORANGE = 0xffffaa55;
    private static final int RED = 0xffffa4a0;
    private static final int BRIGHT_RED = 0xffff6666;
    private static final int CHAT_FADE_TICKS = 200;

    private static Snapshot progress;
    private static int chatVisibleUntil;

    private ChallengeClient() {}

    @SubscribeEvent
    public static void register(RegisterClientPayloadHandlersEvent event) {
        event.register(Snapshot.TYPE, (snapshot, context) -> receive(snapshot));
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        ClientGameAccess.registerHud(event, ChallengeClient::drawHud);
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        progress = null;
        chatVisibleUntil = 0;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChat(ClientChatReceivedEvent event) {
        if (!(event instanceof ClientChatReceivedEvent.System system && system.isOverlay())) {
            chatVisibleUntil = ClientGameAccess.guiTicks(Minecraft.getInstance()) + CHAT_FADE_TICKS;
        }
    }

    private static void receive(Snapshot snapshot) {
        progress = snapshot;
        Minecraft minecraft = Minecraft.getInstance();
        if (snapshot.mode() == Mode.OPEN) {
            ClientGameAccess.setScreen(minecraft, new ChallengeScreen(snapshot, snapshot.depot()));
        } else if (ClientGameAccess.screen(minecraft) instanceof ChallengeScreen screen) {
            screen.update(snapshot);
        } else if (snapshot.mode() == Mode.FAILURE && ClientGameAccess.screen(minecraft) == null
                && minecraft.player != null && minecraft.player.isAlive()) {
            ClientGameAccess.setScreen(minecraft, new ChallengeScreen(snapshot, Optional.empty()));
        }
    }

    private static void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (progress == null || minecraft.level == null || minecraft.player == null || minecraft.player.isSpectator()
                || ClientGameAccess.screen(minecraft) != null || ClientGameAccess.hudHidden(minecraft)) {
            return;
        }
        Component label;
        int color;
        if (progress.state() == State.ACTIVE) {
            var level = minecraft.level;
            long clockTick = level.getOverworldClockTime();
            long remainingTicks = Math.max(0, progress.dawnTick() - clockTick);
            double ticksPerSecond = level.tickRateManager().tickrate() * Math.max(OverworldClockAccess.rate(level), 0.01f);
            long seconds = (long) Math.ceil(remainingTicks / ticksPerSecond);
            color = countdownColor(seconds, clockTick);
            String timer = (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60);
            int timerColor = color;
            label = PatateParJour.message("hud.progress", progress.day(), progress.deposited(), progress.quota())
                    .withStyle(ChatFormatting.WHITE)
                    .append(Component.literal("  |  "))
                    .append(PatateParJour.message("hud.dawn", timer)
                            .withStyle(style -> style.withColor(timerColor & 0x00ffffff)));
        } else if (progress.state() == State.FAILED) {
            label = PatateParJour.message("hud.failed", progress.day());
            color = RED;
        } else {
            return;
        }
        int halfWidth = (minecraft.font.width(label) + 1) / 2;
        int center = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() - 82;
        if (ClientGameAccess.guiTicks(minecraft) < chatVisibleUntil
                && minecraft.options.chatVisibility().get() != ChatVisiblity.HIDDEN) {
            double chatScale = minecraft.options.chatScale().get();
            int chatRight = ChatComponent.getWidth(minecraft.options.chatWidth().get()) + 16;
            int chatTop = graphics.guiHeight() - 40
                    - (int) Math.ceil(ChatComponent.getHeight(minecraft.options.chatHeightUnfocused().get()) * chatScale);
            if (center - halfWidth - 5 < chatRight && y + 11 > chatTop) {
                if (chatRight + 2 * halfWidth + 12 < graphics.guiWidth()) {
                    center = chatRight + halfWidth + 6;
                } else {
                    y = Math.max(6, chatTop - 15);
                }
            }
        }
        graphics.fill(center - halfWidth - 5, y - 3, center + halfWidth + 5, y + 11, 0xbc211d22);
        graphics.fill(center - halfWidth - 5, y - 3, center - halfWidth - 3, y + 11, color);
        graphics.centeredText(minecraft.font, label, center, y, color);
    }

    private static int countdownColor(long seconds, long clockTick) {
        if (progress.metQuota()) {
            return GREEN;
        }
        if (seconds <= 10) {
            return Math.floorMod(clockTick, 20L) < 10 ? BRIGHT_RED : RED;
        }
        return seconds <= 30 ? ORANGE : GOLD;
    }
}
