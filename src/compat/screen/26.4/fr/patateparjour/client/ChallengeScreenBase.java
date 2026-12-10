package fr.patateparjour.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
}
