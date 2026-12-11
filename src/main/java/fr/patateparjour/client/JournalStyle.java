package fr.patateparjour.client;

import fr.patateparjour.ChallengePackets.Snapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class JournalStyle {
    static final int PAPER = 0xfff9f4e3;
    static final int MUTED = 0xffb3c3cf;
    static final int GOLD = 0xffffce72;
    static final int GREEN = 0xffa4edaa;
    static final int RED = 0xffffa7a5;
    static final int INK = 0xff0c141d;
    static final ItemStack POTATO = new ItemStack(Items.POTATO);

    private JournalStyle() {}

    static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int border, int fill) {
        g.fill(x + 1, y, x + w - 1, y + h, border);
        g.fill(x, y + 1, x + w, y + h - 1, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    // Large counts in existing snapshots use the compact "2^n" or "~2^n" notation.
    static double fraction(Snapshot snapshot) {
        if (snapshot.metQuota()) return 1;
        String value = snapshot.deposited();
        try {
            int power = value.indexOf('^');
            double count = power < 0 ? Double.parseDouble(value)
                    : Math.scalb(1.0, Integer.parseInt(value.substring(power + 1)));
            return Math.clamp(Math.scalb(count, 1 - snapshot.day()), 0.0, 1.0);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    static void meter(GuiGraphicsExtractor g, int x, int y, int width, int height, Snapshot snapshot, int color) {
        g.fill(x, y, x + width, y + height, 0xff394856);
        double value = fraction(snapshot);
        if (value > 0) {
            int filled = Math.clamp((int) (width * value), 1, width);
            g.fill(x, y, x + filled, y + height, color);
            if (height >= 4) {
                g.fill(x, y, x + filled, y + 1, 0x44ffffff);
                g.fill(x, y + height - 1, x + filled, y + height, 0x44000000);
            }
        }
    }

    static void checkmark(GuiGraphicsExtractor g, int x, int y, int color) {
        for (int i = 0; i < 3; i++) g.fill(x + i, y + 3 + i, x + i + 2, y + 5 + i, color);
        for (int i = 1; i <= 5; i++) g.fill(x + 2 + i, y + 5 - i, x + 4 + i, y + 7 - i, color);
    }

    static void cross(GuiGraphicsExtractor g, int x, int y, int color) {
        for (int i = 0; i < 6; i++) {
            g.fill(x + 1 + i, y + i, x + 3 + i, y + 2 + i, color);
            g.fill(x + 6 - i, y + i, x + 8 - i, y + 2 + i, color);
        }
    }

    static void sun(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y + 7, x + 11, y + 8, color);
        g.fill(x + 2, y + 4, x + 9, y + 6, color);
        g.fill(x + 3, y + 3, x + 8, y + 4, color);
        g.fill(x + 5, y, x + 6, y + 2, color);
        g.fill(x, y + 2, x + 2, y + 3, color);
        g.fill(x + 9, y + 2, x + 11, y + 3, color);
    }

    enum Tone {
        PRIMARY(0xff3d784f, 0xff519563, 0xff79be7b),
        SECONDARY(0xff344455, 0xff495d72, 0xff627487),
        DANGER(0xff843e48, 0xffab4c55, 0xffcc6970);

        final int normal;
        final int hover;
        final int light;

        Tone(int normal, int hover, int light) {
            this.normal = normal;
            this.hover = hover;
            this.light = light;
        }
    }

    static final class Control extends ChallengeScreenBase.JournalButton {
        private final Tone tone;

        Control(int x, int y, int width, int height, Component label, Tone tone, OnPress action) {
            super(x, y, width, height, label, action);
            this.tone = tone;
        }

        @Override
        protected void drawButton(GuiGraphicsExtractor g, boolean highlighted) {
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            int base = !active ? 0xff283542 : highlighted ? tone.hover : tone.normal;
            frame(g, x, y, w, h, active && highlighted ? PAPER : INK, base);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, active ? tone.light : 0xff394957);
            g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, 0x45000000);
            var font = Minecraft.getInstance().font;
            g.text(font, getMessage(), x + (w - font.width(getMessage())) / 2, y + (h - 8) / 2,
                    active ? PAPER : 0xff96a6b1, active);
        }
    }
}
