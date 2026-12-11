package fr.patateparjour.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

abstract class ChallengeScreenBase extends Screen {
    ChallengeScreenBase(Component title) {
        super(title);
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics) {
        drawContent(graphics);
        super.extractRenderState(graphics);
    }

    protected abstract void drawContent(GuiGraphicsExtractor graphics);

    protected static void banner(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height) {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, height, width, height);
    }

    abstract static class JournalButton extends Button {
        JournalButton(int x, int y, int width, int height, Component label, OnPress action) {
            super(x, y, width, height, label, action, DEFAULT_NARRATION);
        }

        @Override
        protected final void extractContents(GuiGraphicsExtractor graphics) {
            drawButton(graphics, isHighlighted());
        }

        protected abstract void drawButton(GuiGraphicsExtractor graphics, boolean highlighted);
    }
}
