package io.github.chabelabela.evolutioncraft.test.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Plays scenes in the real game and takes pictures of them. tools/play.sh starts it and explains the steps of a scene. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ScenePlayer {
    private static final Deque<String> STEPS = load(System.getProperty("evolutioncraft.scene"));

    private static boolean playing = !STEPS.isEmpty();
    private static int pause;
    private static int worlds;
    private static boolean entering;
    private static boolean waiting;
    private static int finishedFrames;
    private static KeyMapping held;
    private static boolean turning;

    private ScenePlayer() {
    }

    /** Only the run "scene" has a file. Everywhere else this class does nothing. */
    private static Deque<String> load(String file) {
        if (file == null) {
            return new ArrayDeque<>();
        }
        try (var lines = Files.lines(Path.of(file))) {
            return new ArrayDeque<>(lines.map(line -> line.replaceFirst("#.*", "").strip()).filter(line -> !line.isEmpty()).toList());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (turning) { // the mouse does both of these
            minecraft.getTutorial().onMouse(20, 0);
            minecraft.player.turn(20, 0);
        }
        if (!playing || minecraft.gui.overlay() != null) {
            return;
        }
        // How long a world takes to load depends on the machine
        if (entering && (minecraft.player == null || minecraft.gui.screen() != null)) {
            return;
        }
        entering = false;
        if (pause-- > 0 || waiting && !showsEverything(minecraft)) {
            return;
        }
        waiting = false;
        if (held != null) {
            held.setDown(false);
            held = null;
        }
        turning = false;
        if (STEPS.isEmpty()) {
            playing = false;
            minecraft.stop();
            return;
        }
        String step = STEPS.removeFirst();
        System.out.println("[scene] " + step);
        play(minecraft, step, step.split(" "));
    }

    @SubscribeEvent
    static void frame(RenderFrameEvent.Post event) {
        finishedFrames = Minecraft.getInstance().levelRenderer.hasRenderedAllSections() ? finishedFrames + 1 : 0;
    }

    /** Whether the land around the player has arrived and is on the screen. On a busy machine that takes a while. */
    private static boolean showsEverything(Minecraft minecraft) {
        if (minecraft.level == null) {
            return true;
        }
        var chunks = minecraft.level.getChunkSource();
        return ChunkPos.rangeClosed(minecraft.player.chunkPosition(), 5).allMatch(chunk -> chunks.hasChunk(chunk.x(), chunk.z())) && finishedFrames >= 10;
    }

    private static void play(Minecraft minecraft, String step, String[] words) {
        if (step.startsWith("/")) {
            minecraft.player.connection.sendCommand(step.substring(1));
            return;
        }
        switch (words[0]) {
            case "world" -> {
                if (minecraft.level != null) {
                    minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
                }
                worlds++;
                var settings = new LevelSettings(world(), GameType.byName(words[2]), LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
                minecraft.createWorldOpenFlows().createFreshLevel(world(), settings, new WorldOptions(Long.parseLong(words[1]), true, false),
                        WorldPresets::createNormalWorldDimensions, new TitleScreen());
                entering = true;
            }
            case "wait" -> {
                waiting = true;
                finishedFrames = 0;
                pause = Integer.parseInt(words[1]) * 20;
            }
            case "look" -> {
                minecraft.player.setYRot(Float.parseFloat(words[1]));
                minecraft.player.setXRot(Float.parseFloat(words[2]));
            }
            case "turn" -> {
                turning = true;
                pause = Integer.parseInt(words[1]) * 20;
            }
            case "tutorial" -> minecraft.getTutorial().setStep(TutorialSteps.MOVEMENT);
            case "hold" -> {
                held = KeyMapping.get("key." + words[1]);
                KeyMapping.click(held.getKey());
                held.setDown(true);
                pause = (int) (Float.parseFloat(words[2]) * 20);
            }
            case "shot" -> Screenshot.grab(minecraft.gameDirectory, words[1] + ".png", minecraft.gameRenderer.mainRenderTarget(), 1, message -> {
            });
            case "leave" -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
            case "delete" -> {
                try {
                    Files.delete(minecraft.getLevelSource().getLevelPath(world()).resolve(words[1]));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            case "open" -> {
                minecraft.createWorldOpenFlows().openWorld(world(), STEPS::clear);
                entering = true;
            }
            default -> throw new IllegalArgumentException("Unknown step: " + step);
        }
    }

    private static String world() {
        return "scene-" + worlds;
    }
}
