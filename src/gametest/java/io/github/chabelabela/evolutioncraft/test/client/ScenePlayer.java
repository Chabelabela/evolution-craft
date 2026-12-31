package io.github.chabelabela.evolutioncraft.test.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BooleanSupplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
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
import org.lwjgl.sdl.SDLKeyboard;

/** Plays scenes in the real game and takes pictures of them. tools/play.sh starts it and explains the steps of a scene. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ScenePlayer {
    private static final Deque<String> STEPS = load(System.getProperty("evolutioncraft.scene"));

    private static boolean playing = !STEPS.isEmpty();
    private static int worlds;
    /** How many ticks the current step has taken, how many it takes at least, and what it waits for after that. */
    private static int ticks;
    private static int pause;
    private static BooleanSupplier done = () -> true;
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
        if (!playing || minecraft.gui.overlay() != null) {
            return;
        }
        if (turning) { // the mouse does both of these
            minecraft.getTutorial().onMouse(20, 0);
            minecraft.player.turn(20, 0);
        }
        ticks++;
        if (ticks <= pause || !done.getAsBoolean()) {
            if (ticks % 200 == 0) { // play.sh takes a silent game for a hung one
                System.out.println("[scene] ... " + ticks / 20 + " seconds");
            }
            if (ticks > pause + 2400) {
                throw new IllegalStateException("The last step still isn't done after 2 minutes");
            }
            return;
        }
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
        ticks = 0;
        pause = 0;
        done = () -> true;
        play(minecraft, step, step.split(" "));
    }

    @SubscribeEvent
    static void frame(RenderFrameEvent.Post event) {
        finishedFrames = Minecraft.getInstance().levelRenderer.hasRenderedAllSections() ? finishedFrames + 1 : 0;
    }

    private static boolean isInWorld(Minecraft minecraft) {
        return minecraft.player != null && minecraft.gui.screen() == null;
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
                done = () -> isInWorld(minecraft); // first of all, because the game goes on ticking while it loads
                if (minecraft.level != null) {
                    minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
                }
                minecraft.getWindow().setWindowed(1280, 720); // the scene before may have changed it, and every mouse step counts on this size
                worlds++;
                var settings = new LevelSettings(world(), GameType.byName(words[2]), LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
                minecraft.createWorldOpenFlows().createFreshLevel(world(), settings, new WorldOptions(Long.parseLong(words[1]), true, false),
                        WorldPresets::createNormalWorldDimensions, new TitleScreen());
            }
            case "wait" -> {
                pause = (int) (Float.parseFloat(words[1]) * 20);
                finishedFrames = 0;
                done = () -> showsEverything(minecraft);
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
            case "down", "up" -> {
                KeyMapping.get("key." + words[1]).setDown(words[0].equals("down"));
                pause = 3; // the server has to hear of it too
            }
            case "press" -> {
                int scancode = InputConstants.getKey("key.keyboard." + words[1]).getValue();
                var key = new KeyEvent(scancode, SDLKeyboard.SDL_GetKeyFromScancode(scancode, (short) 0, false), 0, false);
                minecraft.keyboardHandler.keyPress(minecraft.getWindow().handle(), 1, key);
                minecraft.keyboardHandler.keyPress(minecraft.getWindow().handle(), 0, key);
            }
            case "mouse" -> {
                minecraft.mouseHandler.onMove(minecraft.getWindow().handle(), Double.parseDouble(words[1]), Double.parseDouble(words[2]), 0, 0);
                pause = 2; // it has to arrive on the screen before a click
            }
            case "click" -> {
                var button = new MouseButtonInfo(words.length > 1 && words[1].equals("right") ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT, 0);
                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), button, 1);
                minecraft.mouseHandler.onButton(minecraft.getWindow().handle(), button, 0);
            }
            case "window" -> {
                minecraft.getWindow().setWindowed(Integer.parseInt(words[1]), Integer.parseInt(words[2]));
                pause = 10;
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
                done = () -> isInWorld(minecraft);
                minecraft.createWorldOpenFlows().openWorld(world(), STEPS::clear);
            }
            default -> throw new IllegalArgumentException("Unknown step: " + step);
        }
    }

    private static String world() {
        return "scene-" + worlds;
    }
}
