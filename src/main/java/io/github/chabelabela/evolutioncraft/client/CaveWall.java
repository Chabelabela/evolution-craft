package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/** The cave wall that our screens are painted on, and the drawings. */
final class CaveWall {
    private static final Identifier WALL = texture(EvolutionCraft.id("wall"));
    private static final Identifier SHADOW = texture(EvolutionCraft.id("shadow"));
    static final int DRAWING = 32;
    static final int CHARCOAL = 0xFF2B1C16;
    static final int FAINT_CHARCOAL = 0x502B1C16;
    static final int RED = 0xFF8A2C14;

    private CaveWall() {
    }

    static Identifier texture(Identifier name) {
        return name.withPath(path -> "textures/gui/chronicle/" + path + ".png");
    }

    /** How far everything stays away from the edges. */
    static int margin(int width) {
        return Math.max(12, width / 24);
    }

    static void extract(GuiGraphicsExtractor graphics) {
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.blit(GuiPipeline.TEXTURED, WALL, 0, 0, 0, 0, width, height, 512, 512);
        graphics.blit(GuiPipeline.TEXTURED, SHADOW, 0, 0, 0, 0, width, height, 64, 64, 64, 64);
        Minecraft.getInstance().gui.hud.extractDeferredSubtitles();
    }

    /** A picture shows the same drawing four times, side by side: as a smudge, half finished, finished, and with colour. */
    static void extractDrawing(GuiGraphicsExtractor graphics, ResourceKey<Discovery> discovery, DiscoveryState state) {
        int stage = switch (state) {
            case HIDDEN, HINTED -> 0;
            case YOURS -> 1;
            case TOLD -> 2;
            case KNOWN -> 3;
        };
        graphics.blit(GuiPipeline.TEXTURED, texture(discovery.identifier()), 0, 0, stage * DRAWING, 0, DRAWING, DRAWING, 4 * DRAWING, DRAWING);
    }
}
