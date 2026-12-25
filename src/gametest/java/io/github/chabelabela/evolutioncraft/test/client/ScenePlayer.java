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
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Plays scenes in the real game and takes pictures of them. tools/play.sh starts it and explains the steps of a scene. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class ScenePlayer {
    private static final Deque<String> STEPS = load(System.getProperty("evolutioncraft.scene"));

    private static boolean playing = !STEPS.isEmpty();
    private static int pause;
    private static int worlds;
    private static KeyMapping held;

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
        if (!playing || minecraft.gui.overlay() != null || pause-- > 0) {
            return;
        }
        if (held != null) {
            held.setDown(false);
            held = null;
        }
        if (STEPS.isEmpty()) {
            playing = false;
            minecraft.stop();
            return;
        }
        String step = STEPS.removeFirst();
        System.out.println("[scene] " + step);
        play(minecraft, step, step.split(" "));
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
            }
            case "wait" -> pause = Integer.parseInt(words[1]) * 20;
            case "look" -> {
                minecraft.player.setYRot(Float.parseFloat(words[1]));
                minecraft.player.setXRot(Float.parseFloat(words[2]));
            }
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
            case "open" -> minecraft.createWorldOpenFlows().openWorld(world(), STEPS::clear);
            default -> throw new IllegalArgumentException("Unknown step: " + step);
        }
    }

    private static String world() {
        return "scene-" + worlds;
    }
}
