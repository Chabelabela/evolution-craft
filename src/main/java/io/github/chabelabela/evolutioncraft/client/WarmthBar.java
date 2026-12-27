package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.survival.Cold;
import io.github.chabelabela.evolutioncraft.survival.Warmth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.PlayerHeartTypeEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

/** How warm you are: a bar where Minecraft shows experience, a small sign when that's changing, and frost at the edges when it gets dangerous. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class WarmthBar {
    private static final Identifier BACKGROUND = EvolutionCraft.id("hud/warmth_background");
    private static final Identifier WARM = EvolutionCraft.id("hud/warmth");
    private static final Identifier FREEZING = EvolutionCraft.id("hud/warmth_freezing");
    private static final Identifier GETTING_WARMER = EvolutionCraft.id("hud/getting_warmer");
    private static final Identifier GETTING_COLDER = EvolutionCraft.id("hud/getting_colder");
    private static final Identifier FROST = Identifier.withDefaultNamespace("textures/misc/powder_snow_outline.png");
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;
    private static final int SIGN = 9;

    private WarmthBar() {
    }

    @SubscribeEvent
    static void register(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.CAMERA_OVERLAYS, EvolutionCraft.id("frost"), WarmthBar::extractFrost);
        // Under the points of the bar that shows where others are, if a server has switched that on
        event.registerAbove(VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND, EvolutionCraft.id("warmth"), WarmthBar::extractBar);
    }

    private static void extractFrost(GuiGraphicsExtractor graphics) {
        float frost = Cold.warmth(Minecraft.getInstance().player).frost();
        if (frost > 0) {
            int width = graphics.guiWidth();
            int height = graphics.guiHeight();
            graphics.blit(GuiPipeline.TEXTURED, FROST, 0, 0, 0, 0, width, height, width, height, ARGB.white(frost));
        }
    }

    private static void extractBar(GuiGraphicsExtractor graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.gameMode.canHurtPlayer() || isJumpingOnAHorse(minecraft.player)) {
            return;
        }
        Warmth warmth = Cold.warmth(minecraft.player);
        int x = (graphics.guiWidth() - WIDTH) / 2;
        int y = graphics.guiHeight() - 29;
        graphics.blitSprite(GuiPipeline.TEXTURED, BACKGROUND, x, y, WIDTH, HEIGHT);
        int filled = Mth.ceil(warmth.left() / Warmth.MOST * WIDTH);
        if (filled > 0) {
            graphics.blitSprite(GuiPipeline.TEXTURED, warmth.isFreezing() ? FREEZING : WARM, WIDTH, HEIGHT, 0, 0, x, y, filled, HEIGHT);
        }
        if (warmth.isFalling() || warmth.left() < Warmth.MOST) { // between the hearts and the food
            graphics.blitSprite(GuiPipeline.TEXTURED, warmth.isFalling() ? GETTING_COLDER : GETTING_WARMER, (graphics.guiWidth() - SIGN) / 2, y - SIGN - 1, SIGN, SIGN);
        }
    }

    /** How high it will jump is shown in the same place. */
    private static boolean isJumpingOnAHorse(LocalPlayer player) {
        return player.jumpableVehicle() != null && (player.getJumpRidingScale() > 0 || player.jumpableVehicle().getJumpCooldown() > 0);
    }

    @SubscribeEvent
    static void onHearts(PlayerHeartTypeEvent event) {
        if (event.getOriginalType() == Hud.HeartType.NORMAL && Cold.warmth(event.getEntity()).left() == 0) {
            event.setType(Hud.HeartType.FROZEN);
        }
    }
}
