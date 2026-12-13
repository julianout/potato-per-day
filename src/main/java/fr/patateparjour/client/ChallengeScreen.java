package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets;
import fr.patateparjour.ChallengePackets.Action;
import fr.patateparjour.ChallengePackets.Notice;
import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Row;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.ChallengePackets.State;
import fr.patateparjour.ChallengePackets.Status;
import fr.patateparjour.PatateParJour;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import static fr.patateparjour.PatateParJour.message;
import static fr.patateparjour.client.JournalStyle.*;

final class ChallengeScreen extends ChallengeScreenBase {
    private static final Identifier FARM = PatateParJour.id("textures/gui/farm.png");
    private static final int WIDTH = 304;
    private static final int ROW_TOP = 108;
    private static final int ROW_HEIGHT = 12;
    private static final int PAGE_SIZE = ChallengePackets.PAGE_SIZE;
    private final Optional<GlobalPos> depot;
    private Snapshot snapshot;
    private RemainingPotatoes remaining;
    private boolean confirmingRestart;
    private int x;
    private int y;
    private int panelHeight;

    ChallengeScreen(Snapshot snapshot, Optional<GlobalPos> depot) {
        super(message("title"));
        this.snapshot = snapshot;
        this.remaining = RemainingPotatoes.calculate(snapshot.day(), snapshot.deposited(), snapshot.metQuota());
        this.depot = depot;
    }

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        this.remaining = RemainingPotatoes.calculate(snapshot.day(), snapshot.deposited(), snapshot.metQuota());
        confirmingRestart = false;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        panelHeight = snapshot.state() == State.READY ? 176 : ROW_TOP + ROW_HEIGHT * PAGE_SIZE + 50;
        x = (width - WIDTH) / 2;
        y = (height - panelHeight) / 2;
        if (snapshot.day() > PAGE_SIZE) {
            int earlier = (snapshot.pageEnd() - 1) / PAGE_SIZE * PAGE_SIZE;
            Control back = addRenderableWidget(new Control(x + 214, y + 89, 18, 16, Component.literal("<"),
                    Tone.SECONDARY, button -> request(Action.PAGE, earlier)));
            back.setTooltip(Tooltip.create(message("page.earlier")));
            back.active = earlier > 0;
            Control next = addRenderableWidget(new Control(x + 274, y + 89, 18, 16, Component.literal(">"),
                    Tone.SECONDARY, button -> request(Action.PAGE, snapshot.pageEnd() + PAGE_SIZE)));
            next.setTooltip(Tooltip.create(message("page.later")));
            next.active = snapshot.pageEnd() < snapshot.day();
        }

