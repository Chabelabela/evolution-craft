package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** A button for the cave wall: words with a line of charcoal around them, or of red earth when the mouse is on it. */
final class PaintedButton extends Button {
    private static final Identifier FRAME = EvolutionCraft.id("chronicle/frame");
    private static final int HEIGHT = 20;
    private final Font font;

    /** As wide as its words need it. */
    PaintedButton(Font font, int middle, int y, Component words, Runnable action) {
        super(middle - width(font, words) / 2, y, width(font, words), HEIGHT, words, button -> action.run(), DEFAULT_NARRATION);
        this.font = font;
    }

    private static int width(Font font, Component words) {
        return font.width(words) + 24;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        int colour = this.isHighlighted() ? CaveWall.RED : CaveWall.CHARCOAL;
        graphics.blitSprite(GuiPipeline.TEXTURED, FRAME, this.getX(), this.getY(), this.width, this.height, colour);
        graphics.text(this.font, this.getMessage(), this.getX() + 12, this.getY() + 6, colour, false);
    }
}
