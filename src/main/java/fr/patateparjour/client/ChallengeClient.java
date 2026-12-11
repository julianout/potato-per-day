package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Mode;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.ChallengePackets.State;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.ChatVisiblity;

import static fr.patateparjour.PatateParJour.message;
import static fr.patateparjour.client.JournalStyle.*;

public final class ChallengeClient {
    private static final int CHAT_FADE_TICKS = 200;
    private static Snapshot progress;
    private static int chatVisibleUntil;
    private static boolean pendingFailure;

    private ChallengeClient() {}

    static void disconnect() {
        progress = null;
        pendingFailure = false;
        chatVisibleUntil = 0;
    }

    static void onChat() {
        chatVisibleUntil = ClientGameAccess.guiTicks(Minecraft.getInstance()) + CHAT_FADE_TICKS;
    }

    static void receive(Snapshot snapshot) {
        progress = snapshot;
        Minecraft minecraft = Minecraft.getInstance();
        if (snapshot.state() != State.FAILED) pendingFailure = false;
        if (snapshot.mode() == Mode.OPEN) {
            pendingFailure = false;
            ClientGameAccess.setScreen(minecraft, new ChallengeScreen(snapshot, snapshot.depot()));
        } else if (ClientGameAccess.screen(minecraft) instanceof ChallengeScreen screen) {
            pendingFailure = false;
            screen.update(snapshot);
        } else if (snapshot.mode() == Mode.FAILURE) {
            pendingFailure = true;
        }
    }

    static void tick(Minecraft minecraft) {
        if (!pendingFailure || ClientGameAccess.screen(minecraft) != null || minecraft.level == null
                || minecraft.player == null || !minecraft.player.isAlive() || minecraft.player.isSpectator()) return;
        pendingFailure = false;
        ClientGameAccess.setScreen(minecraft, new ChallengeScreen(progress, Optional.empty()));
    }

    record Countdown(Component label, int color) {}

    static Countdown countdown(Snapshot snapshot, ClientLevel level) {
        long clockTick = level.getOverworldClockTime();
        long remainingTicks = Math.max(0, snapshot.dawnTick() - clockTick);
        double speed = (double) level.tickRateManager().tickrate() * OverworldClockAccess.rate(level);
        if (speed <= 0 || !level.tickRateManager().runsNormally()) {
            return new Countdown(message("hud.paused"), MUTED);
        }
        long seconds = (long) Math.ceil(remainingTicks / speed);
        int color = snapshot.metQuota() ? GREEN
                : seconds <= 10 ? (Math.floorMod(clockTick, 20L) < 10 ? 0xffff5656 : RED)
                : seconds <= 30 ? 0xffffa04d : GOLD;
        String timer = (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + (seconds % 60);
        return new Countdown(message("hud.dawn", timer), color);
    }

    static void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (progress == null || mc.level == null || mc.player == null || mc.player.isSpectator()
                || ClientGameAccess.screen(mc) != null || ClientGameAccess.hudHidden(mc)) {
            return;
        }
        boolean failed = progress.state() == State.FAILED;
        if (!failed && progress.state() != State.ACTIVE) return;

        var font = mc.font;
        Component day = message("header.day", progress.day());
        String amount = progress.deposited() + " / " + progress.quota();
        Countdown clock = failed ? null : countdown(progress, mc.level);
        Component label = failed ? message("hud.failed", progress.day()) : clock.label();
        int width = failed ? font.width(label) + 32 : font.width(day) + font.width(amount) + font.width(label) + 72;
        int x = (graphics.guiWidth() - width) / 2;
        int y = graphics.guiHeight() - 88;
        if (ClientGameAccess.guiTicks(mc) < chatVisibleUntil
                && mc.options.chatVisibility().get() != ChatVisiblity.HIDDEN) {
            double chatScale = mc.options.chatScale().get();
            int right = ChatComponent.getWidth(mc.options.chatWidth().get()) + 16;
            int top = graphics.guiHeight() - 40
                    - (int) Math.ceil(ChatComponent.getHeight(mc.options.chatHeightUnfocused().get()) * chatScale);
            if (x < right && y + 21 > top) {
                if (right + width + 6 < graphics.guiWidth()) {
                    x = right + 3;
                } else {
                    y = Math.max(4, top - 24);
                }
            }
        }

        graphics.fill(x + 1, y + 1, x + width - 1, y + 20, 0xdd101c27);
        if (failed) {
            cross(graphics, x + 7, y + 7, RED);
            graphics.text(font, label, x + 21, y + 7, RED);
            return;
        }
        graphics.text(font, day, x + 8, y + 5, GOLD);
        int icon = x + font.width(day) + 15;
        graphics.item(POTATO, icon, y + 1);
        graphics.text(font, amount, icon + 18, y + 5, progress.metQuota() ? GREEN : PAPER);
        int timer = x + width - font.width(label) - 8;
        graphics.fill(timer - 24, y + 4, timer - 23, y + 14, 0xff586373);
        sun(graphics, timer - 16, y + 5, clock.color());
        graphics.text(font, label, timer, y + 5, clock.color());
        meter(graphics, x + 7, y + 16, width - 14, 2, progress, progress.metQuota() ? GREEN : GOLD);
    }
}