        int controlsY = y + panelHeight - 31;
        // Keep the destructive confirmation away from both Stop and Restart, even on a double click.
        if (confirmingRestart) {
            addRenderableWidget(new Control(x + 12, controlsY, 190, 21, message("button.cancel"),
                    Tone.SECONDARY, button -> confirmRestart(false)));
            action("button.reset", Action.START, 208, 84, Tone.DANGER);
            return;
        }
        switch (snapshot.state()) {
            case READY -> action("button.start", Action.START, 12, 190, Tone.PRIMARY);
            case ACTIVE -> action("button.deposit", Action.DEPOSIT, 12, 190, Tone.PRIMARY).active =
                    depot.isPresent() && !snapshot.metQuota();
            case FAILED -> {
                action("button.continue", Action.CONTINUE, 12, 128, Tone.PRIMARY);
                action("button.stop", Action.STOP, 146, 56, Tone.DANGER);
            }
            case STOPPED -> addRenderableWidget(new Control(x + 12, controlsY, 128, 21, message("button.restart"),
                    Tone.SECONDARY, button -> confirmRestart(true)));
        }
        addRenderableWidget(new Control(x + 208, controlsY, 84, 21, message("button.close"),
                Tone.SECONDARY, button -> onClose()));
    }

    private void confirmRestart(boolean confirm) {
        confirmingRestart = confirm;
        rebuildWidgets();
    }

    private Control action(String key, Action action, int offset, int width, Tone tone) {
        return addRenderableWidget(new Control(x + offset, y + panelHeight - 31, width, 21, message(key), tone,
                button -> request(action, 0)));
    }

    private void request(Action action, int pageEnd) {
        LoaderClient.send(new Request(action, snapshot.day(), pageEnd, depot));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void drawContent(GuiGraphicsExtractor g) {
        g.fill(x - 2, y + 2, x + WIDTH + 3, y + panelHeight + 5, 0x66061018);
        frame(g, x - 2, y - 2, WIDTH + 4, panelHeight + 4, INK, 0xff627281);
        g.fill(x, y, x + WIDTH, y + panelHeight, 0xff192633);
        banner(g, FARM, x, y, WIDTH, 40);
        g.fill(x, y + 40, x + WIDTH, y + 41, 0xff976539);
        frame(g, x + 12, y + 8, 24, 24, 0xffaa8050, 0xff493426);
        g.item(POTATO, x + 16, y + 12);
        g.text(font, title.copy().withStyle(ChatFormatting.BOLD), x + 44, y + 10, PAPER);
        g.text(font, snapshot.state() == State.READY ? message("intro.challenge") : message("header.day", snapshot.day()),
                x + 44, y + 23, GOLD);

        if (snapshot.state() == State.READY) {
            drawIntro(g);
        } else {
            drawSummary(g);
            drawHistory(g);
        }
        int bottom = y + panelHeight;
        Component hint = footer();
        g.text(font, hint, x + (WIDTH - font.width(hint)) / 2, bottom - 45, footerColor(), false);
    }

    private void drawIntro(GuiGraphicsExtractor g) {
        g.centeredText(font, message("intro.rule"), x + WIDTH / 2, y + 52, PAPER);
        for (int i = 0; i < 4; i++) {
            int left = x + 12 + i * 74;
            frame(g, left, y + 69, 58, 39, i == 0 ? 0xffb48a51 : 0xff3f5366, 0xff223445);
            g.centeredText(font, message("header.day", i + 1), left + 29, y + 76, i == 0 ? GOLD : MUTED);
            g.item(POTATO, left + 14, y + 87);
            g.text(font, Integer.toString(1 << i), left + 34, y + 91, PAPER);
            if (i < 3) g.centeredText(font, Component.literal(">"), left + 66, y + 85, GOLD);
        }
        g.centeredText(font, message("intro.dawn"), x + WIDTH / 2, y + 118, PAPER);
    }

    private void drawSummary(GuiGraphicsExtractor g) {
        boolean active = snapshot.state() == State.ACTIVE;
        int accent = !active ? RED : snapshot.metQuota() ? GREEN : GOLD;
        String amount = snapshot.deposited() + " / " + snapshot.quota();
        Component delivered = message("summary.delivered", amount);
        Component status;
        int color;
        if (active && minecraft.level != null) {
            var clock = ChallengeClient.countdown(snapshot, minecraft.level);
            status = clock.label();
            color = clock.color();
        } else {
            status = message(snapshot.state() == State.FAILED ? "summary.failed" : "summary.stopped");
            color = RED;
        }
        int right = x + WIDTH - 12 - font.width(status);
        if (x + 12 + font.width(delivered) > right - 22) delivered = Component.literal(amount);
        g.text(font, delivered, x + 12, y + 48, PAPER);
        if (active) sun(g, right - 16, y + 48, color);
        g.text(font, status, right, y + 48, color);
        meter(g, x + 12, y + 61, WIDTH - 24, 5, snapshot, accent);
        g.text(font, message(active ? "summary.remaining" : "summary.missing", remaining.potatoes()),
                x + 12, y + 70, accent, false);
        Component stacks = remaining.loose() > 0
                ? message("summary.stacks_loose", remaining.stacks(), remaining.loose())
                : message("summary.stacks", remaining.stacks());
        g.text(font, stacks, x + 12, y + 80, MUTED, false);
    }

    private void drawHistory(GuiGraphicsExtractor g) {
        g.text(font, message("journal"), x + 12, y + 93, MUTED, false);
        if (snapshot.day() > PAGE_SIZE) {
            int page = 1 + (snapshot.pageEnd() - 1) / PAGE_SIZE;
            int pages = 1 + (snapshot.day() - 1) / PAGE_SIZE;
            g.centeredText(font, page + " / " + pages, x + 253, y + 93, MUTED);
        }

        int top = y + ROW_TOP;
        for (Row row : snapshot.rows()) {
            boolean failed = row.status() == Status.FAILED;
            boolean today = row.status() == Status.TODAY;
            boolean success = !failed && (!today || snapshot.metQuota());
            int accent = failed ? RED : success ? GREEN : GOLD;
            int background = failed ? 0xff522d37 : success ? 0xff213d39 : 0xff433928;
            Component result = message(failed ? "result.failed" : !today ? "result.passed"
                    : success ? "result.met" : "result.today");
            g.fill(x + 12, top, x + 292, top + ROW_HEIGHT - 1, background);
            g.fill(x + 12, top, x + 14, top + ROW_HEIGHT - 1, accent);
            g.text(font, message("header.day", row.day()), x + 22, top + 2, PAPER, false);
            String counts = row.deposited() + " / " + row.quota();
            g.text(font, counts, x + 142 - font.width(counts) / 2, top + 2, PAPER, false);
            if (failed) cross(g, x + 211, top + 2, accent);
            else if (success) checkmark(g, x + 211, top + 2, accent);
            else g.fill(x + 213, top + 4, x + 218, top + 8, accent);
            g.text(font, result, x + 226, top + 2, accent, false);
            top += ROW_HEIGHT;
        }
    }

    private Component footer() {
        if (confirmingRestart) return message("hint.reset");
        return switch (snapshot.notice()) {
            case NO_POTATOES -> message("notice.no_potatoes");
            case TOO_FAR -> message("notice.too_far");
            case SPECTATOR -> message("notice.spectator");
            case NONE -> switch (snapshot.state()) {
                case READY -> message("hint.start");
                case ACTIVE -> snapshot.metQuota() ? message("hint.met")
                        : message(depot.isPresent() ? "hint.deposit" : "hint.find_depot");
                case FAILED -> message("hint.failed");
                case STOPPED -> message("hint.stopped");
            };
        };
    }

    private int footerColor() {
        if (confirmingRestart || snapshot.notice() != Notice.NONE) return RED;
        return snapshot.metQuota() ? GREEN : MUTED;
    }
}
