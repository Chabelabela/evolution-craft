package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.client.ChronicleContent.Entry;
import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** A painted cave wall. On the left are the drawings, on the right the words for the chosen one, and at the bottom what's needed to end the age. */
final class ChronicleScreen extends Screen {
    private static final Identifier WALL = texture(EvolutionCraft.id("wall"));
    private static final Identifier SHADOW = texture(EvolutionCraft.id("shadow"));
    private static final Identifier CHOSEN = texture(EvolutionCraft.id("chosen"));
    private static final Identifier NEW = texture(EvolutionCraft.id("new"));
    private static final int DRAWING = 32;
    private static final int CHARCOAL = 0xFF2B1C16;
    private static final int FAINT_CHARCOAL = 0x502B1C16;
    private static final int RED = 0xFF8A2C14;

    /** Stays when the screen closes, so that it opens again in the same place. */
    private static @Nullable ResourceKey<Discovery> chosen;

    private ChronicleContent content;
    private int margin;
    private int wordsX;
    private int neededY;

    ChronicleScreen() {
        super(Component.translatable("screen.evolutioncraft.chronicle"));
        this.content = ChronicleContent.of(this.minecraft.player);
        // Something new comes first, then whatever was open the last time
        chosen = this.content.entries().stream()
                .filter(entry -> Seen.isNew(entry.key(), entry.state()))
                .findFirst().orElseGet(this::chosen).key();
    }

    private static Identifier texture(Identifier name) {
        return name.withPath(path -> "textures/gui/chronicle/" + path + ".png");
    }

    private Entry chosen() {
        return this.content.entries().stream()
                .filter(entry -> entry.key().equals(chosen))
                .findFirst().orElseGet(this.content.entries()::getFirst);
    }

    private static void choose(Entry entry) {
        chosen = entry.key();
        Seen.look(entry.key(), entry.state());
    }

    @Override
    protected void init() {
        this.margin = Math.max(12, this.width / 24);
        this.neededY = this.height - this.margin - this.font.lineHeight * this.font.split(this.content.needed(), this.width - 2 * this.margin).size();
        int wallWidth = (this.width - 3 * this.margin) * 3 / 5;
        this.wordsX = 2 * this.margin + wallWidth;

        float cellWidth = (float) wallWidth / Discovery.PLACES_IN_A_ROW;
        float cellHeight = (float) (this.neededY - 6 - this.margin) / Discovery.ROWS;
        // With some room around it, but so that every pixel of a drawing becomes a whole number of pixels on the screen.
        // It's never smaller than its own size, which just fits on a screen of 320 by 180.
        float pixel = 1F / this.minecraft.getWindow().getGuiScale();
        float scale = Math.max(1, (int) (0.9F * Math.min(cellWidth, cellHeight) / DRAWING / pixel) * pixel);
        float size = DRAWING * scale;
        for (Entry entry : this.content.entries()) {
            int place = entry.discovery().place();
            // Nobody paints a cave in straight rows
            double x = (place % Discovery.PLACES_IN_A_ROW + 0.5) * cellWidth + Math.sin(place * 2.4) * 0.4 * (cellWidth - size) - size / 2;
            double y = (place / Discovery.PLACES_IN_A_ROW + 0.5) * cellHeight + Math.cos(place * 3.7) * 0.4 * (cellHeight - size) - size / 2;
            this.addRenderableWidget(new Drawing(entry, this.margin + (int) x, this.margin + (int) y, scale));
        }
        choose(this.chosen());
    }

    /** With several players the game goes on meanwhile, and someone else in the tribe may tell something. */
    @Override
    public void tick() {
        ChronicleContent now = ChronicleContent.of(this.minecraft.player);
        if (!now.equals(this.content)) {
            this.content = now;
            this.rebuildWidgets();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.blit(GuiPipeline.TEXTURED, WALL, 0, 0, 0, 0, this.width, this.height, 512, 512);
        graphics.blit(GuiPipeline.TEXTURED, SHADOW, 0, 0, 0, 0, this.width, this.height, 64, 64, 64, 64);
        this.minecraft.gui.hud.extractDeferredSubtitles();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        Entry entry = this.chosen();
        int wordsWidth = this.width - this.margin - this.wordsX;
        int y = this.margin + 8;
        if (entry.title() != null) {
            y = graphics.textWithWordWrap(this.font, entry.title(), this.wordsX, y, wordsWidth, RED, false) + 5;
        }
        for (Component words : entry.words()) {
            y = graphics.textWithWordWrap(this.font, words, this.wordsX, y, wordsWidth, CHARCOAL, false) + 8;
        }
        if (entry.state() == DiscoveryState.TOLD) { // a stroke for every thought, in groups of five
            for (int i = 0; i < entry.discovery().thoughts(); i++) {
                int x = this.wordsX + i * 8 + i / 5 * 6;
                graphics.fill(x, y, x + 3, y + 12, i < entry.thoughts() ? RED : FAINT_CHARCOAL);
            }
            y += 20;
        }
        int cell = Math.clamp((this.neededY - 6 - y) / Cells.SIZE, 1, 6);
        for (int i = 0; i < entry.shapes().size(); i++) {
            drawShape(graphics, entry.shapes().get(i), this.wordsX + i * (Cells.SIZE + 1) * cell, y, cell);
        }
        graphics.textWithWordWrap(this.font, this.content.needed(), this.margin, this.neededY, this.width - 2 * this.margin, CHARCOAL, false);
    }

    /** What has to be left of a stone, and behind it the whole stone. */
    private static void drawShape(GuiGraphicsExtractor graphics, Cells shape, int left, int top, int cell) {
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                if (Cells.STONE.has(x, y)) {
                    graphics.fill(left + x * cell, top + y * cell, left + (x + 1) * cell, top + (y + 1) * cell, shape.has(x, y) ? CHARCOAL : FAINT_CHARCOAL);
                }
            }
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (OpenChronicle.KEY.matches(event)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    /** Its picture shows the same drawing four times, side by side: as a smudge, half finished, finished, and with colour. */
    private static final class Drawing extends Button {
        private final Entry entry;
        private final float scale;

        private Drawing(Entry entry, int x, int y, float scale) {
            super(x, y, Math.round(DRAWING * scale), Math.round(DRAWING * scale), entry.spoken(), button -> choose(entry), DEFAULT_NARRATION);
            this.entry = entry;
            this.scale = scale;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor graphics) {
            int stage = switch (this.entry.state()) {
                case HIDDEN, HINTED -> 0;
                case YOURS -> 1;
                case TOLD -> 2;
                case KNOWN -> 3;
            };
            graphics.pose().pushMatrix();
            graphics.pose().translate(this.getX(), this.getY());
            graphics.pose().scale(this.scale);
            graphics.blit(GuiPipeline.TEXTURED, texture(this.entry.key().identifier()), 0, 0, stage * DRAWING, 0, DRAWING, DRAWING, 4 * DRAWING, DRAWING);
            boolean isChosen = this.entry.key().equals(chosen);
            if (isChosen || this.isHighlighted()) {
                graphics.blit(GuiPipeline.TEXTURED, CHOSEN, 0, DRAWING, 0, 0, DRAWING, 6, DRAWING, 6, isChosen ? 0xFFFFFFFF : 0x70FFFFFF);
            }
            if (Seen.isNew(this.entry.key(), this.entry.state())) {
                graphics.blit(GuiPipeline.TEXTURED, NEW, DRAWING - 3, 0, 0, 0, 6, 6, 6, 6);
            }
            graphics.pose().popMatrix();
        }
    }
}
