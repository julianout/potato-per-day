package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets;
import fr.patateparjour.ChallengePackets.Action;
import fr.patateparjour.ChallengePackets.Notice;
import fr.patateparjour.ChallengePackets.Request;
import fr.patateparjour.ChallengePackets.Row;
import fr.patateparjour.ChallengePackets.Snapshot;
import fr.patateparjour.ChallengePackets.State;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import static fr.patateparjour.PatateParJour.message;

final class ChallengeScreen extends ChallengeScreenBase {
    private static final int PANEL_WIDTH = 304;
    private static final int PANEL_HEIGHT = 224;
    private static final int WHITE = 0xfff3ece0;
    private static final int MUTED = 0xffb3abb0;
    private static final int GOLD = 0xffffce7b;
    private static final int GREEN = 0xffa4e394;
    private static final int RED = 0xffffa4a0;
    private static final ItemStack POTATO_ICON = new ItemStack(Items.POTATO);

    private final Optional<GlobalPos> depot;
    private Snapshot snapshot;
    private int x;
    private int y;

    ChallengeScreen(Snapshot snapshot, Optional<GlobalPos> depot) {
        super(message("title"));
        this.snapshot = snapshot;
        this.depot = depot;
    }

    void update(Snapshot snapshot) {
        this.snapshot = snapshot;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        x = (width - PANEL_WIDTH) / 2;
        y = (height - PANEL_HEIGHT) / 2;
        int pageSize = ChallengePackets.PAGE_SIZE;
        int earlier = (snapshot.pageEnd() - 1) / pageSize * pageSize;
        addRenderableWidget(Button.builder(Component.literal("<"), button -> request(Action.PAGE, earlier))
                .bounds(x + 252, y + 12, 18, 18).tooltip(Tooltip.create(message("page.earlier"))).build())
                .active = earlier > 0;
        addRenderableWidget(Button.builder(Component.literal(">"),
                        button -> request(Action.PAGE, snapshot.pageEnd() + pageSize))
                .bounds(x + 274, y + 12, 18, 18).tooltip(Tooltip.create(message("page.later"))).build())
                .active = snapshot.pageEnd() < snapshot.day();

        switch (snapshot.state()) {
            case READY -> addAction("button.start", Action.START, 12, 164);
            case ACTIVE -> addAction("button.deposit", Action.DEPOSIT, 12, 164).active =
                    depot.isPresent() && !snapshot.metQuota();
            case FAILED -> {
                addAction("button.continue", Action.CONTINUE, 12, 92);
                addAction("button.stop", Action.STOP, 110, 82);
            }
            case STOPPED -> addAction("button.restart", Action.START, 12, 164);
        }
        addRenderableWidget(Button.builder(message("button.close"), button -> onClose())
                .bounds(x + 214, y + 193, 78, 20).build());
    }

    private Button addAction(String label, Action action, int left, int buttonWidth) {
        return addRenderableWidget(Button.builder(message(label), button -> request(action, 0))
                .bounds(x + left, y + 193, buttonWidth, 20).build());
    }

    private void request(Action action, int pageEnd) {
        ClientPacketDistributor.sendToServer(new Request(action, snapshot.day(), pageEnd, depot));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    protected void drawContent(GuiGraphicsExtractor graphics) {
        graphics.fill(x - 1, y - 1, x + PANEL_WIDTH + 1, y + PANEL_HEIGHT + 1, 0xff5d4c40);
        graphics.fill(x, y, x + PANEL_WIDTH, y + PANEL_HEIGHT, 0xff211d22);
        graphics.fill(x, y, x + PANEL_WIDTH, y + 3, 0xffd5a35b);
        graphics.fill(x, y + 3, x + PANEL_WIDTH, y + 43, 0xff30282b);

        graphics.fill(x + 12, y + 10, x + 36, y + 34, 0xff493723);
        graphics.item(POTATO_ICON, x + 16, y + 14);
        graphics.text(font, title, x + 44, y + 12, WHITE);
        graphics.text(font, snapshot.state() == State.READY ? message("intro.sequence")
                : message("header.day", snapshot.day()), x + 44, y + 25, GOLD);

        if (snapshot.state() == State.READY) {
            graphics.centeredText(font, message("intro.rule"), x + PANEL_WIDTH / 2, y + 90, WHITE);
            graphics.centeredText(font, message("intro.dawn"), x + PANEL_WIDTH / 2, y + 107, MUTED);
        } else {
            drawHistory(graphics);
        }

        graphics.fill(x + 12, y + 168, x + 292, y + 169, 0xff514348);
        graphics.text(font, footer(), x + 12, y + 177, footerColor());
    }

    private void drawHistory(GuiGraphicsExtractor graphics) {
        graphics.text(font, message("table.day"), x + 22, y + 51, MUTED);
        graphics.text(font, message("table.deposited"), x + 84, y + 51, MUTED);
        graphics.text(font, message("table.quota"), x + 156, y + 51, MUTED);
        graphics.text(font, message("table.result"), x + 225, y + 51, MUTED);

        int top = y + 64;
        for (Row row : snapshot.rows()) {
            int background = switch (row.status()) {
                case TODAY -> 0xff423323;
                case PASSED -> 0xff273628;
                case FAILED -> 0xff57292f;
            };
            int accent = switch (row.status()) {
                case TODAY -> GOLD;
                case PASSED -> GREEN;
                case FAILED -> RED;
            };
            Component result = switch (row.status()) {
                case TODAY -> message(snapshot.metQuota() ? "result.met" : "result.today");
                case PASSED -> message("result.passed");
                case FAILED -> message("result.failed");
            };
            graphics.fill(x + 12, top, x + 292, top + 15, background);
            graphics.fill(x + 12, top, x + 14, top + 15, accent);
            graphics.text(font, Integer.toString(row.day()), x + 22, top + 4, WHITE);
            graphics.text(font, row.deposited(), x + 84, top + 4, WHITE);
            graphics.text(font, row.quota(), x + 156, top + 4, WHITE);
            graphics.text(font, result, x + 225, top + 4, accent);
            top += 17;
        }
    }

    private Component footer() {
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
        if (snapshot.notice() != Notice.NONE || snapshot.state() == State.FAILED) {
            return RED;
        }
        return snapshot.metQuota() ? GREEN : MUTED;
    }
}
